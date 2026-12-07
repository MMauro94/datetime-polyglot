// https://github.com/MMauro94/datetime-polyglot/issues/20
@file:Suppress("TooManyFunctions", "CyclomaticComplexMethod")

package dev.mmauro.datetimepolyglot

import com.ibm.icu.text.DateTimePatternGenerator
import com.ibm.icu.text.DisplayContext
import com.ibm.icu.util.ULocale
import dev.mmauro.datetimepolyglot.localizers.absolute.DateStyle
import dev.mmauro.datetimepolyglot.localizers.absolute.LocalTimeStyle
import dev.mmauro.datetimepolyglot.localizers.absolute.TimeOptions
import dev.mmauro.datetimepolyglot.localizers.absolute.TimeStyle
import dev.mmauro.datetimepolyglot.localizers.absolute.ZonedTimeStyle
import dev.mmauro.datetimepolyglot.localizers.relative.RelativeDirection
import dev.mmauro.datetimepolyglot.localizers.relative.RelativeUnit
import dev.mmauro.datetimepolyglot.styles.DurationStyle
import dev.mmauro.datetimepolyglot.styles.RelativeUnitStyle
import dev.mmauro.datetimepolyglot.styles.TimeZoneStyle
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toJavaZoneId
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.Month
import java.time.ZonedDateTime
import java.time.temporal.Temporal
import com.ibm.icu.text.DateFormat as IcuDateFormat
import com.ibm.icu.text.MeasureFormat as IcuMeasureFormat
import com.ibm.icu.text.RelativeDateTimeFormatter as IcuRelativeDateTimeFormatter
import com.ibm.icu.text.SimpleDateFormat as IcuSimpleDateFormat
import com.ibm.icu.util.Measure as IcuMeasure
import com.ibm.icu.util.MeasureUnit as IcuMeasureUnit
import com.ibm.icu.util.TimeZone as IcuTimeZone

// DATE FORMAT
internal actual typealias DateFormat = IcuDateFormat

internal actual fun DateFormat.format(month: Month) = format(month as Any)
internal actual fun DateFormat.format(zonedDateTime: ZonedDateTime) = format(zonedDateTime as Temporal)
internal actual fun DateFormat.format(localDateTime: LocalDateTime) = format(localDateTime as Temporal)
internal actual fun DateFormat.format(localDate: LocalDate) = format(localDate as Temporal)
internal actual fun DateFormat.format(localTime: LocalTime) = format(localTime as Temporal)

// SIMPLE DATE FORMAT
internal actual typealias SimpleDateFormat = IcuSimpleDateFormat

internal actual fun getDateFormatForSkeleton(skeleton: String, locale: PlatformLocale) =
    IcuDateFormat.getInstanceForSkeleton(skeleton, locale) as IcuSimpleDateFormat

internal actual fun getDateFormatInstance(dateStyle: DateStyle, locale: PlatformLocale) =
    IcuDateFormat.getDateInstance(dateStyle.toDateFormatStyle(), locale) as IcuSimpleDateFormat

internal actual fun getTimeFormatInstance(timeOptions: TimeOptions<TimeStyle>, locale: PlatformLocale): SimpleDateFormat {
    return IcuDateFormat.getTimeInstance(
        timeOptions.styleOptions.toDateFormatStyle(),
        locale.withHourCycle(timeOptions.hourCycle),
    ) as IcuSimpleDateFormat
}

internal actual fun getDateTimeFormatInstance(
    dateStyle: DateStyle,
    timeOptions: TimeOptions<TimeStyle>,
    locale: PlatformLocale,
): SimpleDateFormat {
    return IcuDateFormat.getDateTimeInstance(
        dateStyle.toDateFormatStyle(),
        timeOptions.styleOptions.toDateFormatStyle(),
        locale.withHourCycle(timeOptions.hourCycle),
    ) as IcuSimpleDateFormat
}

internal fun DateStyle.toDateFormatStyle() = when (this) {
    DateStyle.SHORT -> IcuDateFormat.SHORT
    DateStyle.MEDIUM -> IcuDateFormat.MEDIUM
    DateStyle.LONG -> IcuDateFormat.LONG
    DateStyle.FULL -> IcuDateFormat.FULL
}

private fun TimeStyle.toDateFormatStyle() = when (this) {
    LocalTimeStyle.SHORT -> IcuDateFormat.SHORT
    LocalTimeStyle.MEDIUM -> IcuDateFormat.MEDIUM
    ZonedTimeStyle.LONG -> IcuDateFormat.LONG
    ZonedTimeStyle.FULL -> IcuDateFormat.FULL
}

