package io.github.izzanaved.forme.ui

import io.github.izzanaved.forme.domain.Amount
import io.github.izzanaved.forme.domain.Planned
import io.github.izzanaved.forme.domain.Programme
import io.github.izzanaved.forme.domain.ProgrammeState
import io.github.izzanaved.forme.domain.positionOn
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

// The app is in English, so dates are too, whatever the phone's language.
private val long = DateTimeFormatter.ofPattern("EEEE d MMMM", Locale.ENGLISH)
private val short = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH)

fun longDate(date: LocalDate): String = long.format(date)
private val day = DateTimeFormatter.ofPattern("d MMMM", Locale.ENGLISH)

fun dayAndMonth(date: LocalDate): String = day.format(date)
fun shortDate(date: LocalDate): String = short.format(date)

val ProgrammeState.title: String
    get() = when (this) {
        ProgrammeState.NotStarted -> "Not started"
        ProgrammeState.Foundation -> "Foundation"
        ProgrammeState.Paused -> "Pause"
        ProgrammeState.StrengthBuilding -> "Strength building"
        ProgrammeState.ProgressiveOverload -> "Progressive overload"
        ProgrammeState.Finished -> "Finished"
    }

fun phaseLine(date: LocalDate, programmes: List<Programme>): String {
    val position = positionOn(date, programmes)
    val week = when (position.state) {
        ProgrammeState.NotStarted ->
            return programmes.minOfOrNull { it.start }?.let { "Programme starts ${longDate(it)}" } ?: "No start date yet"
        ProgrammeState.Paused -> return "Programme paused"
        ProgrammeState.Finished -> "Programme finished"
        ProgrammeState.Foundation -> "Foundation, week ${position.week}"
        else -> "${position.state.title}, week ${position.week} of 4"
    }
    return if (position.lighter) "$week, lighter return" else week
}

private val Planned.range: String?
    get() = when {
        min == null -> null
        max == null || max == min -> "$min"
        else -> "$min–$max"
    }

/** For lists: "3 sets of 10–12". */
fun detail(planned: Planned): String {
    val amount = planned.range ?: return "A few minutes"
    return when (planned.unit) {
        Amount.Minutes -> "$amount min"
        Amount.Seconds -> "${planned.sets} sets of $amount sec"
        Amount.RepsPerSide -> "${planned.sets} sets of $amount per side"
        Amount.Reps -> "${planned.sets} sets of $amount"
    }
}

/** For guided mode: "3 × 10–12" and what the numbers mean. */
fun headline(planned: Planned): Pair<String, String> {
    val amount = planned.range ?: return "A few" to "minutes"
    return when (planned.unit) {
        Amount.Minutes -> amount to "minutes"
        Amount.Seconds -> "${planned.sets} × $amount" to "sets × seconds"
        Amount.RepsPerSide -> "${planned.sets} × $amount" to "sets × reps per side"
        Amount.Reps -> "${planned.sets} × $amount" to "sets × reps"
    }
}

fun weightText(weight: Double): String = weight.toBigDecimal().stripTrailingZeros().toPlainString()

fun kg(weight: Double): String = "${weightText(weight)} kg"

private val weightPattern = Regex("""\d{1,4}([.,]\d{0,2})?""")

/** What the user typed as a weight. Accepts a comma. Null when it is not a weight between 0 and 1000 kg. */
fun parseKg(text: String): Double? =
    text.trim().takeIf(weightPattern::matches)?.replace(',', '.')?.toDoubleOrNull()?.takeIf { it > 0 && it <= 1000 }
