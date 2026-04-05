package com.mouli.splitit.data

import android.content.Context
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldPath
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.QuerySnapshot
import com.google.firebase.firestore.SetOptions
import com.google.firebase.storage.FirebaseStorage
import com.mouli.splitit.core.ActivityItem
import com.mouli.splitit.core.ActivityType
import com.mouli.splitit.core.AuthSession
import com.mouli.splitit.core.CategoryBreakdown
import com.mouli.splitit.core.CreateGroupRequest
import com.mouli.splitit.core.DashboardSnapshot
import com.mouli.splitit.core.DebtTransfer
import com.mouli.splitit.core.Expense
import com.mouli.splitit.core.ExpenseCategory
import com.mouli.splitit.core.ExpenseRequest
import com.mouli.splitit.core.FriendBalance
import com.mouli.splitit.core.Group
import com.mouli.splitit.core.GroupBreakdown
import com.mouli.splitit.core.GroupDetailSnapshot
import com.mouli.splitit.core.GroupMember
import com.mouli.splitit.core.GroupType
import com.mouli.splitit.core.InsightsSnapshot
import com.mouli.splitit.core.PreferredSplit
import com.mouli.splitit.core.Settlement
import com.mouli.splitit.core.SettlementMethod
import com.mouli.splitit.core.SettlementRequest
import com.mouli.splitit.core.SplitMode
import com.mouli.splitit.core.TrendPoint
import com.mouli.splitit.core.UserProfile
import com.mouli.splitit.core.calculateSplitAllocations
import com.mouli.splitit.core.initials
import com.mouli.splitit.core.roundCurrency
import com.mouli.splitit.core.shareForUser
import com.mouli.splitit.core.simplifyDebts
import java.time.Instant
import java.time.YearMonth
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest

interface SplitItRepository {
    val firebaseConfigured: Boolean

    fun observeSession(): Flow<AuthSession>
    fun observeUserProfile(userId: String): Flow<UserProfile>
    fun observeGroups(userId: String): Flow<List<Group>>
    fun observeDashboard(userId: String): Flow<DashboardSnapshot>
    fun observeActivity(userId: String): Flow<List<ActivityItem>>
    fun observeFriends(userId: String): Flow<List<FriendBalance>>
    fun observeInsights(userId: String): Flow<InsightsSnapshot>
    fun observeGroupDetail(groupId: String): Flow<GroupDetailSnapshot>

    suspend fun searchUsers(query: String): List<UserProfile>
    suspend fun getPreferredSplits(ownerId: String, friendIds: List<String>): Map<String, PreferredSplit>
    suspend fun signInEmail(email: String, password: String): Result<Unit>
    suspend fun signUpEmail(name: String, email: String, password: String): Result<Unit>
    suspend fun signInWithGoogle(idToken: String): Result<Unit>
    suspend fun updateUserProfile(firstName: String, lastName: String, phoneNumber: String, email: String): Result<Unit>
    suspend fun signOut(): Result<Unit>
    suspend fun createGroup(request: CreateGroupRequest): Result<String>
    suspend fun createOrGetDirectGroup(person: UserProfile): Result<String>
    suspend fun updateGroup(groupId: String, name: String, type: GroupType, simplifyDebts: Boolean): Result<Unit>
    suspend fun deleteGroup(groupId: String): Result<Unit>
    suspend fun addMembers(groupId: String, memberIds: List<String>): Result<Unit>
    suspend fun removeMember(groupId: String, memberId: String): Result<Unit>
    suspend fun addExpense(request: ExpenseRequest): Result<Unit>
    suspend fun updateExpense(expenseId: String, request: ExpenseRequest): Result<Unit>
    suspend fun deleteExpense(expenseId: String): Result<Unit>
    suspend fun settle(request: SettlementRequest): Result<Unit>
    suspend fun savePreferredSplit(ownerId: String, split: PreferredSplit): Result<Unit>
    suspend fun runMaintenance(userId: String): Result<Int>
}