// TIMEZONE
internal actual fun TimeZone.getDisplayName(style: TimeZoneStyle, locale: PlatformLocale): String {
    if (style == TimeZoneStyle.Generic.ID) {
        return id
    }

    val javaTimeZone = this.toJavaZoneId()
    return IcuTimeZone.getTimeZone(javaTimeZone.id, IcuTimeZone.TIMEZONE_JDK).getDisplayName(false, style.toIcuStyle(), locale)
}

private fun TimeZoneStyle.toIcuStyle() = when (this) {
    // Generic
    TimeZoneStyle.Generic.ID -> error("Unsupported ICU TimeZone style ID: should be handled separately")
    TimeZoneStyle.Generic.NON_LOCATION_SHORT -> IcuTimeZone.SHORT_GENERIC
    TimeZoneStyle.Generic.NON_LOCATION_LONG -> IcuTimeZone.LONG_GENERIC
    TimeZoneStyle.Generic.LOCATION -> IcuTimeZone.GENERIC_LOCATION
    // Specific
    TimeZoneStyle.Specific.NON_LOCATION_SHORT -> IcuTimeZone.SHORT
    TimeZoneStyle.Specific.NON_LOCATION_LONG -> IcuTimeZone.LONG
    // GMT
    TimeZoneStyle.Gmt.SHORT -> IcuTimeZone.SHORT_GMT
    TimeZoneStyle.Gmt.LONG -> IcuTimeZone.LONG_GMT
}

// RELATIVE TIME
internal actual typealias RelativeDateTimeFormatter = IcuRelativeDateTimeFormatter

internal actual fun getRelativeDateTimeFormatter(locale: PlatformLocale, style: RelativeUnitStyle): RelativeDateTimeFormatter {
    val style = when (style) {
        RelativeUnitStyle.NARROW -> IcuRelativeDateTimeFormatter.Style.NARROW
        RelativeUnitStyle.SHORT -> IcuRelativeDateTimeFormatter.Style.SHORT
        RelativeUnitStyle.LONG -> IcuRelativeDateTimeFormatter.Style.LONG
    }
    return IcuRelativeDateTimeFormatter.getInstance(locale.toULocale(), null, style, DisplayContext.CAPITALIZATION_NONE)
}

internal actual fun RelativeDateTimeFormatter.formatNumeric(quantity: Double, unit: RelativeUnit): String {
    val relativeUnit = when (unit) {
        RelativeUnit.DateTimeComponent.SECOND -> IcuRelativeDateTimeFormatter.RelativeDateTimeUnit.SECOND
        RelativeUnit.DateTimeComponent.MINUTE -> IcuRelativeDateTimeFormatter.RelativeDateTimeUnit.MINUTE
        RelativeUnit.DateTimeComponent.HOUR -> IcuRelativeDateTimeFormatter.RelativeDateTimeUnit.HOUR
        RelativeUnit.DateTimeComponent.DAY -> IcuRelativeDateTimeFormatter.RelativeDateTimeUnit.DAY
        RelativeUnit.DateTimeComponent.WEEK -> IcuRelativeDateTimeFormatter.RelativeDateTimeUnit.WEEK
        RelativeUnit.DateTimeComponent.MONTH -> IcuRelativeDateTimeFormatter.RelativeDateTimeUnit.MONTH
        RelativeUnit.DateTimeComponent.YEAR -> IcuRelativeDateTimeFormatter.RelativeDateTimeUnit.YEAR
        is RelativeUnit.DayOfWeek -> when (unit.dayOfWeek) {
            DayOfWeek.MONDAY -> IcuRelativeDateTimeFormatter.RelativeDateTimeUnit.MONDAY
            DayOfWeek.TUESDAY -> IcuRelativeDateTimeFormatter.RelativeDateTimeUnit.TUESDAY
            DayOfWeek.WEDNESDAY -> IcuRelativeDateTimeFormatter.RelativeDateTimeUnit.WEDNESDAY
            DayOfWeek.THURSDAY -> IcuRelativeDateTimeFormatter.RelativeDateTimeUnit.THURSDAY
            DayOfWeek.FRIDAY -> IcuRelativeDateTimeFormatter.RelativeDateTimeUnit.FRIDAY
            DayOfWeek.SATURDAY -> IcuRelativeDateTimeFormatter.RelativeDateTimeUnit.SATURDAY
            DayOfWeek.SUNDAY -> IcuRelativeDateTimeFormatter.RelativeDateTimeUnit.SUNDAY
        }
    }
    return formatNumeric(quantity, relativeUnit)
}

