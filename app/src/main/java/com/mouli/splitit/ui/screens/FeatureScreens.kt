package com.mouli.splitit.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.TrendingDown
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.text.font.FontWeight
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
import com.mouli.splitit.ui.viewmodel.SplitItUiState

@Composable
fun SetupRequiredScreen() {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        ScreenBackdrop {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                AppBadge(icon = Icons.Outlined.Bolt, label = "Firebase Setup")
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Split-It needs a real Firebase project before Google sign-in and sync can run.",
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Add your downloaded google-services.json file at app/google-services.json, then sync and run again from Android Studio.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = SplitItColors.TextMuted,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(24.dp))
                ObsidianCard {
                    Text("1. Create a Firebase Android app")
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("2. Enable Google sign-in")
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("3. Add Firestore and Storage")
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("4. Place google-services.json in app/")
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
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 32.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(58.dp)
                                .background(
                                    brush = Brush.linearGradient(listOf(SplitItColors.CardMuted, SplitItColors.Card)),
                                    shape = RoundedCornerShape(20.dp),
                                )
                                .border(1.dp, SplitItColors.Border, RoundedCornerShape(20.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("\u20B9", color = SplitItColors.Primary, style = MaterialTheme.typography.headlineMedium)
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
                            Text("Split.it", style = MaterialTheme.typography.headlineMedium)
                            Text("Premium shared expenses, simplified", color = SplitItColors.TextMuted)
                        }
                    }
                }
                item {
                    ObsidianCard {
                        AppBadge(icon = Icons.Outlined.Verified, label = "Google-first sign in")
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Shared money, without the messy math.",
                            style = MaterialTheme.typography.displayMedium,
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Track groups, split one-to-one expenses, scan receipts, and keep everything synced with your real Firebase data.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = SplitItColors.TextMuted,
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Button(
                            onClick = onGoogleSignIn,
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.onSurface,
                                contentColor = MaterialTheme.colorScheme.background,
                            ),
                        ) {
                            Text("Continue with Google")
                        }
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        MetricCard(
                            title = "Receipt OCR",
                            value = "On-device",
                            positive = true,
                            modifier = Modifier.weight(1f),
                            icon = Icons.Outlined.CameraAlt,
                        )
                        MetricCard(
                            title = "Live sync",
                            value = "Firebase",
                            positive = true,
                            modifier = Modifier.weight(1f),
                            icon = Icons.Outlined.Bolt,
                        )
                    }
                }
                item {
                    ObsidianCard {
                        Text("What happens next", style = MaterialTheme.typography.titleLarge)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("1. Sign in with your Google account.")
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("2. Complete your profile once with your contact details.")
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("3. Start splitting with groups or individual people.")
                    }
                }
            }
        }
        return@Surface
        var mode = androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
        val isCreate = mode.value
        val name = androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf("") }
        val email = androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf("") }
        val password = androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf("") }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .background(SplitItColors.Card, RoundedCornerShape(16.dp))
                        .border(1.dp, SplitItColors.Border, RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("₹", color = SplitItColors.Primary, style = MaterialTheme.typography.headlineMedium)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text("Split-It", style = MaterialTheme.typography.headlineMedium)
                    Text("Precision in darkness", color = SplitItColors.TextMuted)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "Smarter expense management for friends, trips, rent, and everything shared.",
                style = MaterialTheme.typography.bodyLarge,
                color = SplitItColors.TextMuted,
            )

            Spacer(modifier = Modifier.height(24.dp))
            ObsidianCard {
                Text(if (isCreate) "Create account" else "Welcome back", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onGoogleSignIn,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.onSurface,
                        contentColor = MaterialTheme.colorScheme.background,
                    ),
                ) {
                    Text("Continue with Google")
                }
                Spacer(modifier = Modifier.height(16.dp))
                if (isCreate) {
                    BorderedField(value = name.value, onValueChange = { name.value = it }, label = "Name")
                    Spacer(modifier = Modifier.height(12.dp))
                }
                BorderedField(value = email.value, onValueChange = { email.value = it }, label = "Email")
                Spacer(modifier = Modifier.height(12.dp))
                BorderedField(
                    value = password.value,
                    onValueChange = { password.value = it },
                    label = "Password",
                    isPassword = true,
                )
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = {
                        if (isCreate) onSignUp(name.value, email.value, password.value)
                        else onSignIn(email.value, password.value)
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(if (isCreate) "Create account" else "Sign in")
                }
                TextButton(
                    onClick = { mode.value = !mode.value },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(if (isCreate) "Already have an account? Sign in" else "Need an account? Create one")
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
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 32.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                item {
                    AppHeader(
                        title = "Complete your profile",
                        subtitle = "Just once, then you are ready to split with real people.",
                    )
                }
                item {
                    ObsidianCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Avatar(profile = profile, size = 68.dp)
                            Spacer(modifier = Modifier.width(14.dp))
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
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            BorderedField(
                                value = firstName,
                                onValueChange = { firstName = it },
                                label = "First name",
                                modifier = Modifier.weight(1f),
                            )
                            BorderedField(
                                value = lastName,
                                onValueChange = { lastName = it },
                                label = "Last name (optional)",
                                modifier = Modifier.weight(1f),
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        BorderedField(
                            value = phoneNumber,
                            onValueChange = { phoneNumber = it },
                            label = "Phone number",
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        BorderedField(
                            value = email,
                            onValueChange = { email = it },
                            label = "Email address",
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Button(
                            onClick = { onSave(firstName, lastName, phoneNumber, email) },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = isValid,
                        ) {
                            Text("Continue to Split.it")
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
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                AppBadge(icon = Icons.Outlined.Bolt, label = "Syncing")
                Spacer(modifier = Modifier.height(16.dp))
                Text(title, style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
                Spacer(modifier = Modifier.height(10.dp))
                Text(subtitle, color = SplitItColors.TextMuted, textAlign = TextAlign.Center)
            }
        }
    }
}

@Composable
fun HomeScreen(
    uiState: SplitItUiState,
    onOpenGroup: (String) -> Unit,
    onAddExpense: (String) -> Unit,
) {
    val profile = uiState.profile
    ScreenBackdrop {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
            AppHeader(
                title = "Split.it",
                subtitle = profile?.name ?: "Dashboard",
                trailing = {
                    IconButton(onClick = {}) {
                        Icon(Icons.Outlined.Notifications, contentDescription = null, tint = SplitItColors.TextMuted)
                        }
                    },
                )
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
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
                SectionHeader(title = "Active Groups", actionLabel = if (uiState.groups.isNotEmpty()) "View all" else null)
            }
            items(uiState.groups.take(4), key = { it.id }) { group ->
                GroupCard(
                    group = group,
                    onClick = { onOpenGroup(group.id) },
                    onAddExpense = { onAddExpense(group.id) },
                )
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
            if (uiState.dashboard.recentExpenses.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = "No expenses yet",
                        body = "Create your first group and start recording real shared expenses. Nothing here is seeded.",
                    )
                }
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
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                AppHeader(
                    title = "Groups",
                    subtitle = "${uiState.groups.size} active circles",
                    trailing = {
                        Row {
                            TextButton(onClick = onCreateGroup) {
                                Text("New group")
                            }
                            TextButton(onClick = onManageFriends) {
                                Text("Friends")
                            }
                        }
                    },
                )
            }
            items(uiState.groups, key = { it.id }) { group ->
                GroupCard(group = group, onClick = { onOpenGroup(group.id) })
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
                        body = "Create a group for rent, travel, or home, or start with a one-to-one split from the add flow.",
                    )
                }
            }
        }
    }
}

