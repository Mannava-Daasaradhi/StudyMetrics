package com.studytrack.india.data.seed

import java.time.LocalDate

/**
 * Hard-coded Indian national holiday calendar for 2024-2030. Variable holidays
 * (Holi, Good Friday, Eid ul-Fitr, Dussehra, Diwali, Guru Nanak Jayanti) cannot be
 * derived cheaply from Gregorian formulas — explicit per-year lookup. Approximate
 * dates are acceptable per spec.
 */
object HolidaySeeder {

    const val MIN_YEAR: Int = 2024
    const val MAX_YEAR: Int = 2030

    data class Template(val date: LocalDate, val name: String)

    fun nationalHolidaysForRange(startYear: Int = MIN_YEAR, endYear: Int = MAX_YEAR): List<Template> {
        val result = mutableListOf<Template>()
        for (year in startYear..endYear) {
            result += Template(LocalDate.of(year, 1, 26),  "Republic Day")
            result += Template(LocalDate.of(year, 4, 14),  "Ambedkar Jayanti")
            result += Template(LocalDate.of(year, 8, 15),  "Independence Day")
            result += Template(LocalDate.of(year, 10, 2),  "Gandhi Jayanti")
            result += Template(LocalDate.of(year, 12, 25), "Christmas")

            VARIABLE_HOLIDAYS[year]?.forEach { (name, date) ->
                result += Template(date, name)
            }
        }
        return result
    }

    private val VARIABLE_HOLIDAYS: Map<Int, List<Pair<String, LocalDate>>> = mapOf(
        2024 to listOf(
            "Holi"                to LocalDate.of(2024, 3, 25),
            "Good Friday"         to LocalDate.of(2024, 3, 29),
            "Eid ul-Fitr"         to LocalDate.of(2024, 4, 10),
            "Dussehra"            to LocalDate.of(2024, 10, 12),
            "Diwali"              to LocalDate.of(2024, 11, 1),
            "Guru Nanak Jayanti"  to LocalDate.of(2024, 11, 15)
        ),
        2025 to listOf(
            "Holi"                to LocalDate.of(2025, 3, 14),
            "Good Friday"         to LocalDate.of(2025, 4, 18),
            "Eid ul-Fitr"         to LocalDate.of(2025, 3, 31),
            "Dussehra"            to LocalDate.of(2025, 10, 2),
            "Diwali"              to LocalDate.of(2025, 10, 20),
            "Guru Nanak Jayanti"  to LocalDate.of(2025, 11, 5)
        ),
        2026 to listOf(
            "Holi"                to LocalDate.of(2026, 3, 4),
            "Good Friday"         to LocalDate.of(2026, 4, 3),
            "Eid ul-Fitr"         to LocalDate.of(2026, 3, 20),
            "Dussehra"            to LocalDate.of(2026, 10, 20),
            "Diwali"              to LocalDate.of(2026, 11, 8),
            "Guru Nanak Jayanti"  to LocalDate.of(2026, 11, 24)
        ),
        2027 to listOf(
            "Holi"                to LocalDate.of(2027, 3, 22),
            "Good Friday"         to LocalDate.of(2027, 3, 26),
            "Eid ul-Fitr"         to LocalDate.of(2027, 3, 10),
            "Dussehra"            to LocalDate.of(2027, 10, 10),
            "Diwali"              to LocalDate.of(2027, 10, 29),
            "Guru Nanak Jayanti"  to LocalDate.of(2027, 11, 14)
        ),
        2028 to listOf(
            "Holi"                to LocalDate.of(2028, 3, 11),
            "Good Friday"         to LocalDate.of(2028, 4, 14),
            "Eid ul-Fitr"         to LocalDate.of(2028, 2, 27),
            "Dussehra"            to LocalDate.of(2028, 9, 28),
            "Diwali"              to LocalDate.of(2028, 10, 17),
            "Guru Nanak Jayanti"  to LocalDate.of(2028, 11, 2)
        ),
        2029 to listOf(
            "Holi"                to LocalDate.of(2029, 3, 1),
            "Good Friday"         to LocalDate.of(2029, 3, 30),
            "Eid ul-Fitr"         to LocalDate.of(2029, 2, 15),
            "Dussehra"            to LocalDate.of(2029, 10, 16),
            "Diwali"              to LocalDate.of(2029, 11, 5),
            "Guru Nanak Jayanti"  to LocalDate.of(2029, 11, 21)
        ),
        2030 to listOf(
            "Holi"                to LocalDate.of(2030, 3, 20),
            "Good Friday"         to LocalDate.of(2030, 4, 19),
            "Eid ul-Fitr"         to LocalDate.of(2030, 2, 5),
            "Dussehra"            to LocalDate.of(2030, 10, 6),
            "Diwali"              to LocalDate.of(2030, 10, 26),
            "Guru Nanak Jayanti"  to LocalDate.of(2030, 11, 10)
        )
    )
}
