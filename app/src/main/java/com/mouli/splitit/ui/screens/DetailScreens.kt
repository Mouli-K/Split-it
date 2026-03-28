package com.mouli.splitit.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.GroupAdd
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import android.Manifest
import android.content.Intent
import android.net.Uri
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mouli.splitit.core.DeviceContact
import com.mouli.splitit.core.ExpenseCategory
import com.mouli.splitit.core.ExpenseRequest
import com.mouli.splitit.core.PreferredSplit
import com.mouli.splitit.core.ReceiptDraft
import com.mouli.splitit.core.SettlementMethod
import com.mouli.splitit.core.SettlementRequest
import com.mouli.splitit.core.SplitInput
import com.mouli.splitit.core.SplitMode
import com.mouli.splitit.core.GroupDetailSnapshot
import com.mouli.splitit.core.GroupType
import com.mouli.splitit.core.UserProfile
import com.mouli.splitit.core.asInr
import com.mouli.splitit.core.asShortDate
import com.mouli.splitit.core.initials
import com.mouli.splitit.ui.theme.SplitItColors
import com.mouli.splitit.ui.viewmodel.SplitItViewModel
import java.time.Instant
import kotlinx.coroutines.launch

@Composable
fun ExpenseTargetScreen(
    uiState: com.mouli.splitit.ui.viewmodel.SplitItUiState,
    onBack: () -> Unit,
    onCreateGroup: () -> Unit,
    onSelectGroup: (String) -> Unit,
    onSelectPerson: (UserProfile) -> Unit,
    searchUsers: suspend (String) -> List<UserProfile>,
) {
    val currentUserId = uiState.session.userId
    var showPeople by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var results by remember { mutableStateOf<List<UserProfile>>(emptyList()) }
    val recentPeople = uiState.friends.map { it.friend }.distinctBy { it.uid }

    LaunchedEffect(showPeople, query, currentUserId) {
        results = if (showPeople && query.isNotBlank()) {
            searchUsers(query).filterNot { it.uid == currentUserId }
        } else {
            emptyList()
        }
    }

    ScreenBackdrop {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 48.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                AppHeader(
                    title = "Start a split",
                    subtitle = "Choose a group or a single person for this expense.",
                    leading = { IconButton(onClick = onBack) { Icon(Icons.Outlined.ArrowBack, null) } },
                )
            }
            item {
                ObsidianCard {
                    Text("Where should this expense go?", style = MaterialTheme.typography.titleLarge)
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(
                            onClick = { showPeople = false },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (!showPeople) SplitItColors.Primary else SplitItColors.CardMuted,
                                contentColor = if (!showPeople) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            ),
                        ) {
                            Icon(Icons.Outlined.GroupAdd, null)
                            Spacer(modifier = Modifier.size(8.dp))
                            Text("Group")
                        }
                        Button(
                            onClick = { showPeople = true },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (showPeople) SplitItColors.Primary else SplitItColors.CardMuted,
                                contentColor = if (showPeople) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            ),
                        ) {
                            Icon(Icons.Outlined.PersonAdd, null)
                            Spacer(modifier = Modifier.size(8.dp))
                            Text("Person")
                        }
                    }
                }
            }
            if (!showPeople) {
                item {
                    ObsidianCard {
                        SectionHeader(title = "Your groups", actionLabel = "Create", onAction = onCreateGroup)
                        Spacer(modifier = Modifier.height(12.dp))
                        if (uiState.groups.isEmpty()) {
                            EmptyStateCard(
                                title = "No groups yet",
                                body = "Create a group or switch to Person to split directly with someone.",
                            )
                        } else {
                            uiState.groups.forEach { group ->
                                ExpenseTargetGroupRow(
                                    group = group,
                                    onClick = { onSelectGroup(group.id) },
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                            }
                        }
                    }
                }
            } else {
                item {
                    ObsidianCard {
                        SectionHeader(title = "Split with a person")
                        Spacer(modifier = Modifier.height(12.dp))
                        SearchField(value = query, onValueChange = { query = it }, placeholder = "Search by name or email")
                    }
                }
                if (recentPeople.isNotEmpty()) {
                    item { SectionHeader(title = "Recent people") }
                    items(recentPeople, key = { it.uid }) { person ->
                        DirectPersonRow(profile = person, onClick = { onSelectPerson(person) })
                    }
                }
                if (results.isNotEmpty()) {
                    item { SectionHeader(title = "Search results") }
                    items(results, key = { it.uid }) { person ->
                        DirectPersonRow(profile = person, onClick = { onSelectPerson(person) })
                    }
                }
                if (recentPeople.isEmpty() && results.isEmpty()) {
                    item {
                        EmptyStateCard(
                            title = "Find someone to split with",
                            body = "Search for a registered Split.it user to start a direct expense without creating a group first.",
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CreateGroupScreen(
    onBack: () -> Unit,
    onCreateGroup: (String, GroupType, List<String>, Boolean) -> Unit,
    searchUsers: suspend (String) -> List<UserProfile>,
) {
    var name by remember { mutableStateOf("") }
    var type by remember { mutableStateOf(GroupType.TRAVEL) }
    var simplifyDebts by remember { mutableStateOf(true) }
    var query by remember { mutableStateOf("") }
    var results by remember { mutableStateOf<List<UserProfile>>(emptyList()) }
    val selectedIds = remember { mutableStateListOf<String>() }

    LaunchedEffect(query) {
        results = if (query.isBlank()) emptyList() else searchUsers(query)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 48.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            AppHeader(
                title = "Create Group",
                subtitle = "Build a shared circle with real members",
                leading = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Outlined.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        }
        item {
            ObsidianCard {
                Icon(Icons.Outlined.GroupAdd, contentDescription = null, tint = SplitItColors.Primary)
                Spacer(modifier = Modifier.height(12.dp))
                BorderedField(value = name, onValueChange = { name = it }, label = "Group name")
                Spacer(modifier = Modifier.height(16.dp))
                SectionHeader(title = "Group Type")
                Spacer(modifier = Modifier.height(12.dp))
                androidx.compose.foundation.layout.FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    GroupType.entries.forEach { groupType ->
                        ChoiceChip(
                            label = groupType.name.lowercase().replaceFirstChar(Char::uppercase),
                            selected = type == groupType,
                            onClick = { type = groupType },
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .toggleable(value = simplifyDebts, onValueChange = { simplifyDebts = it }),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(checked = simplifyDebts, onCheckedChange = null)
                    Text("Simplify debts", fontWeight = FontWeight.Bold)
                }
            }
        }
        item {
            ObsidianCard {
                SectionHeader(title = "Add Members")
                Spacer(modifier = Modifier.height(12.dp))
                SearchField(value = query, onValueChange = { query = it }, placeholder = "Search by email or name")
                Spacer(modifier = Modifier.height(12.dp))
                results.forEach { user ->
                    SelectableUserRow(
                        profile = user,
                        selected = user.uid in selectedIds,
                        onToggle = {
                            if (user.uid in selectedIds) selectedIds.remove(user.uid) else selectedIds.add(user.uid)
                        },
                    )
                }
            }
        }
        item {
            Button(
                onClick = { onCreateGroup(name, type, selectedIds.toList(), simplifyDebts) },
                modifier = Modifier.fillMaxWidth(),
                enabled = name.isNotBlank(),
            ) {
                Text("Create Group")
            }
        }
    }
}

@Composable
fun GroupDetailScreen(
    viewModel: SplitItViewModel,
    groupId: String,
    onBack: () -> Unit,
    onOpenSettings: () -> Unit,
    onSettleUp: (String, Double) -> Unit,
    onAddExpense: () -> Unit,
    onEditExpense: (String) -> Unit,
) {
    var groupMissing by remember(groupId) { mutableStateOf(false) }
    val detail by produceState<GroupDetailSnapshot?>(initialValue = null, key1 = groupId) {
        try {
            viewModel.observeGroupDetail(groupId).collect { value = it }
        } catch (_: IllegalStateException) {
            groupMissing = true
        }
    }
    val currentUserId = viewModel.uiState.collectAsStateWithLifecycle().value.session.userId

    if (groupMissing) {
        LaunchedEffect(groupId) { onBack() }
        AppLoadingScreen(
            title = "Group removed",
            subtitle = "Taking you back to the previous screen.",
        )
        return
    }

    if (detail == null) {
        LoadingScreen(onBack = onBack, title = "Loading group")
        return
    }

    val snapshot = detail!!
    val groupTitle = if (snapshot.group.isDirect) {
        snapshot.members.firstOrNull { it.profile.uid != currentUserId }?.profile?.name ?: "Direct split"
    } else {
        snapshot.group.name
    }
    val groupSubtitle = if (snapshot.group.isDirect) "One-to-one shared expenses" else "${snapshot.group.members.size} members"

    ScreenBackdrop {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                AppHeader(
                    title = groupTitle,
                    subtitle = groupSubtitle,
                    leading = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Outlined.ArrowBack, contentDescription = "Back")
                        }
                    },
                    trailing = {
                        IconButton(onClick = onOpenSettings) {
                            Icon(Icons.Outlined.Settings, contentDescription = "Settings")
                        }
                    },
                )
            }
            item {
                ObsidianCard {
                    SectionHeader(title = if (snapshot.group.isDirect) "Total Shared Spend" else "Total Group Spend")
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(snapshot.totalSpent.asInr(), style = MaterialTheme.typography.displayMedium)
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(onClick = onAddExpense, modifier = Modifier.fillMaxWidth()) {
                        Text("Add Expense")
                    }
                }
            }
            item { SectionHeader(title = "Simplified Debts") }
            items(snapshot.simplifiedDebts, key = { "${it.payerId}-${it.payeeId}-${it.amount}" }) { transfer ->
                val payer = snapshot.members.firstOrNull { it.profile.uid == transfer.payerId }?.profile
                val payee = snapshot.members.firstOrNull { it.profile.uid == transfer.payeeId }?.profile
                val canSettle = transfer.payerId == currentUserId
                ObsidianCard(
                    modifier = if (canSettle) Modifier.clickable { onSettleUp(transfer.payeeId, transfer.amount) } else Modifier,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Avatar(profile = payer, size = 40.dp)
                        Spacer(modifier = Modifier.size(12.dp))
                        Text(
                            if (transfer.payerId == currentUserId) "You owe ${payee?.name ?: "member"}"
                            else "${payer?.name ?: "Member"} owes ${if (transfer.payeeId == currentUserId) "you" else payee?.name ?: "member"}",
                            modifier = Modifier.weight(1f),
                            fontWeight = FontWeight.Bold,
                        )
                        Text(transfer.amount.asInr(), color = if (canSettle) SplitItColors.Negative else SplitItColors.Positive)
                    }
                }
            }
            item { SectionHeader(title = "Expense Ledger") }
            items(snapshot.expenses, key = { it.id }) { expense ->
                LedgerRow(
                    title = expense.description,
                    subtitle = "${expense.category.label} | ${expense.timestamp.asShortDate()}",
                    amount = expense.amount.asInr(),
                    accent = if (expense.paidBy == currentUserId) SplitItColors.Positive else SplitItColors.TextMuted,
                    onClick = { onEditExpense(expense.id) },
                )
            }
        }
    }
    return

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            AppHeader(
                title = snapshot.group.name,
                subtitle = "${snapshot.group.members.size} members",
                leading = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Outlined.ArrowBack, contentDescription = "Back")
                    }
                },
                trailing = {
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Outlined.Settings, contentDescription = "Settings")
                    }
                },
            )
        }
        item {
            ObsidianCard {
                SectionHeader(title = "Total Group Spend")
                Spacer(modifier = Modifier.height(12.dp))
                Text(snapshot.totalSpent.asInr(), style = MaterialTheme.typography.displayMedium)
                Spacer(modifier = Modifier.height(12.dp))
                Button(onClick = onAddExpense, modifier = Modifier.fillMaxWidth()) {
                    Text("Add Expense")
                }
            }
        }
        item { SectionHeader(title = "Simplified Debts") }
        items(snapshot.simplifiedDebts, key = { "${it.payerId}-${it.payeeId}-${it.amount}" }) { transfer ->
            val payer = snapshot.members.firstOrNull { it.profile.uid == transfer.payerId }?.profile
            val payee = snapshot.members.firstOrNull { it.profile.uid == transfer.payeeId }?.profile
            val canSettle = transfer.payerId == currentUserId
            ObsidianCard(
                modifier = if (canSettle) Modifier.clickable { onSettleUp(transfer.payeeId, transfer.amount) } else Modifier,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Avatar(profile = payer, size = 40.dp)
                    Spacer(modifier = Modifier.size(12.dp))
                    Text(
                        if (transfer.payerId == currentUserId) "You owe ${payee?.name ?: "member"}"
                        else "${payer?.name ?: "Member"} owes ${if (transfer.payeeId == currentUserId) "you" else payee?.name ?: "member"}",
                        modifier = Modifier.weight(1f),
                        fontWeight = FontWeight.Bold,
                    )
                    Text(transfer.amount.asInr(), color = if (canSettle) SplitItColors.Negative else SplitItColors.Positive)
                }
            }
        }
        item { SectionHeader(title = "Expense Ledger") }
        items(snapshot.expenses, key = { it.id }) { expense ->
            LedgerRow(
                title = expense.description,
                subtitle = "${expense.category.label} • ${expense.timestamp.asShortDate()}",
                amount = expense.amount.asInr(),
                accent = if (expense.paidBy == currentUserId) SplitItColors.Positive else SplitItColors.TextMuted,
            )
        }
    }
}