class FirebaseSplitItRepository(
    context: Context,
) : SplitItRepository {

    override val firebaseConfigured: Boolean = true

    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()
    private val storage = FirebaseStorage.getInstance()

    private val users = firestore.collection("users")
    private val groups = firestore.collection("groups")
    private val expenses = firestore.collection("expenses")
    private val settlements = firestore.collection("settlements")

    override fun observeSession(): Flow<AuthSession> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            val user = firebaseAuth.currentUser
            trySend(
                AuthSession(
                    firebaseConfigured = true,
                    userId = user?.uid,
                    displayName = user?.displayName,
                    email = user?.email,
                    avatarUrl = user?.photoUrl?.toString(),
                ),
            )
        }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    override fun observeUserProfile(userId: String): Flow<UserProfile> =
        documentFlow(users.document(userId)).map { snapshot ->
            snapshot.toUserProfile()
                ?: UserProfile(
                    uid = userId,
                    name = auth.currentUser?.displayName ?: auth.currentUser?.email?.substringBefore("@") ?: "Split-It User",
                    email = auth.currentUser?.email.orEmpty(),
                    avatarUrl = auth.currentUser?.photoUrl?.toString(),
                    firstName = auth.currentUser?.displayName?.substringBefore(" ") ?: auth.currentUser?.email?.substringBefore("@").orEmpty(),
                    lastName = auth.currentUser?.displayName?.substringAfter(" ", "").orEmpty(),
                    phoneNumber = "",
                    isProfileComplete = false,
                )
        }

    override fun observeGroups(userId: String): Flow<List<Group>> =
        queryFlow(groups.whereArrayContains("members", userId)).map { snapshots ->
            snapshots.mapNotNull { it.toGroup() }.sortedByDescending { it.createdAt }
        }

    override fun observeDashboard(userId: String): Flow<DashboardSnapshot> =
        combine(
            observeGroups(userId),
            observeUserExpenses(userId),
            observeActivity(userId),
            observeUserSettlements(userId),
        ) { groupList, expenseList, activityList, settlementList ->
            val pairwiseBalances = computePairwiseBalances(userId, expenseList, settlementList)
            DashboardSnapshot(
                totalOwedToYou = pairwiseBalances.values.filter { it > 0.0 }.sum().roundCurrency(),
                totalYouOwe = pairwiseBalances.values.filter { it < 0.0 }.sumOf { -it }.roundCurrency(),
                activeGroups = groupList,
                recentExpenses = expenseList.take(8),
                recentActivity = activityList.take(8),
            )
        }

    override fun observeActivity(userId: String): Flow<List<ActivityItem>> =
        combine(
            observeGroups(userId),
            observeUserExpenses(userId),
            observeUserSettlements(userId),
        ) { groupList, expenseList, settlementList ->
            val groupById = groupList.associateBy { it.id }
            val expenseActivity = expenseList.map { expense ->
                val isPositive = expense.paidBy == userId
                ActivityItem(
                    id = "expense-${expense.id}",
                    type = ActivityType.EXPENSE_ADDED,
                    title = if (isPositive) "You added ${expense.description}" else "${expense.description} was added",
                    subtitle = groupById[expense.groupId]?.name ?: "Group expense",
                    amount = if (isPositive) expense.amount else expense.shareForUser(userId),
                    timestamp = expense.timestamp,
                    accentPositive = isPositive,
                    groupId = expense.groupId,
                    referenceId = expense.id,
                )
            }

            val groupActivity = groupList.map { group ->
                ActivityItem(
                    id = "group-${group.id}",
                    type = ActivityType.GROUP_CREATED,
                    title = "${group.name} is active",
                    subtitle = "${group.members.size} members in this group",
                    timestamp = group.createdAt,
                    accentPositive = true,
                    groupId = group.id,
                    referenceId = group.id,
                )
            }

            val settlementActivity = settlementList.filter { it.isSettled }.map { settlement ->
                val isPositive = settlement.payee == userId
                ActivityItem(
                    id = "settlement-${settlement.id}",
                    type = ActivityType.SETTLEMENT_COMPLETED,
                    title = if (isPositive) "Settlement received" else "Settlement completed",
                    subtitle = groupById[settlement.groupId]?.name ?: "Group settlement",
                    amount = settlement.amount,
                    timestamp = settlement.settledAt ?: settlement.createdAt,
                    accentPositive = isPositive,
                    groupId = settlement.groupId,
                    referenceId = settlement.id,
                )
            }

            (expenseActivity + settlementActivity + groupActivity)
                .sortedByDescending { it.timestamp }
                .take(30)
        }

    override fun observeFriends(userId: String): Flow<List<FriendBalance>> =
        combine(
            observeGroups(userId),
            observeUserExpenses(userId),
            observeUserSettlements(userId),
        ) { groupList, expenseList, settlementList ->
            Triple(groupList, expenseList, settlementList)
        }.mapLatest { (groupList, expenseList, settlementList) ->
            val pairwise = computePairwiseBalances(userId, expenseList, settlementList)
            val friendIds = groupList.flatMap { it.members }.filterNot { it == userId }.distinct()
            val profiles = fetchUsers(friendIds).associateBy { it.uid }

            pairwise.entries
                .mapNotNull { (friendId, amount) ->
                    val profile = profiles[friendId] ?: return@mapNotNull null
                    val lastExpense = expenseList
                        .filter { it.paidBy == friendId || (it.paidBy == userId && friendId in it.participants) }
                        .maxByOrNull { it.timestamp }

                    FriendBalance(
                        friend = profile,
                        amount = amount.roundCurrency(),
                        lastExpenseTitle = lastExpense?.description,
                        lastUpdated = lastExpense?.timestamp,
                    )
                }
                .sortedByDescending { kotlin.math.abs(it.amount) }
        }

    override fun observeInsights(userId: String): Flow<InsightsSnapshot> =
        combine(
            observeGroups(userId),
            observeUserExpenses(userId),
        ) { groupList, expenseList ->
            val currentMonth = YearMonth.now()
            val monthExpenses = expenseList.filter { YearMonth.from(it.timestamp.atZone(java.time.ZoneId.systemDefault())) == currentMonth }
            val categoryBreakdown = monthExpenses
                .groupBy { it.category }
                .map { (category, entries) ->
                    CategoryBreakdown(
                        category = category,
                        amount = entries.sumOf { it.shareForUser(userId) }.roundCurrency(),
                    )
                }
                .sortedByDescending { it.amount }

            val monthlyTrend = (5 downTo 0).map { offset ->
                val month = currentMonth.minusMonths(offset.toLong())
                val total = expenseList
                    .filter { YearMonth.from(it.timestamp.atZone(java.time.ZoneId.systemDefault())) == month }
                    .sumOf { it.shareForUser(userId) }
                    .roundCurrency()
                TrendPoint(
                    label = month.month.name.take(3),
                    amount = total,
                )
            }

            val groupLookup = groupList.associateBy { it.id }
            val groupBreakdown = monthExpenses
                .groupBy { it.groupId }
                .mapNotNull { (groupId, entries) ->
                    val group = groupLookup[groupId] ?: return@mapNotNull null
                    GroupBreakdown(
                        group = group,
                        amount = entries.sumOf { it.shareForUser(userId) }.roundCurrency(),
                    )
                }
                .sortedByDescending { it.amount }

            InsightsSnapshot(
                totalSpentThisMonth = monthExpenses.sumOf { it.shareForUser(userId) }.roundCurrency(),
                month = currentMonth,
                categoryBreakdown = categoryBreakdown,
                monthlyTrend = monthlyTrend,
                groupBreakdown = groupBreakdown,
            )
        }

    override fun observeGroupDetail(groupId: String): Flow<GroupDetailSnapshot> =
        combine(
            documentFlow(groups.document(groupId)),
            queryFlow(expenses.whereEqualTo("group_id", groupId)),
            queryFlow(settlements.whereEqualTo("group_id", groupId)),
        ) { groupSnapshot, expenseSnapshots, settlementSnapshots ->
            Triple(groupSnapshot, expenseSnapshots, settlementSnapshots)
        }.mapLatest { (groupSnapshot, expenseSnapshots, settlementSnapshots) ->
            val group = groupSnapshot.toGroup() ?: throw IllegalStateException("Group no longer exists.")
            val expenseList = expenseSnapshots.mapNotNull { it.toExpense() }.sortedByDescending { it.timestamp }
            val settlementList = settlementSnapshots.mapNotNull { it.toSettlement() }.sortedByDescending { it.createdAt }
            val memberProfiles = fetchUsers(group.members).associateBy { it.uid }
            val balances = computeGroupNetBalances(group.members, expenseList, settlementList)
            val simplified = if (group.simplifyDebts) simplifyDebts(balances) else rawTransfersFromBalances(balances)

            GroupDetailSnapshot(
                group = group,
                members = group.members.map { memberId ->
                    GroupMember(
                        profile = memberProfiles[memberId]
                            ?: UserProfile(uid = memberId, name = memberId.initials(), email = ""),
                        balance = (balances[memberId] ?: 0.0).roundCurrency(),
                    )
                },
                expenses = expenseList,
                settlements = settlementList,
                simplifiedDebts = simplified,
                totalSpent = expenseList.sumOf { it.amount }.roundCurrency(),
            )
        }

    override suspend fun searchUsers(query: String): List<UserProfile> {
        val normalized = query.trim().lowercase()
        if (normalized.isBlank()) return emptyList()

        val byEmail = users.orderBy("search_email")
            .startAt(normalized)
            .endAt("$normalized\uf8ff")
            .limit(10)
            .get()
            .awaitResult()
            .documents

        val byName = users.orderBy("search_name")
            .startAt(normalized)
            .endAt("$normalized\uf8ff")
            .limit(10)
            .get()
            .awaitResult()
            .documents

        return (byEmail + byName)
            .mapNotNull { it.toUserProfile() }
            .distinctBy { it.uid }
            .sortedBy { it.name }
    }

    override suspend fun getPreferredSplits(ownerId: String, friendIds: List<String>): Map<String, PreferredSplit> {
        if (friendIds.isEmpty()) return emptyMap()
        return friendIds.associateWith { friendId ->
            users.document(ownerId)
                .collection("preferred_splits")
                .document(friendId)
                .get()
                .awaitResult()
                .toPreferredSplit(friendId)
        }.filterValues { it != null }.mapValues { it.value!! }
    }

    override suspend fun signInEmail(email: String, password: String): Result<Unit> = runCatching {
        auth.signInWithEmailAndPassword(email.trim(), password).awaitResult()
        ensureUserDocument()
    }

    override suspend fun signUpEmail(name: String, email: String, password: String): Result<Unit> = runCatching {
        auth.createUserWithEmailAndPassword(email.trim(), password).awaitResult()
        auth.currentUser?.updateProfile(
            UserProfileChangeRequest.Builder()
                .setDisplayName(name.trim())
                .build(),
        )?.awaitResult()
        upsertUserDocument(name = name.trim(), email = email.trim())
    }

    override suspend fun signInWithGoogle(idToken: String): Result<Unit> = runCatching {
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        auth.signInWithCredential(credential).awaitResult()
        ensureUserDocument()
    }

    override suspend fun updateUserProfile(
        firstName: String,
        lastName: String,
        phoneNumber: String,
        email: String,
    ): Result<Unit> = runCatching {
        val currentUser = auth.currentUser ?: error("Not signed in.")
        val normalizedFirstName = firstName.trim()
        val normalizedLastName = lastName.trim()
        val normalizedPhoneNumber = phoneNumber.trim()
        val normalizedEmail = email.trim().ifBlank { currentUser.email.orEmpty() }
        val fullName = listOf(normalizedFirstName, normalizedLastName)
            .filter { it.isNotBlank() }
            .joinToString(" ")
            .ifBlank { currentUser.displayName ?: normalizedEmail.substringBefore("@") }

        currentUser.updateProfile(
            UserProfileChangeRequest.Builder()
                .setDisplayName(fullName)
                .build(),
        ).awaitResult()

        users.document(currentUser.uid).set(
            mapOf(
                "uid" to currentUser.uid,
                "name" to fullName,
                "first_name" to normalizedFirstName,
                "last_name" to normalizedLastName,
                "phone" to normalizedPhoneNumber,
                "email" to normalizedEmail,
                "avatar" to currentUser.photoUrl?.toString(),
                "currency" to "INR",
                "profile_completed" to true,
                "search_name" to fullName.lowercase(),
                "search_email" to normalizedEmail.lowercase(),
            ),
            SetOptions.merge(),
        ).awaitResult()
    }

    override suspend fun signOut(): Result<Unit> = runCatching {
        auth.signOut()
    }

    override suspend fun createGroup(request: CreateGroupRequest): Result<String> = runCatching {
        val document = groups.document()
        document.set(
            mapOf(
                "name" to request.name,
                "members" to request.members.distinct(),
                "created_at" to Timestamp.now(),
                "simplify_debts" to request.simplifyDebts,
                "created_by" to request.createdBy,
                "type" to request.type.name.lowercase(),
                "is_direct" to false,
            ),
        ).awaitResult()
        document.id
    }

    override suspend fun createOrGetDirectGroup(person: UserProfile): Result<String> = runCatching {
        val currentUser = auth.currentUser ?: error("Not signed in.")
        require(person.uid != currentUser.uid) { "Choose someone else to split with." }

        val existing = groups.whereArrayContains("members", currentUser.uid)
            .get()
            .awaitResult()
            .documents
            .firstOrNull { snapshot ->
                val members = (snapshot.get("members") as? List<*>)?.filterIsInstance<String>().orEmpty()
                (snapshot.getBoolean("is_direct") ?: false) &&
                    members.size == 2 &&
                    members.contains(currentUser.uid) &&
                    members.contains(person.uid)
            }

        if (existing != null) {
            return@runCatching existing.id
        }

        val document = groups.document()
        document.set(
            mapOf(
                "name" to "Direct split",
                "members" to listOf(currentUser.uid, person.uid),
                "created_at" to Timestamp.now(),
                "simplify_debts" to true,
                "created_by" to currentUser.uid,
                "type" to GroupType.OTHER.name.lowercase(),
                "is_direct" to true,
            ),
        ).awaitResult()
        document.id
    }

    override suspend fun updateGroup(groupId: String, name: String, type: GroupType, simplifyDebts: Boolean): Result<Unit> = runCatching {
        groups.document(groupId).update(
            mapOf(
                "name" to name,
                "type" to type.name.lowercase(),
                "simplify_debts" to simplifyDebts,
            ),
        ).awaitResult()
    }

    override suspend fun deleteGroup(groupId: String): Result<Unit> = runCatching {
        val groupSnapshot = groups.document(groupId).get().awaitResult()
        val members = (groupSnapshot.get("members") as? List<*>)?.filterIsInstance<String>().orEmpty()

        expenses.whereEqualTo("group_id", groupId).get().awaitResult().documents.forEach {
            expenses.document(it.id).delete().awaitResult()
        }
        settlements.whereEqualTo("group_id", groupId).get().awaitResult().documents.forEach {
            val receiptUrl = it.getString("receipt_url")
            if (!receiptUrl.isNullOrBlank()) deleteStorageFile(receiptUrl)
            settlements.document(it.id).delete().awaitResult()
        }
        groups.document(groupId).delete().awaitResult()

        syncUserTotalBalances(members)
    }

    override suspend fun addMembers(groupId: String, memberIds: List<String>): Result<Unit> = runCatching {
        if (memberIds.isEmpty()) return@runCatching
        groups.document(groupId).update(
            "members",
            FieldValue.arrayUnion(*memberIds.distinct().toTypedArray()),
        ).awaitResult()
    }

    override suspend fun removeMember(groupId: String, memberId: String): Result<Unit> = runCatching {
        groups.document(groupId).update("members", FieldValue.arrayRemove(memberId)).awaitResult()
    }

    override suspend fun addExpense(request: ExpenseRequest): Result<Unit> = runCatching {
        val splitAllocations = calculateSplitAllocations(
            amount = request.amount,
            participants = request.participants,
            input = request.splitInput,
        )
        val expenseDoc = expenses.document()
        
        firestore.runTransaction { transaction ->
            // 1. Upload receipt if any (handled outside transaction since it's Storage)
            // But we can't do async Storage inside Firestore transaction easily.
            // So we'll keep Storage separate as it is.
            
            // 2. Set expense document
            transaction.set(
                expenseDoc,
                mapOf(
                    "group_id" to request.groupId,
                    "paid_by" to request.paidBy,
                    "amount" to request.amount.roundCurrency(),
                    "split_mode" to request.splitInput.mode.name.lowercase(),
                    "split_data" to splitAllocations,
                    "split_template" to request.splitInput.values,
                    "participants" to request.participants.distinct(),
                    "category" to request.category.name.lowercase(),
                    "description" to request.description,
                    "merchant_name" to request.merchantName,
                    "timestamp" to Timestamp(request.timestamp.epochSecond, request.timestamp.nano),
                ),
            )
            
            // 3. We can't easily sync all user balances inside here because we need to query.
            // Firestore transactions require reads before writes.
        }.awaitResult()

        // Handle receipt separately
        request.receiptBytes?.takeIf { it.isNotEmpty() }?.let { bytes ->
            val path = "receipts/${request.groupId}/${expenseDoc.id}.jpg"
            val reference = storage.reference.child(path)
            reference.putBytes(bytes).awaitResult()
            val url = reference.downloadUrl.awaitResult().toString()
            expenseDoc.update("receipt_url", url).awaitResult()
        }

        syncUserTotalBalances(request.participants + request.paidBy)
    }

    override suspend fun updateExpense(expenseId: String, request: ExpenseRequest): Result<Unit> = runCatching {
        val splitAllocations = calculateSplitAllocations(
            amount = request.amount,
            participants = request.participants,
            input = request.splitInput,
        )
        val document = expenses.document(expenseId)
        
        firestore.runTransaction { transaction ->
            transaction.update(
                document,
                mapOf(
                    "group_id" to request.groupId,
                    "paid_by" to request.paidBy,
                    "amount" to request.amount.roundCurrency(),
                    "split_mode" to request.splitInput.mode.name.lowercase(),
                    "split_data" to splitAllocations,
                    "split_template" to request.splitInput.values,
                    "participants" to request.participants.distinct(),
                    "category" to request.category.name.lowercase(),
                    "description" to request.description,
                    "merchant_name" to request.merchantName,
                    "timestamp" to Timestamp(request.timestamp.epochSecond, request.timestamp.nano),
                ),
            )
        }.awaitResult()

        request.receiptBytes?.takeIf { it.isNotEmpty() }?.let { bytes ->
            val path = "receipts/${request.groupId}/$expenseId.jpg"
            val reference = storage.reference.child(path)
            reference.putBytes(bytes).awaitResult()
            val url = reference.downloadUrl.awaitResult().toString()
            document.update("receipt_url", url).awaitResult()
        }

        syncUserTotalBalances(request.participants + request.paidBy)
    }

    override suspend fun deleteExpense(expenseId: String): Result<Unit> = runCatching {
        val document = expenses.document(expenseId)
        val snapshot = document.get().awaitResult()
        val participants = (snapshot.get("participants") as? List<*>)?.filterIsInstance<String>().orEmpty()
        val payer = snapshot.getString("paid_by") ?: ""
        val receiptUrl = snapshot.getString("receipt_url")

        if (!receiptUrl.isNullOrBlank()) deleteStorageFile(receiptUrl)
        document.delete().awaitResult()

        syncUserTotalBalances((participants + payer).distinct())
    }

    override suspend fun settle(request: SettlementRequest): Result<Unit> = runCatching {
        val document = settlements.document()
        firestore.runTransaction { transaction ->
            transaction.set(
                document,
                mapOf(
                    "group_id" to request.groupId,
                    "payer" to request.payer,
                    "payee" to request.payee,
                    "amount" to request.amount.roundCurrency(),
                    "is_settled" to true,
                    "settled_at" to Timestamp(request.settledAt.epochSecond, request.settledAt.nano),
                    "created_at" to Timestamp.now(),
                    "payment_method" to request.method.name.lowercase(),
                ),
            )
        }.awaitResult()

        syncUserTotalBalances(listOf(request.payer, request.payee))
    }

    override suspend fun savePreferredSplit(ownerId: String, split: PreferredSplit): Result<Unit> = runCatching {
        users.document(ownerId)
            .collection("preferred_splits")
            .document(split.friendUid)
            .set(
                mapOf(
                    "mode" to split.mode.name.lowercase(),
                    "values" to split.values,
                    "updated_at" to Timestamp(split.updatedAt.epochSecond, split.updatedAt.nano),
                ),
            ).awaitResult()
    }

    override suspend fun runMaintenance(userId: String): Result<Int> = runCatching {
        val adminGroups = groups.whereEqualTo("created_by", userId).get().awaitResult().documents.map { it.id }
        if (adminGroups.isEmpty()) return@runCatching 0

        val cutoff = Instant.now().minusSeconds(90L * 24L * 60L * 60L)
        var deletedCount = 0

        adminGroups.forEach { groupId ->
            settlements
                .whereEqualTo("group_id", groupId)
                .whereEqualTo("is_settled", true)
                .get()
                .awaitResult()
                .documents
                .filter { snapshot ->
                    val settledAt = snapshot.getTimestamp("settled_at")?.toDate()?.toInstant()
                    settledAt != null && settledAt.isBefore(cutoff)
                }
                .forEach { snapshot ->
                    snapshot.getString("receipt_url")?.takeIf { it.isNotBlank() }?.let { deleteStorageFile(it) }
                    settlements.document(snapshot.id).delete().awaitResult()
                    deletedCount++
                }
        }

        deletedCount
    }

    private fun observeUserExpenses(userId: String): Flow<List<Expense>> =
        combine(
            queryFlow(expenses.whereArrayContains("participants", userId)),
            queryFlow(expenses.whereEqualTo("paid_by", userId))
        ) { byParticipant, byPayer ->
            (byParticipant + byPayer)
                .distinctBy { it.id }
                .mapNotNull { it.toExpense() }
                .sortedByDescending { it.timestamp }
        }

    private fun observeUserSettlements(userId: String): Flow<List<Settlement>> =
        combine(
            queryFlow(settlements.whereEqualTo("payer", userId)).map { snapshots -> snapshots.mapNotNull { it.toSettlement() } },
            queryFlow(settlements.whereEqualTo("payee", userId)).map { snapshots -> snapshots.mapNotNull { it.toSettlement() } },
        ) { outgoing, incoming ->
            (outgoing + incoming)
                .distinctBy { it.id }
                .sortedByDescending { it.settledAt ?: it.createdAt }
        }

    private suspend fun fetchUsers(userIds: List<String>): List<UserProfile> {
        if (userIds.isEmpty()) return emptyList()
        return userIds.distinct()
            .chunked(10)
            .flatMap { chunk ->
                users.whereIn(FieldPath.documentId(), chunk)
                    .get()
                    .awaitResult()
                    .documents
                    .mapNotNull { it.toUserProfile() }
            }
    }

    private suspend fun ensureUserDocument() {
        val currentUser = auth.currentUser ?: return
        val currentDoc = users.document(currentUser.uid).get().awaitResult()
        if (!currentDoc.exists()) {
            upsertUserDocument(
                name = currentUser.displayName ?: currentUser.email?.substringBefore("@") ?: "Split-It User",
                email = currentUser.email.orEmpty(),
            )
        }
    }

    private suspend fun upsertUserDocument(name: String, email: String) {
        val currentUser = auth.currentUser ?: return
        val normalizedName = name.trim().ifBlank { currentUser.displayName ?: currentUser.email?.substringBefore("@") ?: "Split-It User" }
        val nameParts = normalizedName
            .split(" ")
            .filter { it.isNotBlank() }
        val firstName = nameParts.firstOrNull().orEmpty()
        val lastName = nameParts.drop(1).joinToString(" ")
        users.document(currentUser.uid).set(
            mapOf(
                "uid" to currentUser.uid,
                "name" to normalizedName,
                "first_name" to firstName,
                "last_name" to lastName,
                "email" to email,
                "phone" to "",
                "avatar" to currentUser.photoUrl?.toString(),
                "total_balance" to 0.0,
                "currency" to "INR",
                "profile_completed" to false,
                "search_name" to normalizedName.lowercase(),
                "search_email" to email.lowercase(),
            ),
            SetOptions.merge(),
        ).awaitResult()
    }

    private suspend fun deleteStorageFile(receiptUrl: String) {
        runCatching {
            storage.getReferenceFromUrl(receiptUrl).delete().awaitResult()
        }
    }

    private suspend fun syncUserTotalBalances(userIds: List<String>) {
        userIds.distinct().forEach { userId ->
            val byParticipant = expenses.whereArrayContains("participants", userId).get().awaitResult().documents
            val byPayer = expenses.whereEqualTo("paid_by", userId).get().awaitResult().documents
            val expenseSnapshots = (byParticipant + byPayer).distinctBy { it.id }

            val settlementSnapshots = settlements.whereEqualTo("payer", userId).get().awaitResult().documents +
                settlements.whereEqualTo("payee", userId).get().awaitResult().documents

            val balance = computePairwiseBalances(
                userId = userId,
                expenses = expenseSnapshots.mapNotNull { it.toExpense() },
                settlements = settlementSnapshots.mapNotNull { it.toSettlement() },
            ).values.sum().roundCurrency()

            users.document(userId).update("total_balance", balance).awaitResult()
        }
    }

    private fun computePairwiseBalances(
        userId: String,
        expenses: List<Expense>,
        settlements: List<Settlement>,
    ): Map<String, Double> {
        val balances = mutableMapOf<String, Double>()

        expenses.forEach { expense ->
            when {
                expense.paidBy == userId -> {
                    expense.splitAllocations.forEach { (participant, share) ->
                        if (participant != userId) {
                            balances[participant] = (balances[participant] ?: 0.0) + share
                        }
                    }
                }

                userId in expense.participants -> {
                    balances[expense.paidBy] = (balances[expense.paidBy] ?: 0.0) - expense.shareForUser(userId)
                }
            }
        }

        settlements.filter { it.isSettled }.forEach { settlement ->
            when {
                settlement.payer == userId -> {
                    balances[settlement.payee] = (balances[settlement.payee] ?: 0.0) + settlement.amount
                }

                settlement.payee == userId -> {
                    balances[settlement.payer] = (balances[settlement.payer] ?: 0.0) - settlement.amount
                }
            }
        }

        return balances
            .mapValues { it.value.roundCurrency() }
            .filterValues { kotlin.math.abs(it) > 0.009 }
    }

    private fun computeGroupNetBalances(
        memberIds: List<String>,
        expenses: List<Expense>,
        settlements: List<Settlement>,
    ): Map<String, Double> {
        val balances = memberIds.associateWith { 0.0 }.toMutableMap()

        expenses.forEach { expense ->
            balances[expense.paidBy] = (balances[expense.paidBy] ?: 0.0) + expense.amount
            expense.splitAllocations.forEach { (participant, share) ->
                balances[participant] = (balances[participant] ?: 0.0) - share
            }
        }

        settlements.filter { it.isSettled }.forEach { settlement ->
            balances[settlement.payer] = (balances[settlement.payer] ?: 0.0) + settlement.amount
            balances[settlement.payee] = (balances[settlement.payee] ?: 0.0) - settlement.amount
        }

        return balances.mapValues { it.value.roundCurrency() }
    }

    private fun rawTransfersFromBalances(balances: Map<String, Double>): List<DebtTransfer> {
        return balances.entries
            .filter { it.value < -0.01 }
            .flatMap { debtor ->
                balances.entries
                    .filter { it.value > 0.01 }
                    .map { creditor ->
                        DebtTransfer(
                            payerId = debtor.key,
                            payeeId = creditor.key,
                            amount = minOf(kotlin.math.abs(debtor.value), creditor.value).roundCurrency(),
                        )
                    }
            }
            .distinct()
    }

    private fun documentFlow(reference: DocumentReference): Flow<DocumentSnapshot> = callbackFlow {
        val registration = reference.addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
            } else if (snapshot != null) {
                trySend(snapshot)
            }
        }
        awaitClose { registration.remove() }
    }

    private fun queryFlow(query: Query): Flow<List<DocumentSnapshot>> = callbackFlow {
        val registration: ListenerRegistration = query.addSnapshotListener { snapshot: QuerySnapshot?, error ->
            if (error != null) {
                close(error)
            } else {
                trySend(snapshot?.documents.orEmpty())
            }
        }
        awaitClose { registration.remove() }
    }

    private fun DocumentSnapshot.toUserProfile(): UserProfile? {
        val uid = getString("uid") ?: id
        val storedFirstName = getString("first_name").orEmpty().trim()
        val storedLastName = getString("last_name").orEmpty().trim()
        val name = getString("name")
            ?: listOf(storedFirstName, storedLastName)
                .filter { it.isNotBlank() }
                .joinToString(" ")
                .ifBlank { auth.currentUser?.displayName ?: auth.currentUser?.email?.substringBefore("@") ?: return null }
        val email = getString("email") ?: auth.currentUser?.email ?: return null
        val firstName = storedFirstName.ifBlank { name.substringBefore(" ").trim() }
        val lastName = storedLastName.ifBlank { name.substringAfter(" ", "").trim() }
        return UserProfile(
            uid = uid,
            name = name,
            email = email,
            avatarUrl = getString("avatar"),
            totalBalance = getDouble("total_balance") ?: 0.0,
            currency = getString("currency") ?: "INR",
            firstName = firstName,
            lastName = lastName,
            phoneNumber = getString("phone").orEmpty(),
            isProfileComplete = getBoolean("profile_completed") ?: false,
        )
    }

    private fun DocumentSnapshot.toGroup(): Group? {
        val name = getString("name") ?: return null
        val members = get("members") as? List<*> ?: emptyList<Any>()
        return Group(
            id = id,
            name = name,
            members = members.filterIsInstance<String>(),
            createdAt = getTimestamp("created_at")?.toDate()?.toInstant() ?: Instant.now(),
            simplifyDebts = getBoolean("simplify_debts") ?: true,
            createdBy = getString("created_by").orEmpty(),
            type = getString("type")?.toGroupType() ?: GroupType.OTHER,
            isDirect = getBoolean("is_direct") ?: false,
        )
    }

    private fun DocumentSnapshot.toExpense(): Expense? {
        val groupId = getString("group_id") ?: return null
        val paidBy = getString("paid_by") ?: return null
        val amount = getDouble("amount") ?: return null
        val splitData = (get("split_data") as? Map<*, *>)?.entries.orEmpty()
            .mapNotNull { (key, value) ->
                val uid = key as? String ?: return@mapNotNull null
                val share = (value as? Number)?.toDouble() ?: return@mapNotNull null
                uid to share.roundCurrency()
            }.toMap()
        val splitTemplate = (get("split_template") as? Map<*, *>)?.entries.orEmpty()
            .mapNotNull { (key, value) ->
                val uid = key as? String ?: return@mapNotNull null
                val share = (value as? Number)?.toDouble() ?: return@mapNotNull null
                uid to share.roundCurrency()
            }.toMap()
        val participants = (get("participants") as? List<*>)?.filterIsInstance<String>().orEmpty()
        val category = getString("category")?.toExpenseCategory() ?: ExpenseCategory.OTHER
        val description = getString("description") ?: "Expense"

        return Expense(
            id = id,
            groupId = groupId,
            paidBy = paidBy,
            amount = amount.roundCurrency(),
            splitMode = getString("split_mode")?.toSplitMode() ?: SplitMode.EQUAL,
            splitAllocations = splitData,
            splitTemplate = splitTemplate,
            participants = participants,
            description = description,
            category = category,
            merchantName = getString("merchant_name"),
            timestamp = getTimestamp("timestamp")?.toDate()?.toInstant() ?: Instant.now(),
            receiptUrl = getString("receipt_url"),
        )
    }

    private fun DocumentSnapshot.toSettlement(): Settlement? {
        val groupId = getString("group_id") ?: return null
        val payer = getString("payer") ?: return null
        val payee = getString("payee") ?: return null
        val amount = getDouble("amount") ?: return null
        return Settlement(
            id = id,
            groupId = groupId,
            payer = payer,
            payee = payee,
            amount = amount.roundCurrency(),
            isSettled = getBoolean("is_settled") ?: false,
            settledAt = getTimestamp("settled_at")?.toDate()?.toInstant(),
            createdAt = getTimestamp("created_at")?.toDate()?.toInstant() ?: Instant.now(),
            receiptUrl = getString("receipt_url"),
            method = getString("payment_method")?.toSettlementMethod() ?: SettlementMethod.UPI,
        )
    }

    private fun DocumentSnapshot.toPreferredSplit(friendId: String): PreferredSplit? {
        val values = (get("values") as? Map<*, *>)?.entries.orEmpty()
            .mapNotNull { (key, value) ->
                val participantId = key as? String ?: return@mapNotNull null
                val share = (value as? Number)?.toDouble() ?: return@mapNotNull null
                participantId to share
            }.toMap()

        return PreferredSplit(
            friendUid = friendId,
            mode = getString("mode")?.toSplitMode() ?: SplitMode.EQUAL,
            values = values,
            updatedAt = getTimestamp("updated_at")?.toDate()?.toInstant() ?: Instant.now(),
        )
    }
}

