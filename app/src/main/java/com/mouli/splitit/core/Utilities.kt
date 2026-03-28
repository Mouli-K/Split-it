package com.mouli.splitit.core

import java.text.NumberFormat
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Currency
import java.util.Locale
import kotlin.math.abs
import kotlin.math.round

private val inrFormatter = NumberFormat.getCurrencyInstance(Locale("en", "IN")).apply {
    currency = Currency.getInstance("INR")
    maximumFractionDigits = 2
    minimumFractionDigits = 2
}

private val shortDateFormatter = DateTimeFormatter.ofPattern("dd MMM", Locale("en", "IN"))
private val monthFormatter = DateTimeFormatter.ofPattern("MMM", Locale("en", "IN"))

fun Double.asInr(): String = inrFormatter.format(this)

fun Double.roundCurrency(): Double = round(this * 100.0) / 100.0

fun String.initials(): String = split(" ", "-", "_")
    .filter { it.isNotBlank() }
    .take(2)
    .joinToString("") { it.take(1).uppercase(Locale.getDefault()) }
    .ifBlank { "?" }

fun Instant.asShortDate(zoneId: ZoneId = ZoneId.systemDefault()): String =
    shortDateFormatter.format(atZone(zoneId))

fun Instant.asMonthLabel(zoneId: ZoneId = ZoneId.systemDefault()): String =
    monthFormatter.format(atZone(zoneId))

fun calculateSplitAllocations(
    amount: Double,
    participants: List<String>,
    input: SplitInput,
): Map<String, Double> {
    if (participants.isEmpty()) return emptyMap()

    val sanitizedAmount = amount.roundCurrency()
    return when (input.mode) {
        SplitMode.EQUAL -> {
            val share = (sanitizedAmount / participants.size).roundCurrency()
            participants.associateWith { share }
                .rebalanceToTotal(sanitizedAmount)
        }

        SplitMode.EXACT -> {
            val exact = participants.associateWith { participant ->
                (input.values[participant] ?: 0.0).roundCurrency()
            }
            exact.rebalanceToTotal(sanitizedAmount)
        }

        SplitMode.PERCENTAGE -> {
            val totalPercentage = participants.sumOf { input.values[it] ?: 0.0 }.takeIf { it > 0.0 } ?: 100.0
            participants.associateWith { participant ->
                ((input.values[participant] ?: 0.0) / totalPercentage * sanitizedAmount).roundCurrency()
            }.rebalanceToTotal(sanitizedAmount)
        }

        SplitMode.SHARES -> {
            val totalShares = participants.sumOf { input.values[it] ?: 0.0 }.takeIf { it > 0.0 } ?: participants.size.toDouble()
            participants.associateWith { participant ->
                ((input.values[participant] ?: 1.0) / totalShares * sanitizedAmount).roundCurrency()
            }.rebalanceToTotal(sanitizedAmount)
        }
    }
}

fun simplifyDebts(balanceByUser: Map<String, Double>): List<DebtTransfer> {
    val creditors = balanceByUser
        .filterValues { it > 0.01 }
        .map { it.key to it.value.roundCurrency() }
        .sortedByDescending { it.second }
        .toMutableList()

    val debtors = balanceByUser
        .filterValues { it < -0.01 }
        .map { it.key to abs(it.value).roundCurrency() }
        .sortedByDescending { it.second }
        .toMutableList()

    val transfers = mutableListOf<DebtTransfer>()
    var debtorIndex = 0
    var creditorIndex = 0

    while (debtorIndex < debtors.size && creditorIndex < creditors.size) {
        val (debtorId, debtAmount) = debtors[debtorIndex]
        val (creditorId, creditAmount) = creditors[creditorIndex]
        val settledAmount = minOf(debtAmount, creditAmount).roundCurrency()

        if (settledAmount > 0.0) {
            transfers += DebtTransfer(
                payerId = debtorId,
                payeeId = creditorId,
                amount = settledAmount,
            )
        }

        val newDebt = (debtAmount - settledAmount).roundCurrency()
        val newCredit = (creditAmount - settledAmount).roundCurrency()

        debtors[debtorIndex] = debtorId to newDebt
        creditors[creditorIndex] = creditorId to newCredit

        if (newDebt <= 0.01) debtorIndex++
        if (newCredit <= 0.01) creditorIndex++
    }

    return transfers
}

private fun Map<String, Double>.rebalanceToTotal(total: Double): Map<String, Double> {
    if (isEmpty()) return this
    val values = toMutableMap()
    val delta = (total - values.values.sum()).roundCurrency()
    if (abs(delta) <= 0.009) return values.mapValues { it.value.roundCurrency() }
    val firstKey = values.keys.first()
    values[firstKey] = (values.getValue(firstKey) + delta).roundCurrency()
    return values.mapValues { it.value.roundCurrency() }
}

