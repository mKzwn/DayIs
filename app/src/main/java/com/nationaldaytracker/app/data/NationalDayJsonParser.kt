package com.nationaldaytracker.app.data

import com.nationaldaytracker.app.data.model.DayCategory
import com.nationaldaytracker.app.data.model.FloatingDateRule
import com.nationaldaytracker.app.data.model.NationalDay
import com.nationaldaytracker.app.data.model.NationalMonth
import com.nationaldaytracker.app.data.model.ObservanceType
import org.json.JSONArray
import org.json.JSONObject
import java.time.DayOfWeek

object NationalDayJsonParser {

    fun parseNationalDays(jsonString: String, markCustom: Boolean = false): List<NationalDay> {
        if (jsonString.isBlank()) return emptyList()
        val array = JSONArray(jsonString)
        val result = ArrayList<NationalDay>(array.length())
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            val floatingObj = obj.optJSONObject("floatingRule")
            val floatingRule = floatingObj?.let {
                FloatingDateRule(
                    weekOfMonth = it.getInt("weekOfMonth"),
                    dayOfWeek = DayOfWeek.valueOf(it.getString("dayOfWeek").uppercase())
                )
            }
            val dayOfMonth = if (obj.isNull("dayOfMonth")) null else obj.optInt("dayOfMonth").takeIf { it > 0 }
            val specificDatesArray = obj.optJSONArray("specificDates")
            val specificDates = if (specificDatesArray != null) {
                (0 until specificDatesArray.length()).mapNotNull { idx ->
                    specificDatesArray.optString(idx).takeIf { it.isNotBlank() }
                }
            } else {
                emptyList()
            }
            val ideasArray = obj.optJSONArray("celebrationIdeas")
            val celebrationIdeas = if (ideasArray != null) {
                (0 until ideasArray.length()).mapNotNull { idx ->
                    ideasArray.optString(idx).takeIf { it.isNotBlank() }
                }
            } else {
                emptyList()
            }
            val primaryIdea = obj.optString("celebrationIdea", "").ifBlank {
                celebrationIdeas.firstOrNull().orEmpty()
            }
            result.add(
                NationalDay(
                    id = obj.getString("id"),
                    name = obj.getString("name"),
                    month = obj.optInt("month", 1),
                    dayOfMonth = dayOfMonth,
                    floatingRule = floatingRule,
                    specificDates = specificDates,
                    calendarNote = obj.optString("calendarNote", ""),
                    observanceType = ObservanceType.fromKey(obj.optString("observanceType")),
                    category = DayCategory.fromKey(obj.optString("category")),
                    emoji = obj.optString("emoji", "🎉"),
                    description = obj.optString("description", ""),
                    history = obj.optString("history", ""),
                    foundedYear = obj.optString("foundedYear", ""),
                    founderOrSponsor = obj.optString("founderOrSponsor", ""),
                    celebrationIdea = primaryIdea,
                    celebrationIdeas = celebrationIdeas,
                    isCustom = markCustom || obj.optBoolean("isCustom", false)
                )
            )
        }
        return result
    }

    fun serializeNationalDays(days: List<NationalDay>): String {
        val array = JSONArray()
        days.forEach { day ->
            val obj = JSONObject().apply {
                put("id", day.id)
                put("name", day.name)
                put("month", day.month)
                if (day.dayOfMonth != null) {
                    put("dayOfMonth", day.dayOfMonth)
                } else {
                    put("dayOfMonth", JSONObject.NULL)
                }
                if (day.floatingRule != null) {
                    put(
                        "floatingRule",
                        JSONObject().apply {
                            put("weekOfMonth", day.floatingRule.weekOfMonth)
                            put("dayOfWeek", day.floatingRule.dayOfWeek.name)
                        }
                    )
                } else {
                    put("floatingRule", JSONObject.NULL)
                }
                put("specificDates", JSONArray(day.specificDates))
                put("calendarNote", day.calendarNote)
                put("observanceType", day.observanceType.name)
                put("category", day.category.name)
                put("emoji", day.emoji)
                put("description", day.description)
                put("history", day.history)
                put("foundedYear", day.foundedYear)
                put("founderOrSponsor", day.founderOrSponsor)
                put("celebrationIdea", day.celebrationIdea)
                put("celebrationIdeas", JSONArray(day.celebrationIdeas))
                put("isCustom", day.isCustom)
            }
            array.put(obj)
        }
        return array.toString()
    }

    fun parseNationalMonths(jsonString: String): List<NationalMonth> {
        if (jsonString.isBlank()) return emptyList()
        val array = JSONArray(jsonString)
        val result = ArrayList<NationalMonth>(array.length())
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            val ideasArray = obj.optJSONArray("celebrationIdeas")
            val ideas = if (ideasArray != null) {
                (0 until ideasArray.length()).mapNotNull { idx ->
                    ideasArray.optString(idx).takeIf { it.isNotBlank() }
                }
            } else {
                emptyList()
            }
            result.add(
                NationalMonth(
                    id = obj.getString("id"),
                    name = obj.getString("name"),
                    month = obj.getInt("month"),
                    observanceType = ObservanceType.fromKey(obj.optString("observanceType")),
                    category = DayCategory.fromKey(obj.optString("category")),
                    emoji = obj.optString("emoji", "🗓️"),
                    description = obj.optString("description", ""),
                    history = obj.optString("history", ""),
                    foundedYear = obj.optString("foundedYear", ""),
                    founderOrSponsor = obj.optString("founderOrSponsor", ""),
                    celebrationIdeas = ideas
                )
            )
        }
        return result
    }
}
