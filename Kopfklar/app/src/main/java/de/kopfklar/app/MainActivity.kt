package de.kopfklar.app

import android.Manifest
import android.app.Activity
import android.app.TimePickerDialog
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.*
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

class MainActivity : Activity() {
    private lateinit var list: LinearLayout
    private lateinit var titleInput: EditText
    private lateinit var timesText: TextView
    private val selectedTimes = mutableListOf("08:00")
    private var daily = true
    private val selectedDays = mutableSetOf(1,2,3,4,5,6,7)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestNotificationPermission()
        buildScreen()
        renderTasks()
        ReminderScheduler.scheduleAll(this)
    }

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 28, 22, 20)
            setBackgroundColor(0xFFF7F4FA.toInt())
        }
        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        content.addView(label("Kopfklar 💜", 30, 0xFF493D60.toInt(), true))
        content.addView(label("Dein ruhiger Überblick für heute", 15, 0xFF716A79.toInt()))
        content.addView(space(18))
        content.addView(label("Aufgabe hinzufügen", 20, 0xFF493D60.toInt(), true))

        titleInput = EditText(this).apply {
            hint = "Was möchtest du erledigen?"
            textSize = 16f
            setSingleLine(true)
            setPadding(14, 8, 14, 8)
            setBackgroundColor(0xFFFFFFFF.toInt())
        }
        content.addView(titleInput, marginParams(48, 54, 0, 8))

        val repeatRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        val dailyBox = CheckBox(this).apply { text = "Täglich wiederholen"; isChecked = true
            setOnCheckedChangeListener { _, checked -> daily = checked } }
        repeatRow.addView(dailyBox)
        content.addView(repeatRow)

        val dayRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val dayNames = listOf("Mo","Di","Mi","Do","Fr","Sa","So")
        dayNames.forEachIndexed { index, day ->
            val cb = CheckBox(this).apply {
                text = day; textSize = 11f; isChecked = true; setPadding(0,0,0,0)
                setOnCheckedChangeListener { _, checked ->
                    if (checked) selectedDays.add(index + 1) else selectedDays.remove(index + 1)
                }
            }
            dayRow.addView(cb, LinearParams(0, -2, 1f))
        }
        content.addView(dayRow)

        timesText = label("Erinnerungszeiten: 08:00", 14, 0xFF514B59.toInt())
        content.addView(timesText)
        val timeButtons = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val addTime = Button(this).apply { text = "+ Uhrzeit"; setOnClickListener { pickTime() } }
        val clearTime = Button(this).apply { text = "Zurücksetzen"; setOnClickListener {
            selectedTimes.clear(); timesText.text = "Noch keine Uhrzeit gewählt"
        } }
        timeButtons.addView(addTime, LinearParams(0, -2, 1f))
        timeButtons.addView(clearTime, LinearParams(0, -2, 1f))
        content.addView(timeButtons)

        val save = Button(this).apply {
            text = "Aufgabe speichern"
            setOnClickListener { addTask() }
        }
        content.addView(save, marginParams(-1, 54, 0, 18))
        content.addView(label("Deine Aufgaben", 20, 0xFF493D60.toInt(), true))
        list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        content.addView(list)
        setContentView(root)
    }

    private fun addTask() {
        val title = titleInput.text.toString().trim()
        if (title.isBlank()) { titleInput.error = "Bitte gib eine Aufgabe ein"; return }
        if (selectedTimes.isEmpty()) { Toast.makeText(this, "Bitte mindestens eine Uhrzeit wählen", Toast.LENGTH_SHORT).show(); return }
        val tasks = TaskStore.all(this)
        tasks.add(PlannerTask(System.currentTimeMillis(), title, selectedTimes.distinct().sorted(),
            daily, selectedDays.toList().sorted()))
        TaskStore.save(this, tasks)
        titleInput.text.clear()
        selectedTimes.clear(); selectedTimes.add("08:00")
        timesText.text = "Erinnerungszeiten: 08:00"
        ReminderScheduler.scheduleAll(this)
        renderTasks()
    }

    private fun pickTime() {
        TimePickerDialog(this, { _, hour, minute ->
            val value = "%02d:%02d".format(hour, minute)
            if (!selectedTimes.contains(value)) selectedTimes.add(value)
            selectedTimes.sort()
            timesText.text = "Erinnerungszeiten: " + selectedTimes.joinToString(", ")
        }, 8, 0, true).show()
    }

    private fun renderTasks() {
        if (!::list.isInitialized) return
        list.removeAllViews()
        val today = LocalDate.now().toString()
        TaskStore.all(this).forEach { task ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(10, 8, 4, 8)
                setBackgroundColor(0xFFFFFFFF.toInt())
            }
            val cb = CheckBox(this).apply {
                text = task.title
                textSize = 16f
                isChecked = task.done.contains(today)
                setOnCheckedChangeListener { _, checked ->
                    val all = TaskStore.all(this@MainActivity)
                    val current = all.find { it.id == task.id } ?: return@setOnCheckedChangeListener
                    if (checked) current.done.add(today) else current.done.remove(today)
                    TaskStore.save(this@MainActivity, all)
                    renderTasks()
                }
            }
            row.addView(cb, LinearParams(0, -2, 1f))
            val delete = Button(this).apply {
                text = "×"
                setOnClickListener {
                    TaskStore.save(this@MainActivity, TaskStore.all(this@MainActivity).filterNot { it.id == task.id })
                    ReminderScheduler.scheduleAll(this@MainActivity); renderTasks()
                }
            }
            row.addView(delete)
            list.addView(row, marginParams(-1, -2, 0, 6))
            list.addView(label(task.times.joinToString(" · ") { "🔔 $it" }, 12, 0xFF716A79.toInt()))
        }
        if (TaskStore.all(this).isEmpty()) {
            list.addView(label("Noch keine Aufgaben. Füge oben deine erste Aufgabe hinzu. 💜", 14, 0xFF716A79.toInt()))
        }
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 42)
        }
    }

    private fun label(text: String, size: Int, color: Int, bold: Boolean = false) =
        TextView(this).apply { this.text = text; textSize = size.toFloat(); setTextColor(color)
            if (bold) setTypeface(typeface, android.graphics.Typeface.BOLD) }
    private fun space(height: Int) = View(this).apply { layoutParams = LinearLayout.LayoutParams(1, height) }
    private fun marginParams(w: Int, h: Int, top: Int, bottom: Int) =
        LinearLayout.LayoutParams(w, h).apply { setMargins(0, top, 0, bottom) }
    private fun LinearParams(w: Int, h: Int, weight: Float) = LinearLayout.LayoutParams(w, h, weight)
}