@Composable
fun ActivityScreen(
    uiState: SplitItUiState,
    onOpenGroup: (String) -> Unit,
) {
    ScreenBackdrop {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                AppHeader(
                    title = "Activity",
                    subtitle = "Live updates from your shared finances",
                )
            }
            items(uiState.activity, key = { it.id }) { item ->
                ActivityRow(item = item, onClick = { item.groupId?.let(onOpenGroup) })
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
}

@Composable
fun InsightsScreen(uiState: SplitItUiState) {
    val insights = uiState.insights
    ScreenBackdrop {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                AppHeader(
                    title = "Insights",
                    subtitle = "Personal spending for ${insights.month.month.name.lowercase().replaceFirstChar(Char::uppercase)}",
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
                    Spacer(modifier = Modifier.height(16.dp))
                    TrendChart(insights = insights)
                }
            }
            item {
                ObsidianCard {
                    SectionHeader(title = "Categories")
                    Spacer(modifier = Modifier.height(16.dp))
                    PieChart(insights = insights)
                }
            }
            item {
                ObsidianCard {
                    SectionHeader(title = "Top Groups")
                    Spacer(modifier = Modifier.height(12.dp))
                    insights.groupBreakdown.take(5).forEach { breakdown ->
                        LedgerRow(
                            title = breakdown.group.name,
                            subtitle = "${breakdown.group.members.size} members",
                            amount = breakdown.amount.asInr(),
                            accent = SplitItColors.Primary,
                        )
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
    themeMode: ThemeMode,
    onSelectTheme: (ThemeMode) -> Unit,
    onSignOut: () -> Unit,
) {
    val profile = uiState.profile
    ScreenBackdrop {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                AppHeader(title = "Account", subtitle = "Profile and personal spending")
            }
            item {
                ObsidianCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Avatar(profile = profile, size = 68.dp)
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(profile?.name ?: "Unknown user", style = MaterialTheme.typography.titleLarge)
                            Text(profile?.email ?: "", color = SplitItColors.TextMuted)
                            if (profile?.phoneNumber?.isNotBlank() == true) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(profile.phoneNumber, color = SplitItColors.TextMuted)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            AppBadge(icon = Icons.Outlined.Verified, label = "Premium-ready")
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    MetricCard(
                        title = "Total balance",
                        value = (profile?.totalBalance ?: 0.0).asInr(),
                        positive = (profile?.totalBalance ?: 0.0) >= 0.0,
                        icon = Icons.Outlined.AccountBalanceWallet,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    MetricCard(
                        title = "Personal spending this month",
                        value = uiState.insights.totalSpentThisMonth.asInr(),
                        positive = true,
                        icon = Icons.Outlined.ReceiptLong,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
            item {
                ObsidianCard {
                    SettingsRow(icon = Icons.Outlined.CameraAlt, title = "Receipt OCR", subtitle = "On-device ML Kit recognition")
                    SettingsRow(icon = Icons.Outlined.Group, title = "Default currency", subtitle = "Hardcoded to INR per requirements")
                    SettingsRow(icon = Icons.Outlined.Settings, title = "Theme", subtitle = "Choose your look")
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ThemeMode.entries.forEach { mode ->
                            SelectablePill(
                                label = mode.name.lowercase().replaceFirstChar(Char::uppercase),
                                selected = themeMode == mode,
                                onClick = { onSelectTheme(mode) },
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    SettingsRow(icon = Icons.Outlined.Notifications, title = "Activity notifications", subtitle = "Local alerts for new expenses, settlements, and group changes")
                }
            }
            item {
                Button(
                    onClick = onSignOut,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = SplitItColors.Negative, contentColor = MaterialTheme.colorScheme.onError),
                ) {
                    Icon(Icons.Outlined.Logout, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Sign out")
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
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 48.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                AppHeader(
                    title = "Friends",
                    subtitle = "Balances across direct connections",
                    leading = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Outlined.ArrowBack, contentDescription = "Back")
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
                        body = "Friend balances will appear once you split expenses with specific people or smaller groups.",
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
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        leading?.invoke()
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(2.dp))
            Text(subtitle, color = SplitItColors.TextMuted)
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
        label = { Text(label) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = SplitItColors.Primary,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
        ),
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
                .size(42.dp)
                .background(
                    color = if (positive) SplitItColors.Positive.copy(alpha = 0.12f) else SplitItColors.Negative.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(14.dp),
                )
                .border(
                    width = 1.dp,
                    color = if (positive) SplitItColors.Positive.copy(alpha = 0.18f) else SplitItColors.Negative.copy(alpha = 0.18f),
                    shape = RoundedCornerShape(14.dp),
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = if (positive) SplitItColors.Positive else SplitItColors.Negative)
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(title, color = SplitItColors.TextMuted, style = MaterialTheme.typography.labelMedium)
        Text(
            value,
            style = MaterialTheme.typography.headlineMedium,
            color = if (positive) SplitItColors.Positive else SplitItColors.Negative,
        )
    }
}

@Composable
private fun GroupCard(
    group: Group,
    onClick: () -> Unit,
    onAddExpense: (() -> Unit)? = null,
) {
    ObsidianCard(modifier = Modifier.clickable(onClick = onClick)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(SplitItColors.CardMuted, RoundedCornerShape(14.dp))
                    .border(1.dp, SplitItColors.Border, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Outlined.Groups, contentDescription = null, tint = SplitItColors.Primary)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        if (group.isDirect) "Direct split" else group.name,
                        style = MaterialTheme.typography.titleMedium,
                    )
                    if (group.isDirect) {
                        Spacer(modifier = Modifier.width(8.dp))
                        AppBadge(icon = Icons.Outlined.PersonAdd, label = "1:1")
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    if (group.isDirect) "Split with one person" else "${group.members.size} members",
                    color = SplitItColors.TextMuted,
                )
            }
            onAddExpense?.let {
                TextButton(onClick = it) { Text("Add expense") }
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
private fun ActivityRow(item: ActivityItem, onClick: () -> Unit) {
    LedgerRow(
        title = item.title,
        subtitle = item.subtitle,
        amount = item.amount?.asInr(),
        accent = if (item.accentPositive) SplitItColors.Positive else SplitItColors.Negative,
        onClick = onClick,
    )
}

@Composable
fun LedgerRow(
    title: String,
    subtitle: String,
    amount: String? = null,
    accent: Color = MaterialTheme.colorScheme.onSurface,
    avatarProfile: UserProfile? = null,
    onClick: (() -> Unit)? = null,
) {
    ObsidianCard(
        modifier = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Avatar(profile = avatarProfile, size = 42.dp)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(subtitle, color = SplitItColors.TextMuted, style = MaterialTheme.typography.bodyMedium)
            }
            amount?.let {
                Text(
                    text = amount,
                    color = accent,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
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
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = SplitItColors.TextMuted)
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(title, style = MaterialTheme.typography.titleMedium)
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
                .height(180.dp),
        ) {
            val maxValue = values.maxOrNull()?.takeIf { it > 0 } ?: 1.0
            val stepX = size.width / (values.size - 1).coerceAtLeast(1)
            val path = Path()
            values.forEachIndexed { index, amount ->
                val x = stepX * index
                val y = size.height - (amount / maxValue).toFloat() * (size.height - 12.dp.toPx()) - 6.dp.toPx()
                if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            drawPath(path = path, color = SplitItColors.Primary, style = Stroke(width = 6f, cap = StrokeCap.Round))
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            insights.monthlyTrend.forEach { point ->
                Text(point.label, color = SplitItColors.TextMuted, style = MaterialTheme.typography.labelSmall)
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
        SplitItColors.Positive,
        Color(0xFFF59E0B),
        Color(0xFF38BDF8),
        Color(0xFFF87171),
        Color(0xFF94A3B8),
    )
    val total = categories.sumOf { it.amount }

    Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
        Canvas(
            modifier = Modifier
                .weight(1f)
                .aspectRatio(1f),
        ) {
            var startAngle = -90f
            categories.forEachIndexed { index, category ->
                val sweep = ((category.amount / total) * 360f).toFloat()
                drawArc(
                    color = colors[index % colors.size],
                    startAngle = startAngle,
                    sweepAngle = sweep,
                    useCenter = true,
                    size = Size(size.width, size.height),
                )
                startAngle += sweep
            }
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            categories.forEachIndexed { index, category ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(colors[index % colors.size], CircleShape),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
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
                .size(280.dp)
                .offset(x = 140.dp, y = (-72).dp)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            SplitItColors.Primary.copy(alpha = 0.17f),
                            Color.Transparent,
                        ),
                    ),
                    shape = CircleShape,
                ),
        )
        Box(
            modifier = Modifier
                .size(240.dp)
                .offset(x = (-84).dp, y = 320.dp)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            SplitItColors.Accent.copy(alpha = 0.10f),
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
        Icon(Icons.Outlined.Contacts, contentDescription = null, tint = SplitItColors.TextMuted)
        Spacer(modifier = Modifier.height(12.dp))
        Text(title, style = MaterialTheme.typography.titleLarge)
        Text(body, color = SplitItColors.TextMuted)
    }
}

@Composable
fun SectionHeader(title: String, actionLabel: String? = null, onAction: (() -> Unit)? = null) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, style = MaterialTheme.typography.titleLarge)
        if (actionLabel != null && onAction != null) {
            TextButton(onClick = onAction) { Text(actionLabel) }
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
            .border(1.dp, SplitItColors.Border, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = profile?.name?.initials() ?: "U",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
fun AppBadge(icon: ImageVector, label: String) {
    Row(
        modifier = Modifier
            .background(
                Brush.horizontalGradient(
                    listOf(
                        SplitItColors.CardMuted,
                        SplitItColors.Card,
                    ),
                ),
                RoundedCornerShape(999.dp),
            )
            .border(1.dp, SplitItColors.Border, RoundedCornerShape(999.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = SplitItColors.Primary, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(label, style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
fun BorderedField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    isPassword: Boolean = false,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        label = { Text(label) },
        visualTransformation = if (isPassword) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
        shape = RoundedCornerShape(16.dp),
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
                elevation = 18.dp,
                shape = RoundedCornerShape(28.dp),
                ambientColor = Color.Black.copy(alpha = 0.42f),
                spotColor = SplitItColors.Primary.copy(alpha = 0.10f),
            ),
        colors = CardDefaults.cardColors(containerColor = SplitItColors.Card.copy(alpha = 0.92f)),
        shape = RoundedCornerShape(28.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, SplitItColors.Border),
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.verticalGradient(
                        listOf(
                            SplitItColors.Card.copy(alpha = 0.98f),
                            SplitItColors.CardMuted.copy(alpha = 0.92f),
                        ),
                    ),
                )
                .padding(18.dp),
            content = content,
        )
    }
}
