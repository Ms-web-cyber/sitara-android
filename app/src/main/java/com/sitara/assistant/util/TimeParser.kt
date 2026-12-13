package com.sitara.assistant.util

import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.Locale

data class ParsedReminder(
    val title: String,
    val triggerAt: Long,
    val repeatRule: String,
    val repeatMinutes: Int
)

/**
 * Small, honest natural-time parser. Understands the common shapes and
 * otherwise falls back to "in one hour" — the user can always edit the fields.
 */
object TimeParser {

    private val everyAmount = Regex("\\b(?:every|har)\\s+(\\d+)\\s*(minutes?|mins?|m|hours?|hrs?|h)\\b")
    private val inAmount = Regex("\\b(?:in|after|baad)\\s+(\\d+)\\s*(minutes?|mins?|m|hours?|hrs?|h)\\b")
    private val dailyTime = Regex("\\b(?:every\\s*day|daily|har\\s*din|roz)\\b(?:\\s*(?:at|par))?\\s*(\\d{1,2})(?::(\\d{2}))?\\s*(am|pm|baje)?")
    private val weekdaysTime = Regex("\\b(?:every\\s*)?weekdays?\\b(?:\\s*(?:at|par))?\\s*(\\d{1,2})(?::(\\d{2}))?\\s*(am|pm|baje)?")
    private val tomorrowTime = Regex("\\b(?:tomorrow|kal)\\b(?:\\s*(?:at|par))?\\s*(\\d{1,2})(?::(\\d{2}))?\\s*(am|pm|baje)?")
    private val todayTime = Regex("\\b(?:today|aaj)\\b(?:\\s*(?:at|par))?\\s*(\\d{1,2})(?::(\\d{2}))?\\s*(am|pm|baje)?")
    private val plainAt = Regex("\\bat\\s+(\\d{1,2})(?::(\\d{2}))?\\s*(am|pm|baje)?")

    fun parse(raw: String, now: Long = System.currentTimeMillis()): ParsedReminder {
        val input = raw.trim()
        val lower = input.lowercase(Locale.ROOT)
        val zone = ZoneId.systemDefault()
        val current = Instant.ofEpochMilli(now).atZone(zone)

        fun cleanTitle(match: MatchResult?): String {
            var title = input
            if (match != null) {
                title = title.removeRange(match.range.first, match.range.last + 1)
            }
            title = title
                .replace(Regex("(?i)\\b(remind me to|remind me|reminder|yaad dilana|yaad dilao)\\b"), " ")
                .trim(' ', ',', '.', '-', ':', ';')
                .replace(Regex("\\s{2,}"), " ")
            return title.ifBlank { "Reminder" }
        }

        everyAmount.find(lower)?.let { match ->
            val amount = match.groupValues[1].toIntOrNull() ?: 1
            val unit = match.groupValues[2]
            val minutes = if (unit.startsWith("h")) amount * 60 else amount
            return ParsedReminder(
                title = cleanTitle(match),
                triggerAt = now + minutes * 60_000L,
                repeatRule = "MINUTES",
                repeatMinutes = minutes.coerceAtLeast(1)
            )
        }

        inAmount.find(lower)?.let { match ->
            val amount = match.groupValues[1].toIntOrNull() ?: 1
            val unit = match.groupValues[2]
            val minutes = if (unit.startsWith("h")) amount * 60 else amount
            return ParsedReminder(
                title = cleanTitle(match),
                triggerAt = now + minutes * 60_000L,
                repeatRule = "NONE",
                repeatMinutes = 0
            )
        }

        dailyTime.find(lower)?.let { match ->
            val time = timeFrom(match)
            val trigger = nextOccurrence(current, time, daily = true, weekdaysOnly = false)
            return ParsedReminder(cleanTitle(match), trigger, "DAILY", 0)
        }

        weekdaysTime.find(lower)?.let { match ->
            val time = timeFrom(match)
            val trigger = nextOccurrence(current, time, daily = false, weekdaysOnly = true)
            return ParsedReminder(cleanTitle(match), trigger, "WEEKDAYS", 0)
        }

        tomorrowTime.find(lower)?.let { match ->
            val time = timeFrom(match)
            val date = current.toLocalDate().plusDays(1)
            return ParsedReminder(
                cleanTitle(match),
                ZonedDateTime.of(date, time, zone).toInstant().toEpochMilli(),
                "NONE",
                0
            )
        }

        todayTime.find(lower)?.let { match ->
            val time = timeFrom(match)
            var date = current.toLocalDate()
            if (ZonedDateTime.of(date, time, zone).toInstant().toEpochMilli() <= now) {
                date = date.plusDays(1)
            }
            return ParsedReminder(
                cleanTitle(match),
                ZonedDateTime.of(date, time, zone).toInstant().toEpochMilli(),
                "NONE",
                0
            )
        }

        plainAt.find(lower)?.let { match ->
            val time = timeFrom(match)
            val trigger = nextOccurrence(current, time, daily = false, weekdaysOnly = false)
            return ParsedReminder(cleanTitle(match), trigger, "NONE", 0)
        }

        return ParsedReminder(
            title = cleanTitle(null),
            triggerAt = now + 60 * 60_000L,
            repeatRule = "NONE",
            repeatMinutes = 0
        )
    }

    private fun timeFrom(match: MatchResult): LocalTime {
        val hourRaw = match.groupValues[1].toIntOrNull() ?: 9
        val minute = match.groupValues.getOrNull(2)?.toIntOrNull() ?: 0
        val suffix = match.groupValues.getOrNull(3).orEmpty().lowercase(Locale.ROOT)
        var hour = hourRaw.coerceIn(0, 23)
        if (suffix == "pm" && hour < 12) hour += 12
        if (suffix == "am" && hour == 12) hour = 0
        return LocalTime.of(hour, minute.coerceIn(0, 59))
    }

    private fun nextOccurrence(
        current: ZonedDateTime,
        time: LocalTime,
        daily: Boolean,
        weekdaysOnly: Boolean
    ): Long {
        var date = current.toLocalDate()
        var candidate = ZonedDateTime.of(date, time, current.zone)
        while (candidate.toInstant().toEpochMilli() <= current.toInstant().toEpochMilli() ||
            (weekdaysOnly && (date.dayOfWeek == DayOfWeek.SATURDAY || date.dayOfWeek == DayOfWeek.SUNDAY))
        ) {
            date = date.plusDays(1)
            candidate = ZonedDateTime.of(date, time, current.zone)
        }
        return candidate.toInstant().toEpochMilli()
    }

    fun describeNext(at: Long): String {
        val zone = ZoneId.systemDefault()
        val date = Instant.ofEpochMilli(at).atZone(zone)
        val today = LocalDate.now(zone)
        val day = when (date.toLocalDate()) {
            today -> "Today"
            today.plusDays(1) -> "Tomorrow"
            else -> date.dayOfWeek.name.lowercase(Locale.ROOT)
                .replaceFirstChar { it.titlecase(Locale.ROOT) }
        }
        val hour = date.hour
        val minute = date.minute.toString().padStart(2, '0')
        val suffix = if (hour < 12) "AM" else "PM"
        val displayHour = when {
            hour == 0 -> 12
            hour > 12 -> hour - 12
            else -> hour
        }
        return "$day, $displayHour:$minute $suffix"
    }
}
