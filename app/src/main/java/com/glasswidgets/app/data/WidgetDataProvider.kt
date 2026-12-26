package com.glasswidgets.app.data

import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime
import java.time.chrono.HijrahDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoField
import java.util.Locale

data class ClockCalendarData(
    val timeText: String,
    val amPmText: String,
    val dayOfWeek: String,
    val gregorianDate: String,
    val hijriDate: String
)

data class PrayerItem(
    val nameAr: String,
    val nameEn: String,
    val time: LocalTime,
    val formattedTime: String,
    val isNext: Boolean
)

data class PrayerScheduleData(
    val cityDisplay: String,
    val nextPrayerName: String,
    val countdownText: String,
    val prayers: List<PrayerItem>
)

data class WeatherData(
    val cityDisplay: String,
    val tempCelsius: Int,
    val condition: String,
    val highLow: String,
    val humidity: String,
    val iconEmoji: String
)

object WidgetDataProvider {

    private val hijriMonthsAr = listOf(
        "محرم", "صفر", "ربيع الأول", "ربيع الآخر",
        "جمادى الأولى", "جمادى الآخرة", "رجب", "شعبان",
        "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
    )

    private val hijriMonthsEn = listOf(
        "Muharram", "Safar", "Rabi' I", "Rabi' II",
        "Jumada I", "Jumada II", "Rajab", "Sha'ban",
        "Ramadan", "Shawwal", "Dhu al-Qi'dah", "Dhu al-Hijjah"
    )

    val supportedCities = listOf("Cairo", "Makkah", "Riyadh", "Dubai", "London")

    fun cityLabel(city: String, language: AppLanguage): String = when (city) {
        "Cairo" -> if (language == AppLanguage.ARABIC) "القاهرة" else "Cairo"
        "Makkah" -> if (language == AppLanguage.ARABIC) "مكة المكرمة" else "Makkah"
        "Riyadh" -> if (language == AppLanguage.ARABIC) "الرياض" else "Riyadh"
        "Dubai" -> if (language == AppLanguage.ARABIC) "دبي" else "Dubai"
        "London" -> if (language == AppLanguage.ARABIC) "لندن" else "London"
        else -> city
    }

    fun getClockCalendar(settings: WidgetSettings): ClockCalendarData {
        val nowTime = LocalTime.now()
        val nowDate = LocalDate.now()
        val locale = if (settings.language == AppLanguage.ARABIC) Locale("ar") else Locale.ENGLISH

        val timePattern = if (settings.use24HourFormat) "HH:mm" else "hh:mm"
        val timeText = nowTime.format(DateTimeFormatter.ofPattern(timePattern, Locale.ENGLISH))
        val amPmText = if (settings.use24HourFormat) {
            ""
        } else if (nowTime.hour < 12) {
            if (settings.language == AppLanguage.ARABIC) "ص" else "AM"
        } else {
            if (settings.language == AppLanguage.ARABIC) "م" else "PM"
        }

        val dayOfWeek = nowDate.format(DateTimeFormatter.ofPattern("EEEE", locale))
        val gregorianDate = nowDate.format(DateTimeFormatter.ofPattern("d MMM yyyy", locale))

        val hijri = HijrahDate.now()
        val hDay = hijri.get(ChronoField.DAY_OF_MONTH)
        val hMonthIndex = (hijri.get(ChronoField.MONTH_OF_YEAR) - 1).coerceIn(0, 11)
        val hYear = hijri.get(ChronoField.YEAR_OF_ERA)
        val hMonthName = if (settings.language == AppLanguage.ARABIC) {
            hijriMonthsAr[hMonthIndex]
        } else {
            hijriMonthsEn[hMonthIndex]
        }
        val hijriSuffix = if (settings.language == AppLanguage.ARABIC) "هـ" else "AH"
        val hijriDate = "$hDay $hMonthName $hYear $hijriSuffix"

        return ClockCalendarData(
            timeText = timeText,
            amPmText = amPmText,
            dayOfWeek = dayOfWeek,
            gregorianDate = gregorianDate,
            hijriDate = hijriDate
        )
    }

