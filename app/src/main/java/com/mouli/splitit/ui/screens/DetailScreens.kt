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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Check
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
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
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
import com.mouli.splitit.ui.theme.scaled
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
            contentPadding = PaddingValues(start = 20.dp.scaled(), end = 20.dp.scaled(), top = 32.dp.scaled(), bottom = 48.dp.scaled()),
            verticalArrangement = Arrangement.spacedBy(20.dp.scaled()),
        ) {
            item {
                AppHeader(
                    title = "Start a split",
                    subtitle = "Where should this expense go?",
                    leading = {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.padding(end = 8.dp).background(SplitItColors.Card, CircleShape).border(1.dp, SplitItColors.Border, CircleShape)
                        ) { Icon(Icons.Outlined.ArrowBack, null, tint = SplitItColors.Primary) }
                    },
                )
            }
            item {
                ObsidianCard {
                    Row(
                        modifier = Modifier.fillMaxWidth().background(SplitItColors.CardMuted, RoundedCornerShape(20.dp)).padding(6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { showPeople = false },
                            modifier = Modifier.weight(1f).height(48.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (!showPeople) SplitItColors.Primary else Color.Transparent,
                                contentColor = if (!showPeople) Color.White else SplitItColors.TextMuted,
                            ),
                            elevation = if (!showPeople) ButtonDefaults.buttonElevation(defaultElevation = 4.dp) else ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                        ) {
                            Icon(Icons.Outlined.GroupAdd, null, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Group", style = MaterialTheme.typography.labelLarge)
                        }
                        Button(
                            onClick = { showPeople = true },
                            modifier = Modifier.weight(1f).height(48.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (showPeople) SplitItColors.Primary else Color.Transparent,
                                contentColor = if (showPeople) Color.White else SplitItColors.TextMuted,
                            ),
                            elevation = if (showPeople) ButtonDefaults.buttonElevation(defaultElevation = 4.dp) else ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                        ) {
                            Icon(Icons.Outlined.PersonAdd, null, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Person", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
            if (!showPeople) {
                item {
                    SectionHeader(title = "Your groups", actionLabel = "New group", onAction = onCreateGroup)
                }
                if (uiState.groups.isEmpty()) {
                    item {
                        EmptyStateCard(
                            title = "No groups yet",
                            body = "Create a group or switch to Person to split directly.",
                        )
                    }
                } else {
                    items(uiState.groups, key = { it.id }) { group ->
                        ExpenseTargetGroupRow(
                            group = group,
                            onClick = { onSelectGroup(group.id) },
                        )
                    }
                }
            } else {
                item {
                    ObsidianCard {
                        SearchField(value = query, onValueChange = { query = it }, placeholder = "Search name or email")
                    }
                }
                if (results.isNotEmpty()) {
                    item { SectionHeader(title = "Search results") }
                    items(results, key = { it.uid }) { person ->
                        DirectPersonRow(profile = person, onClick = { onSelectPerson(person) })
                    }
                }
                if (recentPeople.isNotEmpty()) {
                    item { SectionHeader(title = "Recent people") }
                    items(recentPeople, key = { it.uid }) { person ->
                        DirectPersonRow(profile = person, onClick = { onSelectPerson(person) })
                    }
                }
                if (recentPeople.isEmpty() && results.isEmpty() && query.isBlank()) {
                    item {
                        EmptyStateCard(
                            title = "Find someone",
                            body = "Search for a registered user to start a direct split.",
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

    ScreenBackdrop {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp.scaled(), end = 20.dp.scaled(), top = 32.dp.scaled(), bottom = 48.dp.scaled()),
            verticalArrangement = Arrangement.spacedBy(20.dp.scaled()),
        ) {
            item {
                AppHeader(
                    title = "Create Group",
                    subtitle = "Start a new shared circle",
                    leading = {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.padding(end = 8.dp).background(SplitItColors.Card, CircleShape).border(1.dp, SplitItColors.Border, CircleShape)
                        ) {
                            Icon(Icons.Outlined.ArrowBack, contentDescription = "Back", tint = SplitItColors.Primary)
                        }
                    },
                )
            }
            item {
                ObsidianCard {
                    AppBadge(icon = Icons.Outlined.GroupAdd, label = "Group Details")
                    Spacer(modifier = Modifier.height(20.dp))
                    BorderedField(value = name, onValueChange = { name = it }, label = "Group Name")
                    Spacer(modifier = Modifier.height(24.dp))
                    Text("Category", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        GroupType.entries.forEach { groupType ->
                            ChoiceChip(
                                label = groupType.name.lowercase().replaceFirstChar(Char::uppercase),
                                selected = type == groupType,
                                onClick = { type = groupType },
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(SplitItColors.CardMuted.copy(alpha = 0.5f))
                            .toggleable(value = simplifyDebts, onValueChange = { simplifyDebts = it })
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Checkbox(
                            checked = simplifyDebts, 
                            onCheckedChange = null,
                            colors = CheckboxDefaults.colors(checkedColor = SplitItColors.Primary)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text("Simplify debts", fontWeight = FontWeight.Bold)
                            Text("Auto-calculate net balances", style = MaterialTheme.typography.bodySmall, color = SplitItColors.TextMuted)
                        }
                    }
                }
            }
            item {
                ObsidianCard {
                    SectionHeader(title = "Add Members")
                    Spacer(modifier = Modifier.height(12.dp))
                    SearchField(value = query, onValueChange = { query = it }, placeholder = "Search by email or name")
                    Spacer(modifier = Modifier.height(16.dp))
                    if (results.isEmpty() && query.isBlank()) {
                        Text("Search for people to add to this group.", color = SplitItColors.TextMuted, style = MaterialTheme.typography.bodyMedium)
                    }
                    results.forEach { user ->
                        SelectableUserRow(
                            profile = user,
                            selected = user.uid in selectedIds,
                            onToggle = {
                                if (user.uid in selectedIds) selectedIds.remove(user.uid) else selectedIds.add(user.uid)
                            },
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
            item {
                Button(
                    onClick = { onCreateGroup(name, type, selectedIds.toList(), simplifyDebts) },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(20.dp),
                    enabled = name.isNotBlank(),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
                ) {
                    Text("Create Group", style = MaterialTheme.typography.titleMedium)
                }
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
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val currentUserId = uiState.session.userId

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
    val groupSubtitle = if (snapshot.group.isDirect) "Personal 1:1 Split" else "${snapshot.group.members.size} members"

    ScreenBackdrop {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp.scaled(), end = 20.dp.scaled(), top = 32.dp.scaled(), bottom = 120.dp.scaled()),
            verticalArrangement = Arrangement.spacedBy(16.dp.scaled()),
        ) {
            item {
                AppHeader(
                    title = groupTitle,
                    subtitle = groupSubtitle,
                    leading = {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.padding(end = 8.dp).background(SplitItColors.Card, CircleShape).border(1.dp, SplitItColors.Border, CircleShape)
                        ) { Icon(Icons.Outlined.ArrowBack, null, tint = SplitItColors.Primary) }
                    },
                    trailing = {
                        IconButton(
                            onClick = onOpenSettings,
                            modifier = Modifier.background(SplitItColors.Card, CircleShape).border(1.dp, SplitItColors.Border, CircleShape)
                        ) { Icon(Icons.Outlined.Settings, null, tint = SplitItColors.Primary) }
                    },
                )
            }
            item {
                ObsidianCard {
                    SectionHeader(title = if (snapshot.group.isDirect) "Shared Spend" else "Group Spend")
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(snapshot.totalSpent.asInr(), style = MaterialTheme.typography.displayMedium, fontWeight = FontWeight.Black, color = SplitItColors.Primary)
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = onAddExpense, 
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(20.dp),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp)
                    ) {
                        Icon(Icons.Filled.Add, null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Add Expense", style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
            if (snapshot.simplifiedDebts.isNotEmpty()) {
                item { SectionHeader(title = "Settlements") }
                items(snapshot.simplifiedDebts, key = { "${it.payerId}-${it.payeeId}-${it.amount}" }) { transfer ->
                    val payer = snapshot.members.firstOrNull { it.profile.uid == transfer.payerId }?.profile
                    val payee = snapshot.members.firstOrNull { it.profile.uid == transfer.payeeId }?.profile
                    val canSettle = transfer.payerId == currentUserId
                    ObsidianCard(
                        modifier = if (canSettle) Modifier.clickable { onSettleUp(transfer.payeeId, transfer.amount) } else Modifier,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Avatar(profile = if (transfer.payerId == currentUserId) payee else payer, size = 48.dp)
                            Spacer(modifier = Modifier.size(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    if (transfer.payerId == currentUserId) "You owe ${payee?.name ?: "member"}"
                                    else "${payer?.name ?: "Member"} owes ${if (transfer.payeeId == currentUserId) "you" else payee?.name ?: "member"}",
                                    style = MaterialTheme.typography.titleMedium,
                                )
                                if (canSettle) {
                                    Text("Tap to settle up", style = MaterialTheme.typography.bodySmall, color = SplitItColors.Primary)
                                }
                            }
                            Text(
                                transfer.amount.asInr(), 
                                color = if (canSettle) SplitItColors.Negative else SplitItColors.Positive,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                }
            }
            item { SectionHeader(title = "Expense History") }
            items(snapshot.expenses, key = { it.id }) { expense ->
                LedgerRow(
                    title = expense.description,
                    subtitle = "${expense.category.label} | ${expense.timestamp.asShortDate()}",
                    amount = expense.amount.asInr(),
                    accent = if (expense.paidBy == currentUserId) SplitItColors.Positive else SplitItColors.TextMuted,
                    onClick = { onEditExpense(expense.id) },
                )
            }
            if (snapshot.expenses.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = "Clear slate",
                        body = "No expenses recorded here yet.",
                    )
                }
            }
        }
    }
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
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val currentUserId = uiState.session.userId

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

    ScreenBackdrop {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp.scaled(), end = 20.dp.scaled(), top = 32.dp.scaled(), bottom = 48.dp.scaled()),
            verticalArrangement = Arrangement.spacedBy(20.dp.scaled()),
        ) {
            item {
                AppHeader(
                    title = if (snapshot.group.isDirect) "Split Settings" else "Group Settings",
                    subtitle = if (snapshot.group.isDirect) "Managing your 1:1 split" else snapshot.group.name,
                    leading = {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.padding(end = 8.dp).background(SplitItColors.Card, CircleShape).border(1.dp, SplitItColors.Border, CircleShape)
                        ) { Icon(Icons.Outlined.ArrowBack, null, tint = SplitItColors.Primary) }
                    },
                )
            }
            if (!snapshot.group.isDirect) {
                item {
                    ObsidianCard {
                        BorderedField(value = name, onValueChange = { name = it }, label = "Group Name")
                        Spacer(modifier = Modifier.height(20.dp))
                        Text("Category", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(12.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            GroupType.entries.forEach { groupType ->
                                ChoiceChip(groupType.name.lowercase().replaceFirstChar(Char::uppercase), type == groupType) { type = groupType }
                            }
                        }
                    }
                }
            }
            item {
                ObsidianCard {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(SplitItColors.CardMuted.copy(alpha = 0.5f))
                            .toggleable(value = simplify, onValueChange = { simplify = it })
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Checkbox(checked = simplify, onCheckedChange = null, colors = CheckboxDefaults.colors(checkedColor = SplitItColors.Primary))
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text("Simplify debts", fontWeight = FontWeight.Bold)
                            Text("Minimize transactions between members", style = MaterialTheme.typography.bodySmall, color = SplitItColors.TextMuted)
                        }
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                    Button(
                        onClick = { viewModel.updateGroup(groupId, name, type, simplify, onDone) }, 
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Text("Save Preferences", style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
            if (!snapshot.group.isDirect) {
                item { SectionHeader(title = "Members", actionLabel = "Add", onAction = onAddPeople) }
                items(snapshot.members, key = { it.profile.uid }) { member ->
                    ObsidianCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Avatar(profile = member.profile, size = 48.dp)
                            Spacer(modifier = Modifier.size(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(member.profile.name, style = MaterialTheme.typography.titleMedium)
                                Text(member.profile.email, style = MaterialTheme.typography.bodySmall, color = SplitItColors.TextMuted)
                            }
                            if (member.profile.uid != currentUserId) {
                                TextButton(onClick = { viewModel.removeMember(groupId, member.profile.uid) }) {
                                    Text("Remove", color = SplitItColors.Negative, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
            item {
                Button(
                    onClick = { viewModel.deleteGroup(groupId, onDeleted) },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SplitItColors.Negative.copy(alpha = 0.1f), contentColor = SplitItColors.Negative),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                ) {
                    Icon(Icons.Outlined.Delete, null)
                    Spacer(modifier = Modifier.size(12.dp))
                    Text(if (snapshot.group.isDirect) "Delete Split" else "Delete Group", style = MaterialTheme.typography.titleMedium)
                }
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

    ScreenBackdrop {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp.scaled(), end = 20.dp.scaled(), top = 32.dp.scaled(), bottom = 48.dp.scaled()),
            verticalArrangement = Arrangement.spacedBy(20.dp.scaled()),
        ) {
            item {
                AppHeader(
                    title = "Add People",
                    subtitle = "Expand your circle",
                    leading = {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.padding(end = 8.dp).background(SplitItColors.Card, CircleShape).border(1.dp, SplitItColors.Border, CircleShape)
                        ) { Icon(Icons.Outlined.ArrowBack, null, tint = SplitItColors.Primary) }
                    },
                    trailing = {
                        Button(
                            onClick = { viewModel.addMembers(groupId, selectedUsers.map { it.uid }) { onBack() } },
                            shape = RoundedCornerShape(12.dp),
                            enabled = selectedUsers.isNotEmpty()
                        ) {
                            Text("Done")
                        }
                    },
                )
            }
            item { 
                ObsidianCard {
                    SearchField(value = query, onValueChange = { query = it }, placeholder = "Search name, email or phone") 
                }
            }
            if (!contactsGranted) {
                item {
                    ObsidianCard {
                        Text("Connect your contacts", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Find friends faster by syncing your device contacts.", style = MaterialTheme.typography.bodyMedium, color = SplitItColors.TextMuted)
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { permissionLauncher.launch(Manifest.permission.READ_CONTACTS) }, 
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text("Enable Contacts Search")
                        }
                    }
                }
            }
            if (userResults.isNotEmpty()) {
                item { SectionHeader(title = "Split-It Users") }
                items(userResults, key = { it.uid }) { user ->
                    SelectableUserRow(user, selectedUsers.any { it.uid == user.uid }) {
                        if (selectedUsers.any { it.uid == user.uid }) selectedUsers.removeAll { it.uid == user.uid } else selectedUsers.add(user)
                    }
                }
            }
            if (contactResults.isNotEmpty()) {
                item { SectionHeader(title = "From Contacts") }
                items(contactResults, key = { it.id }) { contact ->
                    ContactInviteRow(contact = contact)
                }
            }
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
            subtitle = "This group was removed.",
        )
        return
    }
    val snapshot = detail ?: run {
        LoadingScreen(onBack = onBack, title = "Loading form")
        return
    }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val currentUserId = uiState.session.userId ?: return
    val scope = rememberCoroutineScope()
    var amountText by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var merchant by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(ExpenseCategory.FOOD) }
    var paidBy by remember { mutableStateOf(currentUserId) }
    var splitMode by remember { mutableStateOf(SplitMode.EQUAL) }
    val participants = remember(snapshot.group.id) { mutableStateListOf<String>().apply { addAll(snapshot.group.members) } }
    val splitValues = remember(snapshot.group.id) { mutableStateMapOf<String, String>() }
    var savePreferred by remember { mutableStateOf(false) }
    var receiptDraft by remember { mutableStateOf<ReceiptDraft?>(null) }
    var receiptBytes by remember { mutableStateOf<ByteArray?>(null) }
    var initializedExpenseId by remember(expenseId) { mutableStateOf<String?>(null) }
    val existingExpense = expenseId?.let { targetId -> snapshot.expenses.firstOrNull { it.id == targetId } }
    var isSubmitting by remember { mutableStateOf(false) }
    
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
    val groupName = if (snapshot.group.isDirect) {
        snapshot.members.firstOrNull { it.profile.uid != currentUserId }?.profile?.name ?: "Direct Split"
    } else {
        snapshot.group.name
    }
    var showSplitDetails by remember(snapshot.group.id) { mutableStateOf(false) }
    val parsedAmount = amountText.toDoubleOrNull()
    val baseValid = parsedAmount != null && parsedAmount > 0.0 && description.isNotBlank() && participants.isNotEmpty()
    
    val saveExpense: (SplitInput, Boolean) -> Unit = { input, rememberPreferred ->
        isSubmitting = true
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
            isSubmitting = false
            onSaved()
        }
        val onError = {
            isSubmitting = false
        }
        if (expenseId.isNullOrBlank()) {
            viewModel.addExpense(request, finishSave, onError)
        } else {
            viewModel.updateExpense(expenseId, request, finishSave, onError)
        }
    }

    var showDeleteConfirmation by remember { mutableStateOf(false) }

    ScreenBackdrop {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp.scaled(), end = 20.dp.scaled(), top = 32.dp.scaled(), bottom = 48.dp.scaled()),
            verticalArrangement = Arrangement.spacedBy(20.dp.scaled()),
        ) {
            item {
                AppHeader(
                    title = if (isEditing) "Edit Expense" else "Add Expense",
                    subtitle = if (snapshot.group.isDirect) "Splitting with $groupName" else groupName,
                    leading = {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.padding(end = 8.dp).background(SplitItColors.Card, CircleShape).border(1.dp, SplitItColors.Border, CircleShape)
                        ) { Icon(Icons.Outlined.ArrowBack, null, tint = SplitItColors.Primary) }
                    },
                )
            }
            item {
                ObsidianCard {
                    AppBadge(icon = Icons.Outlined.CameraAlt, label = "Smart Scan")
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(
                            onClick = { cameraLauncher.launch(null) }, 
                            modifier = Modifier.weight(1f).height(48.dp),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Icon(Icons.Outlined.CameraAlt, null, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Camera")
                        }
                        Button(
                            onClick = {
                                pickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            modifier = Modifier.weight(1f).height(48.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SplitItColors.CardMuted, contentColor = SplitItColors.Primary)
                        ) {
                            Icon(Icons.Outlined.ReceiptLong, null, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Gallery")
                        }
                    }
                    receiptDraft?.let {
                        Spacer(modifier = Modifier.height(12.dp))
                        Box(modifier = Modifier.fillMaxWidth().background(SplitItColors.Positive.copy(alpha = 0.1f), RoundedCornerShape(12.dp)).padding(12.dp)) {
                            Text("Detected: ${it.merchantName ?: "Bill"} - ${it.amount?.asInr() ?: ""}", color = SplitItColors.Positive, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
            item {
                ObsidianCard {
                    AppBadge(icon = Icons.Outlined.Payments, label = "Expense Data")
                    Spacer(modifier = Modifier.height(20.dp))
                    val keyboardController = LocalSoftwareKeyboardController.current
                    val focusManager = LocalFocusManager.current
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Amount") },
                        prefix = { Text("\u20B9 ") },
                        textStyle = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Black, color = SplitItColors.Primary),
                        singleLine = true,
                        shape = RoundedCornerShape(20.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = {
                            keyboardController?.hide()
                            focusManager.clearFocus()
                        }),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedBorderColor = SplitItColors.Border,
                            focusedBorderColor = SplitItColors.Primary,
                            unfocusedContainerColor = SplitItColors.Card.copy(alpha = 0.3f),
                            focusedContainerColor = SplitItColors.Card.copy(alpha = 0.5f)
                        )
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    BorderedField(description, { description = it }, "Description")
                    Spacer(modifier = Modifier.height(12.dp))
                    BorderedField(merchant, { merchant = it }, "Merchant (Optional)")
                    Spacer(modifier = Modifier.height(24.dp))
                    Text("Category", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        ExpenseCategory.entries.forEach { expenseCategory ->
                            ChoiceChip(expenseCategory.label, category == expenseCategory) { category = expenseCategory }
                        }
                    }
                }
            }
            item {
                ObsidianCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Split Details", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("${splitMode.name.lowercase().replaceFirstChar(Char::uppercase)} | ${participants.size} participants", style = MaterialTheme.typography.bodySmall, color = SplitItColors.TextMuted)
                        }
                        Button(
                            onClick = { showSplitDetails = true },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SplitItColors.Primary.copy(alpha = 0.1f), contentColor = SplitItColors.Primary)
                        ) {
                            Text("Change")
                        }
                    }
                }
            }
            item {
                Button(
                    onClick = { saveExpense(SplitInput(mode = splitMode, values = splitValues.mapValues { it.value.toDoubleOrNull() ?: 0.0 }), savePreferred) },
                    modifier = Modifier.fillMaxWidth().height(64.dp),
                    enabled = baseValid && !isSubmitting,
                    shape = RoundedCornerShape(24.dp),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
                ) {
                    if (isSubmitting) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Outlined.Check, null)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(if (isEditing) "Update Expense" else "Save Expense", style = MaterialTheme.typography.titleLarge)
                    }
                }
            }

            if (isEditing) {
                item {
                    Button(
                        onClick = { showDeleteConfirmation = true },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SplitItColors.Negative.copy(alpha = 0.1f), contentColor = SplitItColors.Negative),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                    ) {
                        Icon(Icons.Outlined.Delete, null)
                        Spacer(modifier = Modifier.size(12.dp))
                        Text("Delete Expense", style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }
    }

    if (showDeleteConfirmation && expenseId != null) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showDeleteConfirmation = false },
            title = { Text("Delete Expense?") },
            text = { Text("This will permanently remove this expense and update everyone's balances.") },
            confirmButton = {
                androidx.compose.material3.TextButton(
                    onClick = {
                        viewModel.deleteExpense(expenseId) {
                            showDeleteConfirmation = false
                            onSaved()
                        }
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = SplitItColors.Negative)
                ) {
                    Text("Delete", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { showDeleteConfirmation = false }) {
                    Text("Cancel")
                }
            },
            containerColor = SplitItColors.Card,
            titleContentColor = Color.White,
            textContentColor = SplitItColors.TextMuted,
        )
    }
    
    if (showSplitDetails) {
        ModalBottomSheet(
            onDismissRequest = { showSplitDetails = false },
            containerColor = SplitItColors.Card,
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 24.dp).padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Text("Split Options", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black)
                
                Text("Share Style", fontWeight = FontWeight.Bold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SplitMode.entries.forEach { mode ->
                        ChoiceChip(mode.name.lowercase().replaceFirstChar(Char::uppercase), splitMode == mode) { splitMode = mode }
                    }
                }
                
                Text("Paid by", fontWeight = FontWeight.Bold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    snapshot.members.forEach { member ->
                        ChoiceChip(member.profile.name, paidBy == member.profile.uid) { paidBy = member.profile.uid }
                    }
                }
                
                Text("Participating", fontWeight = FontWeight.Bold)
                snapshot.members.forEach { member ->
                    val isPart = member.profile.uid in participants
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isPart) SplitItColors.Primary.copy(alpha = 0.05f) else Color.Transparent)
                            .clickable {
                                if (isPart) participants.remove(member.profile.uid) else participants.add(member.profile.uid)
                            }
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Checkbox(
                            checked = isPart,
                            onCheckedChange = { if (it) participants.add(member.profile.uid) else participants.remove(member.profile.uid) },
                            colors = CheckboxDefaults.colors(checkedColor = SplitItColors.Primary)
                        )
                        Avatar(member.profile, 40.dp)
                        Spacer(modifier = Modifier.size(12.dp))
                        Text(member.profile.name, modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                        
                        if (splitMode != SplitMode.EQUAL && isPart) {
                            OutlinedTextField(
                                value = splitValues[member.profile.uid].orEmpty(),
                                onValueChange = { splitValues[member.profile.uid] = it },
                                modifier = Modifier.fillMaxWidth(0.5f),
                                label = { Text(if (splitMode == SplitMode.PERCENTAGE) "%" else "\u20B9") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp)
                            )
                        }
                    }
                }
                
                if (participants.size == 2) {
                    Row(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).toggleable(value = savePreferred, onValueChange = { savePreferred = it }).padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Checkbox(checked = savePreferred, onCheckedChange = null, colors = CheckboxDefaults.colors(checkedColor = SplitItColors.Primary))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Save as preferred split for this person")
                    }
                }
                
                Button(
                    onClick = { showSplitDetails = false },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text("Confirm Options", style = MaterialTheme.typography.titleMedium)
                }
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
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val currentUserId = uiState.session.userId ?: return
    var method by remember { mutableStateOf(SettlementMethod.UPI) }
    var isSubmitting by remember { mutableStateOf(false) }
    val payee = snapshot.members.firstOrNull { it.profile.uid == payeeId }?.profile

    ScreenBackdrop {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp.scaled(), end = 20.dp.scaled(), top = 32.dp.scaled(), bottom = 48.dp.scaled()),
            verticalArrangement = Arrangement.spacedBy(20.dp.scaled()),
        ) {
            item { 
                AppHeader(
                    title = "Settle Up", 
                    subtitle = snapshot.group.name, 
                    leading = {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.padding(end = 8.dp).background(SplitItColors.Card, CircleShape).border(1.dp, SplitItColors.Border, CircleShape)
                        ) { Icon(Icons.Outlined.ArrowBack, null, tint = SplitItColors.Primary) }
                    }
                ) 
            }
            item { 
                ObsidianCard { 
                    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        Avatar(payee, 84.dp)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Paying ${payee?.name ?: "Member"}", style = MaterialTheme.typography.titleLarge)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(amount.asInr(), style = MaterialTheme.typography.displayMedium, fontWeight = FontWeight.Black, color = SplitItColors.Primary)
                    }
                } 
            }
            item {
                ObsidianCard {
                    Text("Payment Method", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(12.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SettlementMethod.entries.forEach { candidate ->
                            ChoiceChip(candidate.label, method == candidate) { method = candidate }
                        }
                    }
                }
            }
            item {
                Button(
                    onClick = {
                        isSubmitting = true
                        viewModel.settleUp(
                            SettlementRequest(groupId = groupId, payer = currentUserId, payee = payeeId, amount = amount, method = method),
                            onSaved = { 
                                isSubmitting = false
                                onSettled() 
                            },
                            onError = { isSubmitting = false }
                        )
                    }, 
                    modifier = Modifier.fillMaxWidth().height(64.dp),
                    enabled = !isSubmitting,
                    shape = RoundedCornerShape(24.dp),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
                ) {
                    if (isSubmitting) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp)
                    } else {
                        Text("Confirm Settlement", style = MaterialTheme.typography.titleLarge)
                    }
                }
            }
        }
    }
}

@Composable
private fun ChoiceChip(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)) },
        shape = RoundedCornerShape(16.dp),
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = SplitItColors.Primary,
            selectedLabelColor = Color.White,
        ),
        border = FilterChipDefaults.filterChipBorder(
            borderColor = SplitItColors.Border,
            selectedBorderColor = SplitItColors.Primary,
            borderWidth = 1.dp,
            selectedBorderWidth = 1.dp,
            enabled = true,
            selected = selected
        )
    )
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
                    .size(52.dp)
                    .background(SplitItColors.CardMuted, RoundedCornerShape(16.dp))
                    .border(1.dp, SplitItColors.Border, RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Outlined.GroupAdd, null, tint = SplitItColors.Primary, modifier = Modifier.size(24.dp))
            }
            Spacer(modifier = Modifier.size(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(if (group.isDirect) "Direct Split" else group.name, style = MaterialTheme.typography.titleLarge)
                Text(
                    if (group.isDirect) "Personal thread" else "${group.members.size} members",
                    color = SplitItColors.TextMuted,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Icon(Icons.Filled.Add, null, tint = SplitItColors.Primary)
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
            Avatar(profile, 48.dp)
            Spacer(modifier = Modifier.size(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(profile.name, style = MaterialTheme.typography.titleLarge)
                Text(profile.email, color = SplitItColors.TextMuted, style = MaterialTheme.typography.bodySmall)
            }
            Icon(Icons.Filled.Add, null, tint = SplitItColors.Primary)
        }
    }
}

@Composable
private fun SearchField(value: String, onValueChange: (String) -> Unit, placeholder: String) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        leadingIcon = { Icon(Icons.Outlined.Search, null, tint = SplitItColors.Primary) },
        placeholder = { Text(placeholder) },
        shape = RoundedCornerShape(16.dp),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = {
            keyboardController?.hide()
            focusManager.clearFocus()
        }),
        colors = OutlinedTextFieldDefaults.colors(
            unfocusedBorderColor = SplitItColors.Border,
            focusedBorderColor = SplitItColors.Primary,
            unfocusedContainerColor = SplitItColors.Card.copy(alpha = 0.3f),
            focusedContainerColor = SplitItColors.Card.copy(alpha = 0.5f)
        )
    )
}

@Composable
private fun SelectableUserRow(profile: UserProfile, selected: Boolean, onToggle: () -> Unit) {
    ObsidianCard(modifier = Modifier.clickable(onClick = onToggle)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Avatar(profile, 48.dp)
            Spacer(modifier = Modifier.size(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(profile.name, style = MaterialTheme.typography.titleMedium)
                Text(profile.email, style = MaterialTheme.typography.bodySmall, color = SplitItColors.TextMuted)
            }
            Checkbox(
                checked = selected, 
                onCheckedChange = { onToggle() },
                colors = CheckboxDefaults.colors(checkedColor = SplitItColors.Primary)
            )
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
                    .size(48.dp)
                    .background(SplitItColors.CardMuted, CircleShape)
                    .border(1.dp, SplitItColors.Border, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(contact.name.initials(), fontWeight = FontWeight.Black, color = SplitItColors.Primary)
            }
            Spacer(modifier = Modifier.size(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(contact.name, style = MaterialTheme.typography.titleMedium)
                Text(contact.phone ?: contact.email ?: "Invite contact", style = MaterialTheme.typography.bodySmall, color = SplitItColors.TextMuted)
            }
            TextButton(
                onClick = {
                    val intent = when {
                        !contact.email.isNullOrBlank() -> Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${contact.email}"))
                        !contact.phone.isNullOrBlank() -> Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:${contact.phone}"))
                        else -> null
                    }
                    intent?.let { context.startActivity(it) }
                },
                modifier = Modifier.background(SplitItColors.Primary.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
            ) {
                Icon(if (!contact.email.isNullOrBlank()) Icons.Outlined.Email else Icons.Outlined.Phone, null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.size(6.dp))
                Text("Invite", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun LoadingScreen(onBack: () -> Unit, title: String) {
    ScreenBackdrop {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            CircularProgressIndicator(color = SplitItColors.Primary)
            Spacer(modifier = Modifier.height(24.dp))
            Text(title, style = MaterialTheme.typography.headlineSmall)
            Spacer(modifier = Modifier.height(32.dp))
            TextButton(onClick = onBack) { 
                Icon(Icons.Outlined.ArrowBack, null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Cancel") 
            }
        }
    }
}