@Composable
private fun ChoiceChip(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = SplitItColors.Primary,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
        ),
    )
}

@Composable
fun GroupSettingsScreen(
    viewModel: SplitItViewModel,
    groupId: String,
    onBack: () -> Unit,
    onDone: () -> Unit,
    onAddPeople: () -> Unit,
    onDeleted: () -> Unit,
) {
    var groupMissing by remember(groupId) { mutableStateOf(false) }
    val detail by produceState<GroupDetailSnapshot?>(initialValue = null, key1 = groupId) {
        try {
            viewModel.observeGroupDetail(groupId).collect { value = it }
        } catch (_: IllegalStateException) {
            groupMissing = true
        }
    }
    if (groupMissing) {
        LaunchedEffect(groupId) { onDeleted() }
        AppLoadingScreen(
            title = "Group removed",
            subtitle = "Returning to your groups.",
        )
        return
    }
    val snapshot = detail ?: run {
        LoadingScreen(onBack = onBack, title = "Loading settings")
        return
    }
    var name by remember(snapshot.group.id) { mutableStateOf(snapshot.group.name) }
    var type by remember(snapshot.group.id) { mutableStateOf(snapshot.group.type) }
    var simplify by remember(snapshot.group.id) { mutableStateOf(snapshot.group.simplifyDebts) }

    if (snapshot.group.isDirect) {
        val peerName = snapshot.members.firstOrNull { it.profile.uid != viewModel.uiState.collectAsStateWithLifecycle().value.session.userId }?.profile?.name
            ?: "this person"
        ScreenBackdrop {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 48.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                item {
                    AppHeader(
                        title = "Direct Split",
                        subtitle = peerName,
                        leading = { IconButton(onClick = onBack) { Icon(Icons.Outlined.ArrowBack, null) } },
                    )
                }
                item {
                    ObsidianCard {
                        Text("This is a one-to-one expense thread.", style = MaterialTheme.typography.titleLarge)
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            "People are managed automatically here, so you do not need to add members or change the group type.",
                            color = SplitItColors.TextMuted,
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Checkbox(checked = simplify, onCheckedChange = { simplify = it })
                            Text("Simplify debts", fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(onClick = { viewModel.updateGroup(groupId, snapshot.group.name, snapshot.group.type, simplify, onDone) }, modifier = Modifier.fillMaxWidth()) {
                            Text("Save Preferences")
                        }
                    }
                }
                item {
                    Button(
                        onClick = { viewModel.deleteGroup(groupId, onDeleted) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = SplitItColors.Negative, contentColor = MaterialTheme.colorScheme.onError),
                    ) {
                        Icon(Icons.Outlined.Delete, null)
                        Spacer(modifier = Modifier.size(8.dp))
                        Text("Delete Direct Split")
                    }
                }
            }
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 48.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            AppHeader(
                title = "Group Settings",
                subtitle = snapshot.group.name,
                leading = { IconButton(onClick = onBack) { Icon(Icons.Outlined.ArrowBack, null) } },
            )
        }
        item {
            ObsidianCard {
                BorderedField(value = name, onValueChange = { name = it }, label = "Group name")
                Spacer(modifier = Modifier.height(12.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    GroupType.entries.forEach { groupType ->
                        ChoiceChip(groupType.name.lowercase().replaceFirstChar(Char::uppercase), type == groupType) { type = groupType }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .toggleable(value = simplify, onValueChange = { simplify = it }),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(checked = simplify, onCheckedChange = null)
                    Text("Simplify debts")
                }
                Spacer(modifier = Modifier.height(12.dp))
                Button(onClick = { viewModel.updateGroup(groupId, name, type, simplify, onDone) }, modifier = Modifier.fillMaxWidth()) {
                    Text("Save Changes")
                }
            }
        }
        item { SectionHeader(title = "Members", actionLabel = "Add", onAction = onAddPeople) }
        items(snapshot.members, key = { it.profile.uid }) { member ->
            ObsidianCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Avatar(profile = member.profile, size = 40.dp)
                    Spacer(modifier = Modifier.size(12.dp))
                    Text(member.profile.name, modifier = Modifier.weight(1f))
                    TextButton(onClick = { viewModel.removeMember(groupId, member.profile.uid) }) {
                        Text("Remove", color = SplitItColors.Negative)
                    }
                }
            }
        }
        item {
            Button(
                onClick = { viewModel.deleteGroup(groupId, onDeleted) },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = SplitItColors.Negative, contentColor = MaterialTheme.colorScheme.onError),
            ) {
                Icon(Icons.Outlined.Delete, null)
                Spacer(modifier = Modifier.size(8.dp))
                Text("Delete Group")
            }
        }
    }
}

