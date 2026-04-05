package com.mouli.splitit.core

import java.time.Instant
import java.time.YearMonth

enum class GroupType {
    TRAVEL,
    HOME,
    COUPLE,
    OTHER,
}

enum class SplitMode {
    EQUAL,
    EXACT,
    PERCENTAGE,
    SHARES,
}

enum class ExpenseCategory(val label: String) {
    FOOD("Food"),
    TRAVEL("Travel"),
    RENT("Rent"),
    UTILITIES("Utilities"),
    ENTERTAINMENT("Entertainment"),
    SHOPPING("Shopping"),
    OTHER("Other"),
}

enum class SettlementMethod(val label: String) {
    UPI("UPI"),
    BANK_TRANSFER("Bank transfer"),
    CASH("Cash"),
    OTHER("Other"),
}

enum class ActivityType {
    EXPENSE_ADDED,
    GROUP_CREATED,
    MEMBER_ADDED,
    SETTLEMENT_COMPLETED,
}

data class AuthSession(
    val firebaseConfigured: Boolean,
    val userId: String? = null,
    val displayName: String? = null,
    val email: String? = null,
    val avatarUrl: String? = null,
)

data class UserProfile(
    val uid: String,
    val name: String,
    val email: String,
    val avatarUrl: String? = null,
    val totalBalance: Double = 0.0,
    val currency: String = "INR",
    val firstName: String = name.substringBefore(" ").ifBlank { name },
    val lastName: String = name.substringAfter(" ", "").trim(),
    val phoneNumber: String = "",
    val isProfileComplete: Boolean = false,
)

data class PreferredSplit(
    val friendUid: String,
    val mode: SplitMode,
    val values: Map<String, Double>,
    val updatedAt: Instant = Instant.now(),
)

data class Group(
    val id: String,
    val name: String,
    val members: List<String>,
    val createdAt: Instant = Instant.now(),
    val simplifyDebts: Boolean = true,
    val createdBy: String = "",
    val type: GroupType = GroupType.OTHER,
    val isDirect: Boolean = false,
)

data class Expense(
    val id: String,
    val groupId: String,
    val paidBy: String,
    val amount: Double,
    val splitMode: SplitMode,
    val splitAllocations: Map<String, Double>,
    val splitTemplate: Map<String, Double> = emptyMap(),
    val participants: List<String>,
    val description: String,
    val category: ExpenseCategory,
    val merchantName: String? = null,
    val timestamp: Instant = Instant.now(),
    val receiptUrl: String? = null,
)

data class Settlement(
    val id: String,
    val groupId: String,
    val payer: String,
    val payee: String,
    val amount: Double,
    val isSettled: Boolean,
    val settledAt: Instant? = null,
    val createdAt: Instant = Instant.now(),
    val receiptUrl: String? = null,
    val method: SettlementMethod = SettlementMethod.UPI,
)

data class GroupMember(
    val profile: UserProfile,
    val balance: Double = 0.0,
)

data class DebtTransfer(
    val payerId: String,
    val payeeId: String,
    val amount: Double,
)

data class ActivityItem(
    val id: String,
    val type: ActivityType,
    val title: String,
    val subtitle: String,
    val amount: Double? = null,
    val timestamp: Instant,
    val accentPositive: Boolean = true,
    val groupId: String? = null,
    val referenceId: String? = null,
)

data class FriendBalance(
    val friend: UserProfile,
    val amount: Double,
    val lastExpenseTitle: String? = null,
    val lastUpdated: Instant? = null,
)

data class CategoryBreakdown(
    val category: ExpenseCategory,
    val amount: Double,
)

data class TrendPoint(
    val label: String,
    val amount: Double,
)

data class GroupBreakdown(
    val group: Group,
    val amount: Double,
)

data class InsightsSnapshot(
    val totalSpentThisMonth: Double = 0.0,
    val month: YearMonth = YearMonth.now(),
    val categoryBreakdown: List<CategoryBreakdown> = emptyList(),
    val monthlyTrend: List<TrendPoint> = emptyList(),
    val groupBreakdown: List<GroupBreakdown> = emptyList(),
)

data class DashboardSnapshot(
    val totalOwedToYou: Double = 0.0,
    val totalYouOwe: Double = 0.0,
    val activeGroups: List<Group> = emptyList(),
    val recentExpenses: List<Expense> = emptyList(),
    val recentActivity: List<ActivityItem> = emptyList(),
)

data class ProfileSummary(
    val profile: UserProfile,
    val totalBalance: Double,
    val spentThisMonth: Double,
)

data class GroupDetailSnapshot(
    val group: Group,
    val members: List<GroupMember>,
    val expenses: List<Expense>,
    val settlements: List<Settlement>,
    val simplifiedDebts: List<DebtTransfer>,
    val totalSpent: Double,
)

data class DeviceContact(
    val id: String,
    val name: String,
    val email: String? = null,
    val phone: String? = null,
)

data class ReceiptDraft(
    val merchantName: String? = null,
    val amount: Double? = null,
    val items: List<String> = emptyList(),
)

data class SplitInput(
    val mode: SplitMode = SplitMode.EQUAL,
    val values: Map<String, Double> = emptyMap(),
)

data class CreateGroupRequest(
    val name: String,
    val type: GroupType,
    val members: List<String>,
    val simplifyDebts: Boolean = true,
    val createdBy: String,
)

data class ExpenseRequest(
    val groupId: String,
    val paidBy: String,
    val amount: Double,
    val splitInput: SplitInput,
    val participants: List<String>,
    val category: ExpenseCategory,
    val description: String,
    val merchantName: String? = null,
    val timestamp: Instant = Instant.now(),
    val receiptBytes: ByteArray? = null,
    val receiptContentType: String = "image/jpeg",
)

data class SettlementRequest(
    val groupId: String,
    val payer: String,
    val payee: String,
    val amount: Double,
    val method: SettlementMethod,
    val settledAt: Instant = Instant.now(),
)

fun Expense.shareForUser(userId: String): Double = splitAllocations[userId] ?: 0.0