class NoOpSplitItRepository : SplitItRepository {
    override val firebaseConfigured: Boolean = false

    override fun observeSession(): Flow<AuthSession> = flow {
        emit(AuthSession(firebaseConfigured = false))
    }

    override fun observeUserProfile(userId: String): Flow<UserProfile> = flow {
        emit(UserProfile(uid = userId, name = "Setup required", email = ""))
    }

    override fun observeGroups(userId: String): Flow<List<Group>> = flow { emit(emptyList()) }
    override fun observeDashboard(userId: String): Flow<DashboardSnapshot> = flow { emit(DashboardSnapshot()) }
    override fun observeActivity(userId: String): Flow<List<ActivityItem>> = flow { emit(emptyList()) }
    override fun observeFriends(userId: String): Flow<List<FriendBalance>> = flow { emit(emptyList()) }
    override fun observeInsights(userId: String): Flow<InsightsSnapshot> = flow { emit(InsightsSnapshot()) }
    override fun observeGroupDetail(groupId: String): Flow<GroupDetailSnapshot> = flow {
        throw IllegalStateException("Firebase is not configured.")
    }

    override suspend fun searchUsers(query: String): List<UserProfile> = emptyList()
    override suspend fun getPreferredSplits(ownerId: String, friendIds: List<String>): Map<String, PreferredSplit> = emptyMap()
    override suspend fun signInEmail(email: String, password: String): Result<Unit> = disabledResult()
    override suspend fun signUpEmail(name: String, email: String, password: String): Result<Unit> = disabledResult()
    override suspend fun signInWithGoogle(idToken: String): Result<Unit> = disabledResult()
    override suspend fun updateUserProfile(firstName: String, lastName: String, phoneNumber: String, email: String): Result<Unit> = disabledResult()
    override suspend fun signOut(): Result<Unit> = Result.success(Unit)
    override suspend fun createGroup(request: CreateGroupRequest): Result<String> =
        Result.failure(IllegalStateException("Firebase is not configured."))