@Composable
fun AddPeopleScreen(
    viewModel: SplitItViewModel,
    groupId: String,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    var userResults by remember { mutableStateOf<List<UserProfile>>(emptyList()) }
    var contactResults by remember { mutableStateOf<List<DeviceContact>>(emptyList()) }
    val selectedUsers = remember { mutableStateListOf<UserProfile>() }
    var contactsGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) == android.content.pm.PackageManager.PERMISSION_GRANTED,
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { contactsGranted = it }

    LaunchedEffect(query, contactsGranted) {
        userResults = if (query.isBlank()) emptyList() else viewModel.searchUsers(query)
        contactResults = if (contactsGranted && query.isNotBlank()) viewModel.searchContacts(query) else emptyList()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 48.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            AppHeader(
                title = "Add People",
                subtitle = "Search members or invite contacts",
                leading = { IconButton(onClick = onBack) { Icon(Icons.Outlined.ArrowBack, null) } },
                trailing = {
                    TextButton(onClick = { viewModel.addMembers(groupId, selectedUsers.map { it.uid }) { onBack() } }) {
                        Text("Done")
                    }
                },
            )
        }
        item { SearchField(value = query, onValueChange = { query = it }, placeholder = "Search name, email or phone") }
        if (!contactsGranted) {
            item {
                Button(onClick = { permissionLauncher.launch(Manifest.permission.READ_CONTACTS) }, modifier = Modifier.fillMaxWidth()) {
                    Text("Enable Contacts Search")
                }
            }
        }
        items(userResults, key = { it.uid }) { user ->
            SelectableUserRow(user, selectedUsers.any { it.uid == user.uid }) {
                if (selectedUsers.any { it.uid == user.uid }) selectedUsers.removeAll { it.uid == user.uid } else selectedUsers.add(user)
            }
        }
        items(contactResults, key = { it.id }) { contact ->
            ContactInviteRow(contact = contact)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddExpenseScreen(
    viewModel: SplitItViewModel,
    groupId: String,
    expenseId: String?,
    onBack: () -> Unit,
    onSaved: () -> Unit,
) {
    var groupMissing by remember(groupId) { mutableStateOf(false) }
    val detail by produceState<GroupDetailSnapshot?>(initialValue = null, key1 = groupId) {
        try {
            viewModel.observeGroupDetail(groupId).collect { value = it }
        } catch (_: IllegalStateException) {
            groupMissing = true
        }
    }
    if (groupMissing) {
        LaunchedEffect(groupId) { onBack() }
        AppLoadingScreen(
            title = "Expense unavailable",
            subtitle = "The group was removed, so this expense can no longer be edited.",
        )
        return
    }
    val snapshot = detail ?: run {
        LoadingScreen(onBack = onBack, title = "Loading expense form")
        return
    }
    val currentUserId = viewModel.uiState.collectAsStateWithLifecycle().value.session.userId ?: return
    val scope = rememberCoroutineScope()
    var amountText by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var merchant by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(ExpenseCategory.FOOD) }
    var paidBy by remember { mutableStateOf(currentUserId) }
    var splitMode by remember { mutableStateOf(com.mouli.splitit.core.SplitMode.EQUAL) }
    val participants = remember(snapshot.group.id) { mutableStateListOf<String>().apply { addAll(snapshot.group.members) } }
    val splitValues = remember(snapshot.group.id) { mutableStateMapOf<String, String>() }
    var savePreferred by remember { mutableStateOf(false) }
    var receiptDraft by remember { mutableStateOf<ReceiptDraft?>(null) }
    var receiptBytes by remember { mutableStateOf<ByteArray?>(null) }
    var initializedExpenseId by remember(expenseId) { mutableStateOf<String?>(null) }
    val existingExpense = expenseId?.let { targetId -> snapshot.expenses.firstOrNull { it.id == targetId } }
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        if (bitmap != null) {
            scope.launch {
                viewModel.scanReceiptBitmap(bitmap).onSuccess { (draft, bytes) ->
                    receiptDraft = draft
                    receiptBytes = bytes
                    draft.amount?.let { amountText = it.toString() }
                    draft.merchantName?.let { merchant = it; if (description.isBlank()) description = it }
                }.onFailure { viewModel.showMessage(it.message ?: "Could not scan receipt.") }
            }
        }
    }
    val pickerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            scope.launch {
                viewModel.scanReceiptUri(uri).onSuccess { (draft, bytes) ->
                    receiptDraft = draft
                    receiptBytes = bytes
                    draft.amount?.let { amountText = it.toString() }
                    draft.merchantName?.let { merchant = it; if (description.isBlank()) description = it }
                }.onFailure { viewModel.showMessage(it.message ?: "Could not scan receipt.") }
            }
        }
    }

    LaunchedEffect(participants.toList()) {
        val friendId = participants.firstOrNull { it != currentUserId }
        if (participants.size == 2 && friendId != null) {
            val preferred = viewModel.loadPreferredSplits(listOf(friendId))[friendId]
            if (preferred != null) {
                splitMode = preferred.mode
                splitValues.clear()
                preferred.values.forEach { (key, value) -> splitValues[key] = value.toString() }
            }
        }
    }

    LaunchedEffect(existingExpense?.id) {
        if (existingExpense != null && initializedExpenseId != existingExpense.id) {
            initializedExpenseId = existingExpense.id
            amountText = existingExpense.amount.toString()
            description = existingExpense.description
            merchant = existingExpense.merchantName.orEmpty()
            category = existingExpense.category
            paidBy = existingExpense.paidBy
            splitMode = existingExpense.splitMode
            participants.clear()
            participants.addAll(existingExpense.participants)
            splitValues.clear()
            existingExpense.splitTemplate.forEach { (key, value) ->
                splitValues[key] = value.toString()
            }
        }
    }

    val isEditing = existingExpense != null
    val expenseTitle = if (snapshot.group.isDirect) {
        snapshot.members.firstOrNull { it.profile.uid != currentUserId }?.profile?.name ?: "Direct split"
    } else {
        snapshot.group.name
    }
    var showSplitDetails by remember(snapshot.group.id) { mutableStateOf(false) }
    val parsedAmount = amountText.toDoubleOrNull()
    val baseValid = parsedAmount != null && parsedAmount > 0.0 && description.isNotBlank() && participants.isNotEmpty()
    val saveExpense: (SplitInput, Boolean) -> Unit = { input, rememberPreferred ->
        val request = ExpenseRequest(
            groupId = groupId,
            paidBy = paidBy,
            amount = parsedAmount ?: 0.0,
            splitInput = input,
            participants = participants.toList(),
            category = category,
            description = description,
            merchantName = merchant.ifBlank { receiptDraft?.merchantName },
            timestamp = Instant.now(),
            receiptBytes = receiptBytes,
        )
        val finishSave = {
            if (rememberPreferred && participants.size == 2) {
                participants.firstOrNull { it != currentUserId }?.let { friendId ->
                    viewModel.savePreferredSplit(PreferredSplit(friendUid = friendId, mode = input.mode, values = input.values))
                }
            }
            onSaved()
        }
        if (expenseId.isNullOrBlank()) {
            viewModel.addExpense(request, finishSave)
        } else {
            viewModel.updateExpense(expenseId, request, finishSave)
        }
    }
    val splitAccent = Color(0xFF42ADA4)
    val splitSummary = "${splitMode.name.lowercase().replaceFirstChar(Char::uppercase)} split | ${participants.size} people"

    ScreenBackdrop {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 48.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                AppHeader(
                    title = if (isEditing) "Edit Expense" else "Add Expense",
                    subtitle = if (snapshot.group.isDirect) "Split with $expenseTitle" else expenseTitle,
                    leading = { IconButton(onClick = onBack) { Icon(Icons.Outlined.ArrowBack, null) } },
                )
            }
            item {
                ObsidianCard {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(onClick = { cameraLauncher.launch(null) }, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Outlined.CameraAlt, null)
                            Spacer(modifier = Modifier.size(8.dp))
                            Text("Scan")
                        }
                        Button(
                            onClick = {
                                pickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = SplitItColors.CardMuted),
                        ) {
                            Icon(Icons.Outlined.ReceiptLong, null)
                            Spacer(modifier = Modifier.size(8.dp))
                            Text("Gallery")
                        }
                    }
                    receiptDraft?.let {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            "Detected ${it.merchantName.orEmpty()} ${it.amount?.asInr().orEmpty()}",
                            color = SplitItColors.TextMuted,
                        )
                    }
                }
            }
            item {
                ObsidianCard {
                    AppBadge(icon = Icons.Outlined.Payments, label = "Step 1 of 2")
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Amount") },
                        prefix = { Text("\u20B9") },
                        textStyle = MaterialTheme.typography.displayMedium,
                        singleLine = true,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    BorderedField(description, { description = it }, "Description")
                    Spacer(modifier = Modifier.height(12.dp))
                    BorderedField(merchant, { merchant = it }, "Merchant")
                    Spacer(modifier = Modifier.height(12.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ExpenseCategory.entries.forEach { expenseCategory ->
                            ChoiceChip(expenseCategory.label, category == expenseCategory) { category = expenseCategory }
                        }
                    }
                    Spacer(modifier = Modifier.height(18.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(
                            onClick = { saveExpense(SplitInput(mode = SplitMode.EQUAL), false) },
                            modifier = Modifier.weight(1f),
                            enabled = baseValid,
                        ) {
                            Text(if (isEditing) "Update equally" else "Save equally")
                        }
                        Button(
                            onClick = { showSplitDetails = true },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = splitAccent, contentColor = Color(0xFF0D0E0F)),
                            enabled = baseValid,
                        ) {
                            Text("Split options")
                        }
                    }
                }
            }
            item {
                ObsidianCard {
                    AppBadge(icon = Icons.Outlined.Settings, label = "Step 2 in popup")
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Current split", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(splitSummary, color = SplitItColors.TextMuted)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Tap Split options to edit share style, payer, and participants in a separate floating sheet.",
                        color = SplitItColors.TextMuted,
                    )
                }
            }
        }
    }
    if (showSplitDetails) {
        ModalBottomSheet(
            onDismissRequest = { showSplitDetails = false },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                AppBadge(icon = Icons.Outlined.Settings, label = "Split options")
                Text("Customize the share", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "Keep the main expense clean, and handle share logic in a focused pop-up sheet.",
                    color = SplitItColors.TextMuted,
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SplitMode.entries.forEach { mode ->
                        ChoiceChip(mode.name.lowercase().replaceFirstChar(Char::uppercase), splitMode == mode) { splitMode = mode }
                    }
                }
                Text("Paid by", fontWeight = FontWeight.Bold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    snapshot.members.forEach { member ->
                        ChoiceChip(member.profile.name, paidBy == member.profile.uid) { paidBy = member.profile.uid }
                    }
                }
                Text("Participants", fontWeight = FontWeight.Bold)
                snapshot.members.forEach { member ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                if (member.profile.uid in participants) participants.remove(member.profile.uid) else participants.add(member.profile.uid)
                            },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Checkbox(
                            checked = member.profile.uid in participants,
                            onCheckedChange = {
                                if (it) participants.add(member.profile.uid) else participants.remove(member.profile.uid)
                            },
                        )
                        Avatar(member.profile, 36.dp)
                        Spacer(modifier = Modifier.size(10.dp))
                        Text(member.profile.name, modifier = Modifier.weight(1f))
                        if (splitMode != SplitMode.EQUAL && member.profile.uid in participants) {
                            OutlinedTextField(
                                value = splitValues[member.profile.uid].orEmpty(),
                                onValueChange = { splitValues[member.profile.uid] = it },
                                modifier = Modifier.fillMaxWidth(0.42f),
                                label = { Text(if (splitMode == SplitMode.PERCENTAGE) "%" else "Value") },
                                singleLine = true,
                            )
                        }
                    }
                }
                if (participants.size == 2) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .toggleable(value = savePreferred, onValueChange = { savePreferred = it }),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Checkbox(checked = savePreferred, onCheckedChange = null)
                        Text("Remember this split for next time")
                    }
                }
                Button(
                    onClick = {
                        saveExpense(
                            SplitInput(
                                mode = splitMode,
                                values = splitValues.mapValues { it.value.toDoubleOrNull() ?: 0.0 },
                            ),
                            savePreferred,
                        )
                        showSplitDetails = false
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = splitAccent, contentColor = Color(0xFF0D0E0F)),
                    enabled = baseValid,
                ) {
                    Icon(Icons.Outlined.Payments, null)
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(if (isEditing) "Apply and update" else "Apply and save")
                }
                Spacer(modifier = Modifier.height(6.dp))
            }
        }
    }
    return

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 48.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item { AppHeader(title = "Add Expense", subtitle = snapshot.group.name, leading = { IconButton(onClick = onBack) { Icon(Icons.Outlined.ArrowBack, null) } }) }
        item {
            ObsidianCard {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(onClick = { cameraLauncher.launch(null) }, modifier = Modifier.weight(1f)) { Text("Camera") }
                    Button(
                        onClick = {
                            pickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        modifier = Modifier.weight(1f),
                    ) { Text("Gallery") }
                }
                receiptDraft?.let {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Detected ${it.merchantName.orEmpty()} ${it.amount?.asInr().orEmpty()}", color = SplitItColors.TextMuted)
                }
            }
        }
        item { ObsidianCard { BorderedField(amountText, { amountText = it }, "Amount"); Spacer(modifier = Modifier.height(8.dp)); BorderedField(description, { description = it }, "Description"); Spacer(modifier = Modifier.height(8.dp)); BorderedField(merchant, { merchant = it }, "Merchant") } }
        item {
            ObsidianCard {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ExpenseCategory.entries.forEach { expenseCategory ->
                        ChoiceChip(expenseCategory.label, category == expenseCategory) { category = expenseCategory }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    com.mouli.splitit.core.SplitMode.entries.forEach { mode ->
                        ChoiceChip(mode.name.lowercase().replaceFirstChar(Char::uppercase), splitMode == mode) { splitMode = mode }
                    }
                }
            }
        }
        item {
            ObsidianCard {
                Text("Paid by", fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    snapshot.members.forEach { member ->
                        ChoiceChip(member.profile.name, paidBy == member.profile.uid) { paidBy = member.profile.uid }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                snapshot.members.forEach { member ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                if (member.profile.uid in participants) participants.remove(member.profile.uid) else participants.add(member.profile.uid)
                            },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Checkbox(
                            checked = member.profile.uid in participants,
                            onCheckedChange = {
                                if (it) participants.add(member.profile.uid) else participants.remove(member.profile.uid)
                            },
                        )
                        Text(member.profile.name, modifier = Modifier.weight(1f))
                        if (splitMode != com.mouli.splitit.core.SplitMode.EQUAL && member.profile.uid in participants) {
                            OutlinedTextField(
                                value = splitValues[member.profile.uid].orEmpty(),
                                onValueChange = { splitValues[member.profile.uid] = it },
                                modifier = Modifier.fillMaxWidth(0.45f),
                                label = { Text(if (splitMode == com.mouli.splitit.core.SplitMode.PERCENTAGE) "%" else "Value") },
                            )
                        }
                    }
                }
                if (participants.size == 2) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .toggleable(value = savePreferred, onValueChange = { savePreferred = it }),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Checkbox(checked = savePreferred, onCheckedChange = null)
                        Text("Save as preferred split")
                    }
                }
            }
        }
        item {
            Button(
                onClick = {
                    val input = SplitInput(mode = splitMode, values = splitValues.mapValues { it.value.toDoubleOrNull() ?: 0.0 })
                    viewModel.addExpense(
                        ExpenseRequest(
                            groupId = groupId,
                            paidBy = paidBy,
                            amount = amountText.toDoubleOrNull() ?: 0.0,
                            splitInput = input,
                            participants = participants.toList(),
                            category = category,
                            description = description,
                            merchantName = merchant.ifBlank { receiptDraft?.merchantName },
                            timestamp = Instant.now(),
                            receiptBytes = receiptBytes,
                        ),
                    ) {
                        if (savePreferred && participants.size == 2) {
                            participants.firstOrNull { it != currentUserId }?.let { friendId ->
                                viewModel.savePreferredSplit(PreferredSplit(friendUid = friendId, mode = splitMode, values = input.values))
                            }
                        }
                        onSaved()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = amountText.toDoubleOrNull() != null && description.isNotBlank() && participants.isNotEmpty(),
            ) {
                Icon(Icons.Outlined.Payments, null)
                Spacer(modifier = Modifier.size(8.dp))
                Text("Save Expense")
            }
        }
    }
}

