package com.mouli.splitit.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Contacts
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Logout
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.TrendingDown
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mouli.splitit.core.AuthSession
import com.mouli.splitit.core.ActivityItem
import com.mouli.splitit.core.FriendBalance
import com.mouli.splitit.core.Group
import com.mouli.splitit.core.InsightsSnapshot
import com.mouli.splitit.core.UserProfile
import com.mouli.splitit.core.asInr
import com.mouli.splitit.core.asShortDate
import com.mouli.splitit.core.initials
import com.mouli.splitit.ui.theme.SplitItColors
import com.mouli.splitit.ui.theme.ThemeMode
import com.mouli.splitit.ui.theme.scaled
import com.mouli.splitit.ui.viewmodel.SplitItUiState
import com.mouli.splitit.ui.viewmodel.SplitItViewModel
import androidx.compose.material.icons.filled.Add

@Composable
fun SetupRequiredScreen() {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        ScreenBackdrop {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                AppBadge(icon = Icons.Outlined.Bolt, label = "Firebase Setup")
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = "Split-It needs a real Firebase project before Google sign-in and sync can run.",
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Add your downloaded google-services.json file at app/google-services.json, then sync and run again from Android Studio.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = SplitItColors.TextMuted,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(32.dp))
                ObsidianCard {
                    Text("1. Create a Firebase Android app", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("2. Enable Google sign-in", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("3. Add Firestore and Storage", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("4. Place google-services.json in app/", style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}

@Composable
fun AuthScreen(
    onSignIn: (String, String) -> Unit,
    onSignUp: (String, String, String) -> Unit,
    onGoogleSignIn: () -> Unit,
) {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        ScreenBackdrop {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 64.dp),
                verticalArrangement = Arrangement.spacedBy(28.dp),
            ) {
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(92.dp)
                                .background(
                                    brush = Brush.linearGradient(listOf(SplitItColors.Primary, SplitItColors.Accent)),
                                    shape = RoundedCornerShape(28.dp),
                                )
                                .shadow(16.dp, RoundedCornerShape(28.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("₹", color = Color.White, style = MaterialTheme.typography.displayMedium)
                        }
                        Spacer(modifier = Modifier.height(20.dp))
                        Text(
                            "Split-It",
                            style = MaterialTheme.typography.displayMedium,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            "Shared expenses, beautifully simplified",
                            color = SplitItColors.TextMuted,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
                item {
                    ObsidianCard {
                        AppBadge(icon = Icons.Outlined.Verified, label = "Premium Experience")
                        Spacer(modifier = Modifier.height(24.dp))
                        Text(
                            text = "Split smarter,\nnot harder.",
                            style = MaterialTheme.typography.displayMedium,
                            lineHeight = androidx.compose.ui.unit.TextUnit.Unspecified
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Manage group bills, track individual debts, and scan receipts with AI. All synced in real-time.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = SplitItColors.TextMuted,
                        )
                        Spacer(modifier = Modifier.height(40.dp))
                        Button(
                            onClick = onGoogleSignIn,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(64.dp),
                            shape = RoundedCornerShape(24.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                            ),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
                        ) {
                            Icon(Icons.Outlined.AccountBalanceWallet, contentDescription = null)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("Get Started with Google", style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                        MetricCard(
                            title = "AI Scanning",
                            value = "Instant",
                            positive = true,
                            modifier = Modifier.weight(1f),
                            icon = Icons.Outlined.CameraAlt,
                        )
                        MetricCard(
                            title = "Cloud Sync",
                            value = "Real-time",
                            positive = true,
                            modifier = Modifier.weight(1f),
                            icon = Icons.Outlined.Bolt,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun OnboardingScreen(
    session: AuthSession,
    profile: UserProfile,
    onSave: (String, String, String, String) -> Unit,
    onSignOut: () -> Unit,
) {
    var firstName by remember(profile.uid) { mutableStateOf(profile.firstName.ifBlank { session.displayName?.substringBefore(" ").orEmpty() }) }
    var lastName by remember(profile.uid) { mutableStateOf(profile.lastName.ifBlank { session.displayName?.substringAfter(" ", "").orEmpty() }) }
    var phoneNumber by remember(profile.uid) { mutableStateOf(profile.phoneNumber) }
    var email by remember(profile.uid) { mutableStateOf(profile.email.ifBlank { session.email.orEmpty() }) }
    val isValid = firstName.isNotBlank() && phoneNumber.isNotBlank() && email.isNotBlank()

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        ScreenBackdrop {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 48.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                item {
                    AppHeader(
                        title = "Complete profile",
                        subtitle = "Just once, then you are ready to split.",
                    )
                }
                item {
                    ObsidianCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Avatar(profile = profile, size = 72.dp)
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(session.displayName ?: "New member", style = MaterialTheme.typography.titleLarge)
                                Text(session.email ?: "Google account connected", color = SplitItColors.TextMuted)
                            }
                            AppBadge(icon = Icons.Outlined.CheckCircle, label = "New User")
                        }
                    }
                }
                item {
                    ObsidianCard {
                        Text("Personal details", style = MaterialTheme.typography.titleLarge)
                        Spacer(modifier = Modifier.height(20.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            BorderedField(
                                value = firstName,
                                onValueChange = { firstName = it },
                                label = "First name",
                                modifier = Modifier.weight(1f),
                            )
                            BorderedField(
                                value = lastName,
                                onValueChange = { lastName = it },
                                label = "Last name",
                                modifier = Modifier.weight(1f),
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        BorderedField(
                            value = phoneNumber,
                            onValueChange = { phoneNumber = it },
                            label = "Phone number",
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        BorderedField(
                            value = email,
                            onValueChange = { email = it },
                            label = "Email address",
                        )
                        Spacer(modifier = Modifier.height(32.dp))
                        Button(
                            onClick = { onSave(firstName, lastName, phoneNumber, email) },
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            enabled = isValid,
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Text("Continue to Split-It", style = MaterialTheme.typography.titleMedium)
                        }
                        TextButton(onClick = onSignOut, modifier = Modifier.fillMaxWidth()) {
                            Text("Use a different Google account")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AppLoadingScreen(title: String, subtitle: String) {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        ScreenBackdrop {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .background(SplitItColors.Primary.copy(alpha = 0.1f), CircleShape)
                        .border(1.dp, SplitItColors.Primary.copy(alpha = 0.2f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Outlined.Bolt, contentDescription = null, tint = SplitItColors.Primary, modifier = Modifier.size(32.dp))
                }
                Spacer(modifier = Modifier.height(24.dp))
                Text(title, style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
                Spacer(modifier = Modifier.height(12.dp))
                Text(subtitle, color = SplitItColors.TextMuted, textAlign = TextAlign.Center, style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}

@Composable
fun HomeScreen(
    uiState: SplitItUiState,
    viewModel: SplitItViewModel,
    onOpenGroup: (String) -> Unit,
    onAddExpense: (String) -> Unit,
) {
    val profile = uiState.profile
    val activeGroups = uiState.groups.filter { !it.isDirect }

    ScreenBackdrop {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp.scaled(), end = 20.dp.scaled(), top = 32.dp.scaled(), bottom = 120.dp.scaled()),
            verticalArrangement = Arrangement.spacedBy(20.dp.scaled()),
        ) {
            item {
                AppHeader(
                    title = "Split-It",
                    subtitle = "Hello, ${profile?.firstName ?: "there"}",
                    trailing = {
                        IconButton(
                            onClick = { viewModel.setNotificationsEnabled(!uiState.notificationsEnabled) },
                            modifier = Modifier.background(SplitItColors.Card, CircleShape).border(1.dp, SplitItColors.Border, CircleShape)
                        ) {
                            Icon(
                                if (uiState.notificationsEnabled) Icons.Outlined.Notifications else Icons.Outlined.NotificationsOff,
                                contentDescription = null,
                                tint = if (uiState.notificationsEnabled) SplitItColors.Primary else SplitItColors.TextMuted
                            )
                        }
                    },
                )
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    MetricCard(
                        title = "You are owed",
                        value = uiState.dashboard.totalOwedToYou.asInr(),
                        positive = true,
                        modifier = Modifier.weight(1f),
                        icon = Icons.Outlined.TrendingUp,
                    )
                    MetricCard(
                        title = "You owe",
                        value = uiState.dashboard.totalYouOwe.asInr(),
                        positive = false,
                        modifier = Modifier.weight(1f),
                        icon = Icons.Outlined.TrendingDown,
                    )
                }
            }
            item {
                SectionHeader(title = "Active Groups", actionLabel = if (activeGroups.isNotEmpty()) "View all" else null)
            }
            items(activeGroups.take(4), key = { it.id }) { group ->
                GroupCard(
                    group = group,
                    onClick = { onOpenGroup(group.id) },
                    onAddExpense = { onAddExpense(group.id) },
                )
            }
            if (activeGroups.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = "No active groups",
                        body = "Create a group to start tracking shared expenses with friends or family.",
                    )
                }
            }
            item {
                SectionHeader(title = "Recent Transactions")
            }
            items(uiState.dashboard.recentExpenses.take(6), key = { it.id }) { expense ->
                LedgerRow(
                    title = expense.description,
                    subtitle = expense.merchantName ?: expense.category.label,
                    amount = expense.amount.asInr(),
                    accent = if (expense.paidBy == uiState.session.userId) SplitItColors.Positive else SplitItColors.TextMuted,
                )
            }
        }
    }
}

@Composable
fun GroupsScreen(
    uiState: SplitItUiState,
    onOpenGroup: (String) -> Unit,
    onCreateGroup: () -> Unit,
    onManageFriends: () -> Unit,
) {
    ScreenBackdrop {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp.scaled(), end = 20.dp.scaled(), top = 32.dp.scaled(), bottom = 120.dp.scaled()),
            verticalArrangement = Arrangement.spacedBy(20.dp.scaled()),
        ) {
            item {
                AppHeader(
                    title = "Groups",
                    subtitle = "${uiState.groups.size} active circles",
                    trailing = {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(
                                onClick = onCreateGroup,
                                modifier = Modifier.background(SplitItColors.Primary.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                            ) {
                                Text("New group")
                            }
                        }
                    },
                )
            }
            items(uiState.groups, key = { it.id }) { group ->
                val friendId = group.members.firstOrNull { it != uiState.session.userId }
                val friendName = uiState.friends.firstOrNull { it.friend.uid == friendId }?.friend?.name
                GroupCard(
                    group = group,
                    title = if (group.isDirect) friendName else null,
                    onClick = { onOpenGroup(group.id) },
                )
            }
            item {
                SectionHeader(title = "Friend Balances", actionLabel = "Manage", onAction = onManageFriends)
            }
            items(uiState.friends.take(6), key = { it.friend.uid }) { friend ->
                FriendRow(friend = friend)
            }
            if (uiState.groups.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = "No groups yet",
                        body = "Create a group for rent, travel, or home, or start with a one-to-one split.",
                    )
                }
            }
        }
    }
}

@Composable
fun ActivityScreen(
    uiState: SplitItUiState,
    viewModel: SplitItViewModel,
    onOpenGroup: (String) -> Unit,
) {
    var expenseToDelete by remember { mutableStateOf<ActivityItem?>(null) }

    ScreenBackdrop {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 32.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                AppHeader(
                    title = "Activity",
                    subtitle = "Live updates from your shared finances",
                )
            }
            items(uiState.activity, key = { it.id }) { item ->
                ActivityRow(
                    item = item, 
                    onClick = { item.groupId?.let(onOpenGroup) },
                    onLongClick = {
                        if (item.type == com.mouli.splitit.core.ActivityType.EXPENSE_ADDED) {
                            expenseToDelete = item
                        }
                    }
                )
            }
            if (uiState.activity.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = "No activity yet",
                        body = "Once you create groups, add expenses, or settle balances, the live feed will appear here.",
                    )
                }
            }
        }
    }

    if (expenseToDelete != null) {
        AlertDialog(
            onDismissRequest = { expenseToDelete = null },
            title = { Text("Delete Expense?") },
            text = { Text("This will permanently remove '${expenseToDelete?.title?.replace("You added ", "")}' and update balances for everyone.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        expenseToDelete?.referenceId?.let { id ->
                            viewModel.deleteExpense(id)
                        }
                        expenseToDelete = null
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = SplitItColors.Negative)
                ) {
                    Text("Delete", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { expenseToDelete = null }) {
                    Text("Cancel")
                }
            },
            containerColor = SplitItColors.Card,
            titleContentColor = Color.White,
            textContentColor = SplitItColors.TextMuted,
        )
    }
}

@Composable
fun InsightsScreen(uiState: SplitItUiState) {
    val insights = uiState.insights
    ScreenBackdrop {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp.scaled(), end = 20.dp.scaled(), top = 32.dp.scaled(), bottom = 120.dp.scaled()),
            verticalArrangement = Arrangement.spacedBy(20.dp.scaled()),
        ) {
            item {
                AppHeader(
                    title = "Insights",
                    subtitle = "Spending for ${insights.month.month.name.lowercase().replaceFirstChar(Char::uppercase)}",
                )
            }
            item {
                MetricCard(
                    title = "Spent this month",
                    value = insights.totalSpentThisMonth.asInr(),
                    positive = true,
                    modifier = Modifier.fillMaxWidth(),
                    icon = Icons.Outlined.Bolt,
                )
            }
            item {
                ObsidianCard {
                    SectionHeader(title = "Spending Trends")
                    Spacer(modifier = Modifier.height(20.dp))
                    TrendChart(insights = insights)
                }
            }
            item {
                ObsidianCard {
                    SectionHeader(title = "Categories")
                    Spacer(modifier = Modifier.height(20.dp))
                    PieChart(insights = insights)
                }
            }
            item {
                ObsidianCard {
                    SectionHeader(title = "Top Groups")
                    Spacer(modifier = Modifier.height(16.dp))
                    insights.groupBreakdown.take(5).forEach { breakdown ->
                        LedgerRow(
                            title = breakdown.group.name,
                            subtitle = "${breakdown.group.members.size} members",
                            amount = breakdown.amount.asInr(),
                            accent = SplitItColors.Primary,
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                    if (insights.groupBreakdown.isEmpty()) {
                        Text("No breakdown yet.", color = SplitItColors.TextMuted)
                    }
                }
            }
        }
    }
}

@Composable
fun AccountScreen(
    uiState: SplitItUiState,
    viewModel: SplitItViewModel,
    themeMode: ThemeMode,
    onSelectTheme: (ThemeMode) -> Unit,
    onSignOut: () -> Unit,
) {
    val profile = uiState.profile
    ScreenBackdrop {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp.scaled(), end = 20.dp.scaled(), top = 32.dp.scaled(), bottom = 120.dp.scaled()),
            verticalArrangement = Arrangement.spacedBy(20.dp.scaled()),
        ) {
            item {
                AppHeader(title = "Account", subtitle = "Profile and preferences")
            }
            item {
                ObsidianCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Avatar(profile = profile, size = 72.dp)
                        Spacer(modifier = Modifier.width(20.dp))
                        Column {
                            Text(profile?.name ?: "Unknown user", style = MaterialTheme.typography.titleLarge)
                            Text(profile?.email ?: "", color = SplitItColors.TextMuted)
                            if (profile?.phoneNumber?.isNotBlank() == true) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(profile.phoneNumber, color = SplitItColors.TextMuted)
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            AppBadge(icon = Icons.Outlined.Verified, label = "Premium-ready")
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    MetricCard(
                        title = "Total balance",
                        value = (profile?.totalBalance ?: 0.0).asInr(),
                        positive = (profile?.totalBalance ?: 0.0) >= 0.0,
                        icon = Icons.Outlined.AccountBalanceWallet,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
            item {
                ObsidianCard {
                    SectionHeader(title = "UI Scaling")
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("-", style = MaterialTheme.typography.headlineSmall, color = SplitItColors.TextMuted)
                        androidx.compose.material3.Slider(
                            value = uiState.uiScale,
                            onValueChange = { viewModel.setUiScale(it) },
                            valueRange = 0.7f..1.3f,
                            modifier = Modifier.weight(1f),
                            colors = androidx.compose.material3.SliderDefaults.colors(
                                thumbColor = SplitItColors.Primary,
                                activeTrackColor = SplitItColors.Primary,
                                inactiveTrackColor = SplitItColors.Border
                            )
                        )
                        Text("+", style = MaterialTheme.typography.headlineSmall, color = SplitItColors.Primary)
                    }
                    Text(
                        "Adjust spacing and padding for your comfort.",
                        style = MaterialTheme.typography.bodySmall,
                        color = SplitItColors.TextMuted
                    )
                }
            }
            item {
                ObsidianCard {
                    SettingsRow(icon = Icons.Outlined.CameraAlt, title = "Receipt OCR", subtitle = "On-device ML Kit recognition")
                    SettingsRow(icon = Icons.Outlined.Group, title = "Default currency", subtitle = "Hardcoded to INR")
                    SettingsRow(icon = Icons.Outlined.Settings, title = "Appearance", subtitle = "Choose your look")
                    Spacer(modifier = Modifier.height(12.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        ThemeMode.entries.forEach { mode ->
                            SelectablePill(
                                label = mode.name.lowercase().replaceFirstChar(Char::uppercase),
                                selected = themeMode == mode,
                                onClick = { onSelectTheme(mode) },
                            )
                        }
                    }
                }
            }
            item {
                Button(
                    onClick = onSignOut,
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SplitItColors.Negative.copy(alpha = 0.1f), contentColor = SplitItColors.Negative),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                ) {
                    Icon(Icons.Outlined.Logout, contentDescription = null)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Sign out", style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}

@Composable
fun FriendsScreen(
    uiState: SplitItUiState,
    onBack: () -> Unit,
) {
    ScreenBackdrop {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 32.dp, bottom = 48.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                AppHeader(
                    title = "Friends",
                    subtitle = "Balances across direct connections",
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
            items(uiState.friends, key = { it.friend.uid }) { friend ->
                FriendRow(friend = friend)
            }
            if (uiState.friends.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = "No friend balances yet",
                        body = "Friend balances will appear once you split expenses with specific people.",
                    )
                }
            }
        }
    }
}

@Composable
fun AppHeader(
    title: String,
    subtitle: String,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        leading?.invoke()
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Black)
            Spacer(modifier = Modifier.height(4.dp))
            Text(subtitle, color = SplitItColors.TextMuted, style = MaterialTheme.typography.bodyLarge)
        }
        trailing?.invoke()
    }
}

@Composable
private fun SelectablePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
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
private fun MetricCard(
    title: String,
    value: String,
    positive: Boolean,
    modifier: Modifier = Modifier,
    icon: ImageVector,
) {
    ObsidianCard(modifier = modifier) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(
                    color = if (positive) SplitItColors.Positive.copy(alpha = 0.12f) else SplitItColors.Negative.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(16.dp),
                )
                .border(
                    width = 1.dp,
                    color = if (positive) SplitItColors.Positive.copy(alpha = 0.2f) else SplitItColors.Negative.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(16.dp),
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = if (positive) SplitItColors.Positive else SplitItColors.Negative, modifier = Modifier.size(24.dp))
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(title, color = SplitItColors.TextMuted, style = MaterialTheme.typography.labelLarge)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            value,
            style = MaterialTheme.typography.headlineMedium,
            color = if (positive) SplitItColors.Positive else SplitItColors.Negative,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun GroupCard(
    group: Group,
    title: String? = null,
    onClick: () -> Unit,
    onAddExpense: (() -> Unit)? = null,
) {
    ObsidianCard(modifier = Modifier.clickable(onClick = onClick)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(SplitItColors.CardMuted, RoundedCornerShape(18.dp))
                    .border(1.dp, SplitItColors.Border, RoundedCornerShape(18.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Outlined.Groups, contentDescription = null, tint = SplitItColors.Primary, modifier = Modifier.size(28.dp))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        title ?: if (group.isDirect) "Direct split" else group.name,
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (group.isDirect) {
                        Spacer(modifier = Modifier.width(8.dp))
                        AppBadge(icon = Icons.Outlined.PersonAdd, label = "1:1")
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    if (group.isDirect) "Split with one person" else "${group.members.size} members",
                    color = SplitItColors.TextMuted,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            onAddExpense?.let {
                Spacer(modifier = Modifier.width(12.dp))
                IconButton(
                    onClick = it,
                    modifier = Modifier.size(40.dp).background(SplitItColors.Primary.copy(alpha = 0.1f), CircleShape)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Add", tint = SplitItColors.Primary, modifier = Modifier.size(24.dp))
                }
            }
        }
    }
}

@Composable
private fun FriendRow(friend: FriendBalance) {
    LedgerRow(
        title = friend.friend.name,
        subtitle = friend.lastExpenseTitle ?: friend.friend.email,
        amount = friend.amount.asInr(),
        accent = if (friend.amount >= 0) SplitItColors.Positive else SplitItColors.Negative,
        avatarProfile = friend.friend,
    )
}

@Composable
private fun ActivityRow(item: ActivityItem, onClick: () -> Unit, onLongClick: () -> Unit = {}) {
    LedgerRow(
        title = item.title,
        subtitle = item.subtitle,
        amount = item.amount?.asInr(),
        accent = if (item.accentPositive) SplitItColors.Positive else SplitItColors.Negative,
        onClick = onClick,
        onLongClick = onLongClick,
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LedgerRow(
    title: String,
    subtitle: String,
    amount: String? = null,
    accent: Color = MaterialTheme.colorScheme.onSurface,
    avatarProfile: UserProfile? = null,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
) {
    ObsidianCard(
        modifier = if (onClick != null || onLongClick != null) {
            Modifier.combinedClickable(
                onClick = { onClick?.invoke() },
                onLongClick = { onLongClick?.invoke() }
            )
        } else Modifier,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Avatar(profile = avatarProfile, size = 52.dp)
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleLarge)
                Text(subtitle, color = SplitItColors.TextMuted, style = MaterialTheme.typography.bodyMedium)
            }
            amount?.let {
                Text(
                    text = amount,
                    color = accent,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Black,
                )
            }
        }
    }
}

@Composable
private fun SettingsRow(icon: ImageVector, title: String, subtitle: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier.size(40.dp).background(SplitItColors.CardMuted, CircleShape).border(1.dp, SplitItColors.Border, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = SplitItColors.Primary, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(title, style = MaterialTheme.typography.titleLarge)
            Text(subtitle, color = SplitItColors.TextMuted, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun TrendChart(insights: InsightsSnapshot) {
    val values = insights.monthlyTrend.map { it.amount }
    if (values.isEmpty()) {
        Text("No trend data yet.", color = SplitItColors.TextMuted)
        return
    }

    Column {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp),
        ) {
            val maxValue = values.maxOrNull()?.takeIf { it > 0 } ?: 1.0
            val stepX = size.width / (values.size - 1).coerceAtLeast(1)
            val path = Path()
            values.forEachIndexed { index, amount ->
                val x = stepX * index
                val y = size.height - (amount / maxValue).toFloat() * (size.height - 20.dp.toPx()) - 10.dp.toPx()
                if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            drawPath(path = path, color = SplitItColors.Primary, style = Stroke(width = 8f, cap = StrokeCap.Round))
            
            // Draw points
            values.forEachIndexed { index, amount ->
                val x = stepX * index
                val y = size.height - (amount / maxValue).toFloat() * (size.height - 20.dp.toPx()) - 10.dp.toPx()
                drawCircle(color = SplitItColors.Primary, radius = 6f, center = Offset(x, y))
                drawCircle(color = Color.White, radius = 3f, center = Offset(x, y))
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            insights.monthlyTrend.forEach { point ->
                Text(point.label, color = SplitItColors.TextMuted, style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
private fun PieChart(insights: InsightsSnapshot) {
    val categories = insights.categoryBreakdown.filter { it.amount > 0.0 }
    if (categories.isEmpty()) {
        Text("No category data yet.", color = SplitItColors.TextMuted)
        return
    }

    val colors = listOf(
        SplitItColors.Primary,
        SplitItColors.Secondary,
        SplitItColors.Accent,
        Color(0xFF38BDF8),
        Color(0xFFF87171),
        Color(0xFF10B981),
    )
    val total = categories.sumOf { it.amount }

    Row(horizontalArrangement = Arrangement.spacedBy(24.dp), verticalAlignment = Alignment.CenterVertically) {
        Canvas(
            modifier = Modifier
                .weight(1.2f)
                .aspectRatio(1f),
        ) {
            var startAngle = -90f
            categories.forEachIndexed { index, category ->
                val sweep = ((category.amount / total) * 360f).toFloat()
                drawArc(
                    color = colors[index % colors.size],
                    startAngle = startAngle,
                    sweepAngle = sweep,
                    useCenter = false,
                    size = Size(size.width, size.height),
                    style = Stroke(width = 32f, cap = StrokeCap.Round)
                )
                startAngle += sweep
            }
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            categories.forEachIndexed { index, category ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .background(colors[index % colors.size], CircleShape),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(category.category.label, style = MaterialTheme.typography.labelLarge)
                        Text(category.amount.asInr(), color = SplitItColors.TextMuted, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@Composable
fun ScreenBackdrop(content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    listOf(
                        SplitItColors.BackdropTop,
                        SplitItColors.BackdropBottom,
                    ),
                ),
            ),
    ) {
        Box(
            modifier = Modifier
                .size(320.dp)
                .offset(x = 160.dp, y = (-80).dp)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            SplitItColors.Primary.copy(alpha = 0.15f),
                            Color.Transparent,
                        ),
                    ),
                    shape = CircleShape,
                ),
        )
        Box(
            modifier = Modifier
                .size(280.dp)
                .offset(x = (-100).dp, y = 400.dp)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            SplitItColors.Secondary.copy(alpha = 0.12f),
                            Color.Transparent,
                        ),
                    ),
                    shape = CircleShape,
                ),
        )
        content()
    }
}

@Composable
fun EmptyStateCard(title: String, body: String) {
    ObsidianCard {
        Box(
            modifier = Modifier.size(56.dp).background(SplitItColors.CardMuted, CircleShape).border(1.dp, SplitItColors.Border, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Outlined.Contacts, contentDescription = null, tint = SplitItColors.Primary, modifier = Modifier.size(28.dp))
        }
        Spacer(modifier = Modifier.height(20.dp))
        Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))
        Text(body, color = SplitItColors.TextMuted, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
fun SectionHeader(title: String, actionLabel: String? = null, onAction: (() -> Unit)? = null) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom,
    ) {
        Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
        if (actionLabel != null && onAction != null) {
            TextButton(onClick = onAction) { 
                Text(actionLabel, color = SplitItColors.Primary, fontWeight = FontWeight.Bold) 
            }
        }
    }
}

@Composable
fun Avatar(profile: UserProfile?, size: androidx.compose.ui.unit.Dp) {
    Box(
        modifier = Modifier
            .size(size)
            .background(
                brush = Brush.linearGradient(listOf(SplitItColors.CardMuted, SplitItColors.Card)),
                shape = CircleShape,
            )
            .border(2.dp, SplitItColors.Border, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = profile?.name?.initials() ?: "U",
            style = if (size < 50.dp) MaterialTheme.typography.titleMedium else MaterialTheme.typography.headlineSmall,
            color = SplitItColors.Primary,
            fontWeight = FontWeight.Black,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
fun AppBadge(icon: ImageVector, label: String) {
    Row(
        modifier = Modifier
            .background(
                color = SplitItColors.Primary.copy(alpha = 0.1f),
                shape = RoundedCornerShape(12.dp),
            )
            .border(1.dp, SplitItColors.Primary.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = SplitItColors.Primary, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(label, style = MaterialTheme.typography.labelLarge, color = SplitItColors.Primary, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun BorderedField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    isPassword: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Done,
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        label = { Text(label) },
        visualTransformation = if (isPassword) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
        shape = RoundedCornerShape(20.dp),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
        keyboardActions = KeyboardActions(onDone = {
            keyboardController?.hide()
            focusManager.clearFocus()
        }),
        colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
            unfocusedBorderColor = SplitItColors.Border,
            focusedBorderColor = SplitItColors.Primary,
            unfocusedContainerColor = SplitItColors.Card.copy(alpha = 0.3f),
            focusedContainerColor = SplitItColors.Card.copy(alpha = 0.5f)
        )
    )
}

@Composable
fun ObsidianCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 20.dp,
                shape = RoundedCornerShape(32.dp),
                ambientColor = Color.Black.copy(alpha = 0.4f),
                spotColor = SplitItColors.Primary.copy(alpha = 0.15f),
            ),
        colors = CardDefaults.cardColors(containerColor = SplitItColors.Card.copy(alpha = 0.95f)),
        shape = RoundedCornerShape(32.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, SplitItColors.Border.copy(alpha = 0.6f)),
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.verticalGradient(
                        listOf(
                            SplitItColors.Card.copy(alpha = 1f),
                            SplitItColors.CardMuted.copy(alpha = 0.98f),
                        ),
                    ),
                )
                .padding(24.dp.scaled()),
            content = content,
        )
    }
}