    override suspend fun createOrGetDirectGroup(person: UserProfile): Result<String> =
        Result.failure(IllegalStateException("Firebase is not configured."))

    override suspend fun updateGroup(groupId: String, name: String, type: GroupType, simplifyDebts: Boolean): Result<Unit> = disabledResult()
    override suspend fun deleteGroup(groupId: String): Result<Unit> = disabledResult()
    override suspend fun addMembers(groupId: String, memberIds: List<String>): Result<Unit> = disabledResult()
    override suspend fun removeMember(groupId: String, memberId: String): Result<Unit> = disabledResult()
    override suspend fun addExpense(request: ExpenseRequest): Result<Unit> = disabledResult()
    override suspend fun updateExpense(expenseId: String, request: ExpenseRequest): Result<Unit> = disabledResult()
    override suspend fun deleteExpense(expenseId: String): Result<Unit> = disabledResult()
    override suspend fun settle(request: SettlementRequest): Result<Unit> = disabledResult()
    override suspend fun savePreferredSplit(ownerId: String, split: PreferredSplit): Result<Unit> = disabledResult()
    override suspend fun runMaintenance(userId: String): Result<Int> = Result.success(0)

    private fun disabledResult(): Result<Unit> =
        Result.failure(IllegalStateException("Add app/google-services.json to enable Firebase-backed features."))
}