@Composable
fun SettleUpScreen(
    viewModel: SplitItViewModel,
    groupId: String,
    payeeId: String,
    amount: Double,
    onBack: () -> Unit,
    onSettled: () -> Unit,
) {
    val detail by produceState<GroupDetailSnapshot?>(initialValue = null, key1 = groupId) {
        viewModel.observeGroupDetail(groupId).collect { value = it }
    }
    val snapshot = detail ?: run {
        LoadingScreen(onBack = onBack, title = "Loading settlement")
        return
    }
    val currentUserId = viewModel.uiState.collectAsStateWithLifecycle().value.session.userId ?: return
    var method by remember { mutableStateOf(SettlementMethod.UPI) }
    val payee = snapshot.members.firstOrNull { it.profile.uid == payeeId }?.profile

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 48.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item { AppHeader(title = "Settle Up", subtitle = snapshot.group.name, leading = { IconButton(onClick = onBack) { Icon(Icons.Outlined.ArrowBack, null) } }) }
        item { ObsidianCard { Avatar(payee, 72.dp); Spacer(modifier = Modifier.height(12.dp)); Text("Paying ${payee?.name ?: "member"}"); Text(amount.asInr(), style = MaterialTheme.typography.displayMedium) } }
        item {
            ObsidianCard {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SettlementMethod.entries.forEach { candidate ->
                        ChoiceChip(candidate.label, method == candidate) { method = candidate }
                    }
                }
            }
        }
        item {
            Button(onClick = {
                viewModel.settleUp(
                    SettlementRequest(groupId = groupId, payer = currentUserId, payee = payeeId, amount = amount, method = method),
                    onSettled,
                )
            }, modifier = Modifier.fillMaxWidth()) {
                Text("Confirm Settlement")
            }
        }
    }
}

