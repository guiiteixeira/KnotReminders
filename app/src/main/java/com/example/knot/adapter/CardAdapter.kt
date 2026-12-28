package com.example.knot.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.knot.R
import com.example.knot.model.Reminder
import java.text.SimpleDateFormat
import java.util.Locale

/**
 * The 2020 adapter polled the database from an endless background thread to
 * learn the item count and bound each card through an AsyncTask, so recycled
 * holders could show the wrong reminder. It now simply renders the list it
 * is given; clicks report the reminder id instead of the list position.
 */
class CardAdapter(
    private val reminders: List<Reminder>,
    private val onReminderListener: CardViewHolder.OnReminderListener
) : RecyclerView.Adapter<CardAdapter.CardViewHolder>() {

    class CardViewHolder(
        view: View,
        private val onReminderListener: OnReminderListener
    ) : RecyclerView.ViewHolder(view), View.OnClickListener {

        var id: Long = 0
        val title: TextView = view.findViewById(R.id.titleView)
        val date: TextView = view.findViewById(R.id.alertDate)
        val resume: TextView = view.findViewById(R.id.resume)

        init {
            view.setOnClickListener(this)
        }

        override fun onClick(v: View?) {
            onReminderListener.onReminderClick(id)
        }

        interface OnReminderListener {
            fun onReminderClick(reminderId: Long)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CardViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.cardview_layout, parent, false) as LinearLayout
        return CardViewHolder(view, onReminderListener)
    }

    override fun getItemCount(): Int = reminders.size

    override fun onBindViewHolder(holder: CardViewHolder, position: Int) {
        val reminder = reminders[position]
        holder.id = reminder.id
        holder.title.text = reminder.title
        holder.date.text = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("pt", "BR"))
            .format(reminder.firstAlertDate)
        holder.resume.text = reminder.resume
    }
}
