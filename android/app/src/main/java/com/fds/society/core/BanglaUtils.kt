package com.fds.society.core

import com.fds.society.data.FundAdjustmentDto
import com.fds.society.data.MemberDto
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs

object BanglaUtils {
    private val banglaDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')

    val dhakaTimeZone: TimeZone = TimeZone.getTimeZone("Asia/Dhaka")

    fun toBanglaNumber(input: Any): String {
        val raw = input.toString()
        val sb = StringBuilder(raw.length)
        for (ch in raw) {
            if (ch in '0'..'9') {
                sb.append(banglaDigits[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun formatTaka(amount: Double, showDecimals: Boolean = false): String {
        val hasFraction = abs(amount % 1.0) > 0.005
        val pattern = if (showDecimals || hasFraction) "#,##0.00" else "#,##0"
        val formatted = DecimalFormat(pattern).format(abs(amount))
        val sign = if (amount < -0.005) "-" else ""
        return "$sign৳ ${toBanglaNumber(formatted)}"
    }

    fun monthNameBn(month: String): String {
        return when (month.padStart(2, '0')) {
            "01" -> "জানুয়ারি"
            "02" -> "ফেব্রুয়ারি"
            "03" -> "মার্চ"
            "04" -> "এপ্রিল"
            "05" -> "মে"
            "06" -> "জুন"
            "07" -> "জুলাই"
            "08" -> "আগস্ট"
            "09" -> "সেপ্টেম্বর"
            "10" -> "অক্টোবর"
            "11" -> "নভেম্বর"
            "12" -> "ডিসেম্বর"
            else -> month
        }
    }

    fun monthShortBn(month: String): String {
        return when (month.padStart(2, '0')) {
            "01" -> "জানু"
            "02" -> "ফেব্রু"
            "03" -> "মার্চ"
            "04" -> "এপ্রি"
            "05" -> "মে"
            "06" -> "জুন"
            "07" -> "জুলা"
            "08" -> "আগস্ট"
            "09" -> "সেপ্টে"
            "10" -> "অক্টো"
            "11" -> "নভে"
            "12" -> "ডিসে"
            else -> month
        }
    }

    /**
     * Current month ("01".."12") and year in Asia/Dhaka timezone,
     * matching commit 4b5d5dc in src/app/admin/page.tsx.
     */
    fun currentMonthYearDhaka(): Pair<String, Int> {
        val cal = Calendar.getInstance(dhakaTimeZone)
        val month = (cal.get(Calendar.MONTH) + 1).toString().padStart(2, '0')
        val year = cal.get(Calendar.YEAR)
        return month to year
    }

    fun formatIsoDateBn(iso: String?): String {
        if (iso.isNullOrBlank()) return ""
        val patterns = listOf(
            "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
            "yyyy-MM-dd'T'HH:mm:ss'Z'",
            "yyyy-MM-dd"
        )
        for (p in patterns) {
            try {
                val parser = SimpleDateFormat(p, Locale.US).apply {
                    timeZone = TimeZone.getTimeZone("UTC")
                }
                val date = parser.parse(iso) ?: continue
                val cal = Calendar.getInstance(dhakaTimeZone).apply { time = date }
                val day = toBanglaNumber(cal.get(Calendar.DAY_OF_MONTH))
                val month = monthNameBn((cal.get(Calendar.MONTH) + 1).toString())
                val year = toBanglaNumber(cal.get(Calendar.YEAR))
                return "$day $month $year"
            } catch (_: Exception) {
            }
        }
        return iso.take(10)
    }

    /**
     * Matches getTotalBalance() in src/app/member/[accountNumber]/page.tsx
     */
    fun calculateMemberBalance(
        member: MemberDto,
        globalAdjustments: List<FundAdjustmentDto> = member.fundAdjustments ?: emptyList(),
        totalMemberCount: Int = (member.memberCount ?: 1).coerceAtLeast(1)
    ): BalanceBreakdown {
        val contributions = member.contributions.sumOf { it.amount }
        val personalInterest = member.adjustments
            .filter { it.type == "INTEREST" }
            .sumOf { it.amount }
        val personalCharge = member.adjustments
            .filter { it.type == "CHARGE" }
            .sumOf { it.amount }

        val count = totalMemberCount.coerceAtLeast(1)
        val globalInterest = globalAdjustments
            .filter { it.type == "INTEREST" }
            .sumOf { it.amount / count }
        val globalCharge = globalAdjustments
            .filter { it.type == "CHARGE" }
            .sumOf { it.amount / count }

        val total = contributions + personalInterest - personalCharge + globalInterest - globalCharge
        return BalanceBreakdown(
            contributions = contributions,
            personalInterest = personalInterest,
            personalCharge = personalCharge,
            globalInterestShare = globalInterest,
            globalChargeShare = globalCharge,
            total = total
        )
    }

    /**
     * Matches getDueDetails() in src/app/member/[accountNumber]/page.tsx:
     * Sep-Dec 2025 = ৳500/month, 2026+ = ৳1000/month.
     * Current month counts as due only on or after the 10th (Asia/Dhaka).
     */
    fun calculateDueDetails(member: MemberDto): DueDetails {
        val cal = Calendar.getInstance(dhakaTimeZone)
        val currentYear = cal.get(Calendar.YEAR)
        val currentMonth = cal.get(Calendar.MONTH) // 0-indexed
        val currentDay = cal.get(Calendar.DAY_OF_MONTH)

        var expectedAmount = 0.0
        var expectedMonths = 0

        for (y in 2025..currentYear) {
            val mStart = if (y == 2025) 8 else 0
            val mEnd = if (y == currentYear) {
                if (currentDay >= 10) currentMonth else currentMonth - 1
            } else {
                11
            }
            for (m in mStart..mEnd) {
                expectedMonths++
                expectedAmount += if (y == 2025) 500.0 else 1000.0
            }
        }

        val totalPaidAmount = member.contributions.sumOf { it.amount }
        val totalPaidMonths = member.contributions.size

        return DueDetails(
            dueMonths = (expectedMonths - totalPaidMonths).coerceAtLeast(0),
            dueAmount = (expectedAmount - totalPaidAmount).coerceAtLeast(0.0),
            expectedMonths = expectedMonths
        )
    }

    fun calculateCurrentYearTotal(member: MemberDto): Double {
        val (_, year) = currentMonthYearDhaka()
        return member.contributions
            .filter { it.year == year }
            .sumOf { it.amount }
    }
}

data class BalanceBreakdown(
    val contributions: Double,
    val personalInterest: Double,
    val personalCharge: Double,
    val globalInterestShare: Double,
    val globalChargeShare: Double,
    val total: Double
)

data class DueDetails(
    val dueMonths: Int,
    val dueAmount: Double,
    val expectedMonths: Int
)