@Composable
private fun ExpenseTargetGroupRow(
    group: com.mouli.splitit.core.Group,
    onClick: () -> Unit,
) {
    ObsidianCard(modifier = Modifier.clickable(onClick = onClick)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(SplitItColors.CardMuted, CircleShape)
                    .border(1.dp, SplitItColors.Border, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Outlined.GroupAdd, null, tint = SplitItColors.Primary)
            }
            Spacer(modifier = Modifier.size(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(if (group.isDirect) "Direct split" else group.name, style = MaterialTheme.typography.titleMedium)
                Text(
                    if (group.isDirect) "One person" else "${group.members.size} members",
                    color = SplitItColors.TextMuted,
                )
            }
            TextButton(onClick = onClick) { Text("Use") }
        }
    }
}

@Composable
private fun DirectPersonRow(
    profile: UserProfile,
    onClick: () -> Unit,
) {
    ObsidianCard(modifier = Modifier.clickable(onClick = onClick)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Avatar(profile, 42.dp)
            Spacer(modifier = Modifier.size(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(profile.name, style = MaterialTheme.typography.titleMedium)
                Text(profile.email, color = SplitItColors.TextMuted)
            }
            TextButton(onClick = onClick) { Text("Split") }
        }
    }
}

@Composable
private fun SearchField(value: String, onValueChange: (String) -> Unit, placeholder: String) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        leadingIcon = { Icon(Icons.Outlined.Search, null) },
        placeholder = { Text(placeholder) },
    )
}