    fun getPrayerSchedule(settings: WidgetSettings): PrayerScheduleData {
        val baseTimes = when (settings.city) {
            "Makkah" -> listOf(
                Triple("الفجر", "Fajr", LocalTime.of(5, 28)),
                Triple("الظهر", "Dhuhr", LocalTime.of(12, 24)),
                Triple("العصر", "Asr", LocalTime.of(15, 38)),
                Triple("المغرب", "Maghrib", LocalTime.of(17, 56)),
                Triple("العشاء", "Isha", LocalTime.of(19, 26))
            )
            "Riyadh" -> listOf(
                Triple("الفجر", "Fajr", LocalTime.of(5, 14)),
                Triple("الظهر", "Dhuhr", LocalTime.of(11, 56)),
                Triple("العصر", "Asr", LocalTime.of(15, 4)),
                Triple("المغرب", "Maghrib", LocalTime.of(17, 19)),
                Triple("العشاء", "Isha", LocalTime.of(18, 49))
            )
            "Dubai" -> listOf(
                Triple("الفجر", "Fajr", LocalTime.of(5, 33)),
                Triple("الظهر", "Dhuhr", LocalTime.of(12, 21)),
                Triple("العصر", "Asr", LocalTime.of(15, 31)),
                Triple("المغرب", "Maghrib", LocalTime.of(17, 46)),
                Triple("العشاء", "Isha", LocalTime.of(19, 16))
            )
            "London" -> listOf(
                Triple("الفجر", "Fajr", LocalTime.of(6, 12)),
                Triple("الظهر", "Dhuhr", LocalTime.of(12, 4)),
                Triple("العصر", "Asr", LocalTime.of(13, 52)),
                Triple("المغرب", "Maghrib", LocalTime.of(15, 58)),
                Triple("العشاء", "Isha", LocalTime.of(17, 45))
            )
            else -> listOf( // Cairo
                Triple("الفجر", "Fajr", LocalTime.of(5, 15)),
                Triple("الظهر", "Dhuhr", LocalTime.of(11, 58)),
                Triple("العصر", "Asr", LocalTime.of(14, 52)),
                Triple("المغرب", "Maghrib", LocalTime.of(17, 6)),
                Triple("العشاء", "Isha", LocalTime.of(18, 28))
            )
        }

        val now = LocalTime.now()
        val nextIndex = baseTimes.indexOfFirst { it.third.isAfter(now) }.let {
            if (it == -1) 0 else it
        }

        val timeFmt = DateTimeFormatter.ofPattern("hh:mm", Locale.ENGLISH)
        val prayers = baseTimes.mapIndexed { idx, (ar, en, time) ->
            PrayerItem(
                nameAr = ar,
                nameEn = en,
                time = time,
                formattedTime = time.format(timeFmt),
                isNext = idx == nextIndex
            )
        }

        val nextPrayer = prayers[nextIndex]
        val nextTime = nextPrayer.time
        val duration = if (nextTime.isAfter(now)) {
            Duration.between(now, nextTime)
        } else {
            Duration.between(now, LocalTime.MAX).plus(Duration.between(LocalTime.MIN, nextTime))
        }
        val hours = duration.toHours()
        val minutes = duration.toMinutes() % 60

        val nextName = if (settings.language == AppLanguage.ARABIC) nextPrayer.nameAr else nextPrayer.nameEn
        val countdown = if (settings.language == AppLanguage.ARABIC) {
            "متبقي ${hours}س ${minutes}د"
        } else {
            "in ${hours}h ${minutes}m"
        }

        return PrayerScheduleData(
            cityDisplay = cityLabel(settings.city, settings.language),
            nextPrayerName = nextName,
            countdownText = countdown,
            prayers = prayers
        )
    }

    fun getWeather(settings: WidgetSettings): WeatherData {
        val isAr = settings.language == AppLanguage.ARABIC
        val cityDisplay = cityLabel(settings.city, settings.language)
        return when (settings.city) {
            "Makkah" -> WeatherData(
                cityDisplay = cityDisplay,
                tempCelsius = 29,
                condition = if (isAr) "مشمس وصافٍ" else "Clear & Sunny",
                highLow = if (isAr) "عظمى 31° • صغرى 20°" else "H:31°  L:20°",
                humidity = if (isAr) "الرطوبة 38%" else "Humidity 38%",
                iconEmoji = "☀️"
            )
            "Riyadh" -> WeatherData(
                cityDisplay = cityDisplay,
                tempCelsius = 22,
                condition = if (isAr) "سماء صافية" else "Clear Sky",
                highLow = if (isAr) "عظمى 24° • صغرى 12°" else "H:24°  L:12°",
                humidity = if (isAr) "الرطوبة 28%" else "Humidity 28%",
                iconEmoji = "🌤️"
            )
            "Dubai" -> WeatherData(
                cityDisplay = cityDisplay,
                tempCelsius = 26,
                condition = if (isAr) "مشمس لطيف" else "Pleasant Sun",
                highLow = if (isAr) "عظمى 28° • صغرى 19°" else "H:28°  L:19°",
                humidity = if (isAr) "الرطوبة 54%" else "Humidity 54%",
                iconEmoji = "☀️"
            )
            "London" -> WeatherData(
                cityDisplay = cityDisplay,
                tempCelsius = 9,
                condition = if (isAr) "غائم جزئياً" else "Partly Cloudy",
                highLow = if (isAr) "عظمى 11° • صغرى 5°" else "H:11°  L:5°",
                humidity = if (isAr) "الرطوبة 78%" else "Humidity 78%",
                iconEmoji = "⛅"
            )
            else -> WeatherData(
                cityDisplay = cityDisplay,
                tempCelsius = 21,
                condition = if (isAr) "معتدل وهادئ" else "Mild & Breezy",
                highLow = if (isAr) "عظمى 23° • صغرى 13°" else "H:23°  L:13°",
                humidity = if (isAr) "الرطوبة 46%" else "Humidity 46%",
                iconEmoji = "🌤️"
            )
        }
    }
}
