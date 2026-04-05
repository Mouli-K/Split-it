package com.mouli.splitit.ui.viewmodel

import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.mouli.splitit.AppContainer
import com.mouli.splitit.core.ActivityItem
import com.mouli.splitit.core.AuthSession
import com.mouli.splitit.core.CreateGroupRequest
import com.mouli.splitit.core.DashboardSnapshot
import com.mouli.splitit.core.DeviceContact
import com.mouli.splitit.core.ExpenseRequest
import com.mouli.splitit.core.FriendBalance
import com.mouli.splitit.core.Group
import com.mouli.splitit.core.GroupDetailSnapshot
import com.mouli.splitit.core.GroupType
import com.mouli.splitit.core.InsightsSnapshot
import com.mouli.splitit.core.PreferredSplit
import com.mouli.splitit.core.ReceiptDraft
import com.mouli.splitit.core.SettlementRequest
import com.mouli.splitit.core.UserProfile
import com.mouli.splitit.ui.theme.ThemeMode
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SplitItUiState(
    val firebaseConfigured: Boolean = true,
    val themeMode: ThemeMode = ThemeMode.DARK,
    val session: AuthSession = AuthSession(firebaseConfigured = true),
    val profile: UserProfile? = null,
    val dashboard: DashboardSnapshot = DashboardSnapshot(),
    val groups: List<Group> = emptyList(),
    val activity: List<ActivityItem> = emptyList(),
    val friends: List<FriendBalance> = emptyList(),
    val insights: InsightsSnapshot = InsightsSnapshot(),
    val message: String? = null,
    val maintenanceDeletedCount: Int = 0,
    val notificationsEnabled: Boolean = true,
    val uiScale: Float = 1.0f,
)

