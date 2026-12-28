package com.example.knot

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.knot.model.Frequency
import com.example.knot.model.Reminder
import com.example.knot.repository.ReminderRepository
import com.example.knot.tasks.Background
import com.example.knot.tasks.alarm.AlarmScheduler
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class ReminderActivity : AppCompatActivity() {

    private lateinit var title: TextInputEditText
    private lateinit var date: EditText
    private lateinit var frequency: Spinner
    private lateinit var description: EditText
    private lateinit var resume: EditText

    private var editar: Boolean = false
    private var reminder: Reminder? = null
    private lateinit var reminderRepository: ReminderRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_reminder)
        findViewById<View>(R.id.reminder_root).applySystemBarInsetsPadding()

        title = findViewById(R.id.title)
        date = findViewById(R.id.date)
        frequency = findViewById(R.id.spinner)
        description = findViewById(R.id.description)
        resume = findViewById(R.id.resume)

        reminderRepository = ReminderRepository(this)

        ArrayAdapter.createFromResource(
            this,
            R.array.spinner_options,
            android.R.layout.simple_spinner_item
        ).also { adapter ->
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            frequency.adapter = adapter
        }

        val reminderId = intent.getLongExtra(EXTRA_REMINDER_ID, NO_REMINDER)
        if (reminderId != NO_REMINDER) {
            editar = true
            setFieldsEnabled(false)
            Background.run({ reminderRepository.getById(reminderId) }) { loaded ->
                reminder = loaded
                if (loaded != null) fillEditScreen(loaded)
            }
        }

        date.setOnFocusChangeListener { view, hasFocus ->
            if (hasFocus) onDateFocus(view)
        }
    }

    private fun fillEditScreen(reminder: Reminder) {
        title.setText(reminder.title)
        date.setText(dateFormat().format(reminder.firstAlertDate))
        description.setText(reminder.description)
        resume.setText(reminder.resume)
        // Spinner order matches the Frequency declaration order and the
        // spinner_options string array.
        frequency.setSelection(reminder.frequency.ordinal)
    }

    private fun setFieldsEnabled(enabled: Boolean) {
        title.isEnabled = enabled
        date.isEnabled = enabled
        frequency.isEnabled = enabled
        description.isEnabled = enabled
        resume.isEnabled = enabled
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        if (editar) {
            menuInflater.inflate(R.menu.menu_secondary_layout, menu)
        }
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.removeReminderBtn -> {
                MaterialAlertDialogBuilder(this)
                    .setTitle(resources.getString(R.string.confirmDeletion))
                    .setNeutralButton(resources.getString(R.string.cancel)) { _, _ -> }
                    .setPositiveButton(resources.getString(R.string.confirm)) { _, _ ->
                        removerReminder()
                    }
                    .show()
                true
            }
            R.id.editReminderBtn -> {
                setFieldsEnabled(true)
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun removerReminder() {
        val current = reminder ?: return
        Background.run {
            reminderRepository.deleteReminder(current)
            AlarmScheduler.cancel(applicationContext, current.id)
        }
        finish()
    }

    fun onCancelClick(view: View) {
        finish()
    }

    fun onSaveClick(view: View) {
        val titleText = title.text.toString().trim()
        if (titleText.isEmpty()) {
            Toast.makeText(this, R.string.title_required, Toast.LENGTH_SHORT).show()
            return
        }

        val alertDate = try {
            dateFormat().parse(date.text.toString().trim())
        } catch (ex: ParseException) {
            null
        }
        if (alertDate == null) {
            // The 2020 version silently replaced an unparsable date with
            // "now", so the reminder fired immediately without explanation.
            Toast.makeText(this, R.string.invalid_date, Toast.LENGTH_SHORT).show()
            return
        }

        val frequencyParam = Frequency.values()[frequency.selectedItemPosition]
        val resumeText = resume.text.toString()
        val descriptionText = description.text.toString()
        val existing = reminder

        if (editar && existing == null) {
            // Still loading from the database; ignore the tap.
            return
        }

        val toSave = if (editar && existing != null) {
            existing.apply {
                this.title = titleText
                this.resume = resumeText
                this.description = descriptionText
                this.firstAlertDate = alertDate
                this.frequency = frequencyParam
            }
        } else {
            Reminder(
                0L,
                titleText,
                resumeText,
                descriptionText,
                Date(),
                frequencyParam,
                alertDate
            )
        }

        Background.run({
            if (editar) {
                reminderRepository.updateReminder(toSave)
            } else {
                // Wait for the generated id before scheduling: scheduling
                // with id 0 made every new reminder share one alarm.
                reminderRepository.addReminder(toSave)
            }
            AlarmScheduler.cancel(applicationContext, toSave.id)
            AlarmScheduler.schedule(applicationContext, toSave)
            toSave
        }) { saved ->
            maybeOfferExactAlarmSettings(saved)
        }
    }

    /**
     * One-time reminders are exact when allowed. On Android 12+ the user may
     * need to grant that in Settings; the alarm still fires inexactly if
     * they decline.
     */
    private fun maybeOfferExactAlarmSettings(saved: Reminder) {
        if (saved.frequency != Frequency.UNICA_VEZ ||
            Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
            AlarmScheduler.canScheduleExactAlarms(this)
        ) {
            finish()
            return
        }
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.exact_alarm_title)
            .setMessage(R.string.exact_alarm_message)
            .setNeutralButton(R.string.exact_alarm_later) { _, _ -> finish() }
            .setPositiveButton(R.string.exact_alarm_open_settings) { _, _ ->
                startActivity(
                    Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                        data = Uri.parse("package:$packageName")
                    }
                )
                finish()
            }
            .setOnCancelListener { finish() }
            .show()
    }

    fun onDateFocus(view: View) {
        val initial = reminder?.firstAlertDate ?: Date()
        val calendar = Calendar.getInstance().apply { time = initial }

        val datePickerDialog = DatePickerDialog(
            this,
            { _, year, monthOfYear, dayOfMonth ->
                val dateFormatted = String.format(
                    Locale.US, "%02d/%02d/%04d", dayOfMonth, monthOfYear + 1, year
                )
                val timePickerDialog = TimePickerDialog(
                    this,
                    { _, hourOfDay, minute ->
                        val timeFormatted = String.format(Locale.US, "%02d:%02d", hourOfDay, minute)
                        date.setText("$dateFormatted $timeFormatted")
                    },
                    calendar.get(Calendar.HOUR_OF_DAY),
                    calendar.get(Calendar.MINUTE),
                    true
                )
                timePickerDialog.show()
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )
        datePickerDialog.show()
    }

    private fun dateFormat(): SimpleDateFormat =
        SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("pt", "BR")).apply { isLenient = false }

    companion object {
        const val EXTRA_REMINDER_ID = "reminderId"
        private const val NO_REMINDER = -1L
    }
}