internal actual fun RelativeDateTimeFormatter.formatDirection(direction: RelativeDirection, unit: RelativeUnit): String? {
    val direction = when (direction) {
        RelativeDirection.LAST_2 -> IcuRelativeDateTimeFormatter.Direction.LAST_2
        RelativeDirection.LAST -> IcuRelativeDateTimeFormatter.Direction.LAST
        RelativeDirection.THIS -> IcuRelativeDateTimeFormatter.Direction.THIS
        RelativeDirection.NEXT -> IcuRelativeDateTimeFormatter.Direction.NEXT
        RelativeDirection.NEXT_2 -> IcuRelativeDateTimeFormatter.Direction.NEXT_2
    }
    val unit = when (unit) {
        RelativeUnit.DateTimeComponent.SECOND -> return null
        RelativeUnit.DateTimeComponent.MINUTE -> IcuRelativeDateTimeFormatter.AbsoluteUnit.MINUTE
        RelativeUnit.DateTimeComponent.HOUR -> IcuRelativeDateTimeFormatter.AbsoluteUnit.HOUR
        RelativeUnit.DateTimeComponent.DAY -> IcuRelativeDateTimeFormatter.AbsoluteUnit.DAY
        RelativeUnit.DateTimeComponent.WEEK -> IcuRelativeDateTimeFormatter.AbsoluteUnit.WEEK
        RelativeUnit.DateTimeComponent.MONTH -> IcuRelativeDateTimeFormatter.AbsoluteUnit.MONTH
        RelativeUnit.DateTimeComponent.YEAR -> IcuRelativeDateTimeFormatter.AbsoluteUnit.YEAR
        is RelativeUnit.DayOfWeek -> when (unit.dayOfWeek) {
            DayOfWeek.MONDAY -> IcuRelativeDateTimeFormatter.AbsoluteUnit.MONDAY
            DayOfWeek.TUESDAY -> IcuRelativeDateTimeFormatter.AbsoluteUnit.TUESDAY
            DayOfWeek.WEDNESDAY -> IcuRelativeDateTimeFormatter.AbsoluteUnit.WEDNESDAY
            DayOfWeek.THURSDAY -> IcuRelativeDateTimeFormatter.AbsoluteUnit.THURSDAY
            DayOfWeek.FRIDAY -> IcuRelativeDateTimeFormatter.AbsoluteUnit.FRIDAY
            DayOfWeek.SATURDAY -> IcuRelativeDateTimeFormatter.AbsoluteUnit.SATURDAY
            DayOfWeek.SUNDAY -> IcuRelativeDateTimeFormatter.AbsoluteUnit.SUNDAY
        }
    }
    return format(direction, unit)
}

internal actual fun RelativeDateTimeFormatter.formatNow(): String? {
    return format(IcuRelativeDateTimeFormatter.Direction.PLAIN, IcuRelativeDateTimeFormatter.AbsoluteUnit.NOW)
}

// UNITS
internal actual typealias MeasureFormat = IcuMeasureFormat
internal actual typealias MeasureUnit = IcuMeasureUnit
internal actual typealias Measure = IcuMeasure

internal actual fun getMeasureFormat(locale: PlatformLocale, durationStyle: DurationStyle): MeasureFormat {
    return IcuMeasureFormat.getInstance(locale, durationStyle.toIcuFormatWidth())
}

private fun DurationStyle.toIcuFormatWidth() = when (this) {
    DurationStyle.NARROW -> IcuMeasureFormat.FormatWidth.NARROW
    DurationStyle.SHORT -> IcuMeasureFormat.FormatWidth.SHORT
    DurationStyle.WIDE -> IcuMeasureFormat.FormatWidth.WIDE
}

// LOCALE
internal actual fun PlatformLocale.getDefaultHourCycle(): HourCycle {
    return when (checkNotNull(DateTimePatternGenerator.getInstance(this).defaultHourCycle) { "null default hour cycle for $this" }) {
        IcuDateFormat.HourCycle.HOUR_CYCLE_11 -> HourCycle.HOURS_11
        IcuDateFormat.HourCycle.HOUR_CYCLE_12 -> HourCycle.HOURS_12
        IcuDateFormat.HourCycle.HOUR_CYCLE_23 -> HourCycle.HOURS_23
        IcuDateFormat.HourCycle.HOUR_CYCLE_24 -> HourCycle.HOURS_24
    }
}

internal actual class ULocaleBuilder {
    private val builder = ULocale.Builder()

    actual fun setLocale(locale: PlatformLocale) = apply {
        builder.setLocale(locale.toULocale())
    }

    actual fun setUnicodeLocaleKeyword(keyword: String, value: String) = apply {
        builder.setUnicodeLocaleKeyword(keyword, value)
    }

    actual fun build(): PlatformLocale {
        return builder.build().toLocale()
    }
}