class SplitItViewModel(
    private val appContainer: AppContainer,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        SplitItUiState(firebaseConfigured = appContainer.repository.firebaseConfigured),
    )
    val uiState: StateFlow<SplitItUiState> = _uiState.asStateFlow()

    private val dataJobs = mutableListOf<Job>()

    init {
        observeThemeMode()
        observeSession()
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        _uiState.update { it.copy(notificationsEnabled = enabled) }
    }

    fun setUiScale(scale: Float) {
        _uiState.update { it.copy(uiScale = scale) }
    }

    fun observeGroupDetail(groupId: String): Flow<GroupDetailSnapshot> = appContainer.repository.observeGroupDetail(groupId)

    suspend fun searchUsers(query: String): List<UserProfile> = appContainer.repository.searchUsers(query)

    suspend fun searchContacts(query: String): List<DeviceContact> = appContainer.contactsRepository.search(query)

    suspend fun loadPreferredSplits(friendIds: List<String>): Map<String, PreferredSplit> {
        val userId = _uiState.value.session.userId ?: return emptyMap()
        return appContainer.repository.getPreferredSplits(userId, friendIds)
    }

    suspend fun scanReceiptBitmap(bitmap: Bitmap): Result<Pair<ReceiptDraft, ByteArray>> =
        appContainer.receiptScanner.scanBitmap(bitmap)

    suspend fun scanReceiptUri(uri: Uri): Result<Pair<ReceiptDraft, ByteArray>> =
        appContainer.receiptScanner.scanUri(uri)

    fun signInEmail(email: String, password: String) = launchResult {
        appContainer.repository.signInEmail(email, password)
    }

    fun signUpEmail(name: String, email: String, password: String) = launchResult {
        appContainer.repository.signUpEmail(name, email, password)
    }

    fun signInWithGoogle(idToken: String) = launchResult {
        appContainer.repository.signInWithGoogle(idToken)
    }

    fun completeProfile(firstName: String, lastName: String, phoneNumber: String, email: String) = launchResult {
        appContainer.repository.updateUserProfile(firstName, lastName, phoneNumber, email)
    }

    fun signOut() = launchResult {
        appContainer.repository.signOut()
    }

    fun createGroup(name: String, type: GroupType, memberIds: List<String>, simplifyDebts: Boolean, onCreated: (String) -> Unit) {
        val userId = _uiState.value.session.userId ?: return
        viewModelScope.launch {
            appContainer.repository.createGroup(
                CreateGroupRequest(
                    name = name,
                    type = type,
                    members = (memberIds + userId).distinct(),
                    simplifyDebts = simplifyDebts,
                    createdBy = userId,
                ),
            ).fold(
                onSuccess = onCreated,
                onFailure = { postMessage(it.message ?: "Unable to create group.") },
            )
        }
    }

    fun updateGroup(groupId: String, name: String, type: GroupType, simplifyDebts: Boolean, onSaved: () -> Unit) = launchResult(
        onSuccess = onSaved,
    ) {
        appContainer.repository.updateGroup(groupId, name, type, simplifyDebts)
    }

    fun deleteGroup(groupId: String, onDeleted: () -> Unit) = launchResult(onSuccess = onDeleted) {
        appContainer.repository.deleteGroup(groupId)
    }

    fun addMembers(groupId: String, memberIds: List<String>, onDone: () -> Unit = {}) = launchResult(onSuccess = onDone) {
        appContainer.repository.addMembers(groupId, memberIds)
    }

    fun removeMember(groupId: String, memberId: String) = launchResult {
        appContainer.repository.removeMember(groupId, memberId)
    }

    fun addExpense(request: ExpenseRequest, onSaved: () -> Unit, onError: () -> Unit = {}) = launchResult(
        onSuccess = onSaved,
        onFailure = onError
    ) {
        appContainer.repository.addExpense(request)
    }

    fun updateExpense(expenseId: String, request: ExpenseRequest, onSaved: () -> Unit, onError: () -> Unit = {}) = launchResult(
        onSuccess = onSaved,
        onFailure = onError
    ) {
        appContainer.repository.updateExpense(expenseId, request)
    }

    fun deleteExpense(expenseId: String, onDone: () -> Unit = {}) = launchResult(onSuccess = onDone) {
        appContainer.repository.deleteExpense(expenseId)
    }

    fun startDirectExpense(person: UserProfile, onReady: (String) -> Unit) {
        viewModelScope.launch {
            appContainer.repository.createOrGetDirectGroup(person).fold(
                onSuccess = onReady,
                onFailure = { postMessage(it.message ?: "Unable to start a direct split right now.") },
            )
        }
    }

    fun settleUp(request: SettlementRequest, onSaved: () -> Unit, onError: () -> Unit = {}) = launchResult(
        onSuccess = onSaved,
        onFailure = onError
    ) {
        appContainer.repository.settle(request)
    }

    fun savePreferredSplit(split: PreferredSplit) = launchResult {
        val userId = _uiState.value.session.userId ?: error("Not signed in.")
        appContainer.repository.savePreferredSplit(userId, split)
    }

    fun setThemeMode(themeMode: ThemeMode) {
        appContainer.themePreferences.setThemeMode(themeMode)
    }

    fun notifyForActivities(activities: List<ActivityItem>) {
        val userId = _uiState.value.session.userId ?: return
        appContainer.activityNotifier.notifyNewActivities(userId, activities)
    }

    fun consumeMessage() {
        _uiState.update { it.copy(message = null) }
    }

    fun showMessage(message: String) {
        postMessage(message)
    }

    private fun observeSession() {
        viewModelScope.launch {
            appContainer.repository.observeSession().collect { session ->
                _uiState.update {
                    it.copy(
                        firebaseConfigured = session.firebaseConfigured,
                        session = session,
                        profile = if (session.userId == null) null else it.profile,
                    )
                }
                restartUserData(session.userId)
            }
        }
    }

    private fun observeThemeMode() {
        viewModelScope.launch {
            appContainer.themePreferences.themeMode.collect { themeMode ->
                _uiState.update { it.copy(themeMode = themeMode) }
            }
        }
    }

    private fun restartUserData(userId: String?) {
        dataJobs.forEach { it.cancel() }
        dataJobs.clear()

        if (userId == null || !appContainer.repository.firebaseConfigured) {
            _uiState.update {
                it.copy(
                    profile = null,
                    dashboard = DashboardSnapshot(),
                    groups = emptyList(),
                    activity = emptyList(),
                    friends = emptyList(),
                    insights = InsightsSnapshot(),
                )
            }
            return
        }

        dataJobs += viewModelScope.launch {
            appContainer.repository.observeUserProfile(userId).collect { profile ->
                _uiState.update { it.copy(profile = profile) }
            }
        }
        dataJobs += viewModelScope.launch {
            appContainer.repository.observeGroups(userId).collect { groups ->
                _uiState.update { it.copy(groups = groups) }
            }
        }
        dataJobs += viewModelScope.launch {
            appContainer.repository.observeDashboard(userId).collect { dashboard ->
                _uiState.update { it.copy(dashboard = dashboard) }
            }
        }
        dataJobs += viewModelScope.launch {
            appContainer.repository.observeActivity(userId).collect { activity ->
                _uiState.update { it.copy(activity = activity) }
            }
        }
        dataJobs += viewModelScope.launch {
            appContainer.repository.observeFriends(userId).collect { friends ->
                _uiState.update { it.copy(friends = friends) }
            }
        }
        dataJobs += viewModelScope.launch {
            appContainer.repository.observeInsights(userId).collect { insights ->
                _uiState.update { it.copy(insights = insights) }
            }
        }
        dataJobs += viewModelScope.launch {
            appContainer.repository.runMaintenance(userId).onSuccess { deletedCount ->
                if (deletedCount > 0) {
                    _uiState.update {
                        it.copy(
                            maintenanceDeletedCount = deletedCount,
                            message = "Cleaned up $deletedCount old settled records.",
                        )
                    }
                }
            }
        }
    }

    private fun launchResult(
        onSuccess: () -> Unit = {},
        onFailure: () -> Unit = {},
        block: suspend () -> Result<Unit>
    ) {
        viewModelScope.launch {
            block().fold(
                onSuccess = {
                    onSuccess()
                },
                onFailure = { 
                    postMessage(it.message ?: "Something went wrong.")
                    onFailure()
                },
            )
        }
    }

    private fun postMessage(message: String) {
        _uiState.update { it.copy(message = message) }
    }

    class Factory(
        private val appContainer: AppContainer,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SplitItViewModel(appContainer) as T
        }
    }
}
