package de.kopfklar.app

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class PlannerTask(
    val id: Long,
    val title: String,
    val times: List<String>,
    val daily: Boolean,
    val weekdays: List<Int>,
    val done: MutableSet<String> = mutableSetOf()
)

object TaskStore {
    private const val PREFS = "kopfklar_data"
    private const val KEY = "tasks"

    fun all(context: Context): MutableList<PlannerTask> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, "[]") ?: "[]"
        val arr = JSONArray(raw)
        val result = mutableListOf<PlannerTask>()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            val times = o.getJSONArray("times").toStringList()
            val days = o.getJSONArray("weekdays").toIntList()
            val done = o.getJSONArray("done").toStringList().toMutableSet()
            result.add(PlannerTask(o.getLong("id"), o.getString("title"), times,
                o.optBoolean("daily", true), days, done))
        }
        return result
    }

    fun save(context: Context, tasks: List<PlannerTask>) {
        val arr = JSONArray()
        tasks.forEach { t ->
            val o = JSONObject()
            o.put("id", t.id); o.put("title", t.title); o.put("daily", t.daily)
            o.put("times", JSONArray(t.times)); o.put("weekdays", JSONArray(t.weekdays))
            o.put("done", JSONArray(t.done.toList()))
            arr.put(o)
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, arr.toString()).apply()
        TaskWidgetProvider.refresh(context)
    }

    private fun JSONArray.toStringList() = (0 until length()).map { getString(it) }
    private fun JSONArray.toIntList() = (0 until length()).map { getInt(it) }
}