@Composable
private fun SelectableUserRow(profile: UserProfile, selected: Boolean, onToggle: () -> Unit) {
    ObsidianCard(modifier = Modifier.clickable(onClick = onToggle)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Avatar(profile, 40.dp)
            Spacer(modifier = Modifier.size(12.dp))
            Text(profile.name, modifier = Modifier.weight(1f))
            Checkbox(checked = selected, onCheckedChange = { onToggle() })
        }
    }
}

@Composable
private fun ContactInviteRow(contact: DeviceContact) {
    val context = LocalContext.current
    ObsidianCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(SplitItColors.CardMuted, CircleShape)
                    .border(1.dp, SplitItColors.Border, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(contact.name.initials())
            }
            Spacer(modifier = Modifier.size(12.dp))
            Text(contact.name, modifier = Modifier.weight(1f))
            TextButton(onClick = {
                val intent = when {
                    !contact.email.isNullOrBlank() -> Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${contact.email}"))
                    !contact.phone.isNullOrBlank() -> Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:${contact.phone}"))
                    else -> null
                }
                intent?.let { context.startActivity(it) }
            }) {
                Icon(if (!contact.email.isNullOrBlank()) Icons.Outlined.Email else Icons.Outlined.Phone, null)
                Spacer(modifier = Modifier.size(6.dp))
                Text("Invite")
            }
        }
    }
}

@Composable
private fun LoadingScreen(onBack: () -> Unit, title: String) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        IconButton(onClick = onBack) { Icon(Icons.Outlined.ArrowBack, null) }
        CircularProgressIndicator()
        Spacer(modifier = Modifier.height(12.dp))
        Text(title)
    }
}
