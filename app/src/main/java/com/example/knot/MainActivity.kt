package com.example.knot

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.knot.adapter.CardAdapter
import com.example.knot.repository.ReminderRepository
import com.example.knot.tasks.Background

class MainActivity : AppCompatActivity(), CardAdapter.CardViewHolder.OnReminderListener {

    private lateinit var recyclerView: RecyclerView
    private lateinit var repository: ReminderRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        findViewById<View>(R.id.main_root).applySystemBarInsetsPadding()

        repository = ReminderRepository(this)
        recyclerView = findViewById(R.id.recyclerview)
        recyclerView.layoutManager = LinearLayoutManager(this)

        requestNotificationPermission()
    }

    override fun onResume() {
        super.onResume()
        Background.run({ repository.getAll() }) { reminders ->
            recyclerView.adapter = CardAdapter(reminders, this)
        }
    }

    override fun onReminderClick(reminderId: Long) {
        val intent = Intent(this, ReminderActivity::class.java).apply {
            putExtra(ReminderActivity.EXTRA_REMINDER_ID, reminderId)
        }
        startActivity(intent)
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_layout, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.addReminderBtn -> {
                startActivity(Intent(this, ReminderActivity::class.java))
                true
            }
            R.id.quitBtn -> {
                finish()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    /** Android 13+ requires a runtime grant before notifications can show. */
    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                REQUEST_POST_NOTIFICATIONS
            )
        }
    }

    companion object {
        private const val REQUEST_POST_NOTIFICATIONS = 1001
    }
}