private fun String.toGroupType(): GroupType = when (lowercase()) {
    "travel" -> GroupType.TRAVEL
    "home" -> GroupType.HOME
    "couple" -> GroupType.COUPLE
    else -> GroupType.OTHER
}

private fun String.toExpenseCategory(): ExpenseCategory = when (lowercase()) {
    "food" -> ExpenseCategory.FOOD
    "travel" -> ExpenseCategory.TRAVEL
    "rent" -> ExpenseCategory.RENT
    "utilities" -> ExpenseCategory.UTILITIES
    "entertainment" -> ExpenseCategory.ENTERTAINMENT
    "shopping" -> ExpenseCategory.SHOPPING
    else -> ExpenseCategory.OTHER
}

private fun String.toSplitMode(): SplitMode = when (lowercase()) {
    "exact" -> SplitMode.EXACT
    "percentage" -> SplitMode.PERCENTAGE
    "shares" -> SplitMode.SHARES
    else -> SplitMode.EQUAL
}

private fun String.toSettlementMethod(): SettlementMethod = when (lowercase()) {
    "bank_transfer" -> SettlementMethod.BANK_TRANSFER
    "cash" -> SettlementMethod.CASH
    "other" -> SettlementMethod.OTHER
    else -> SettlementMethod.UPI
}
