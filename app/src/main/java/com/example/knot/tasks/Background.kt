package com.example.knot.tasks

import android.os.Handler
import android.os.Looper
import java.util.concurrent.Executors

/**
 * Minimal background execution replacing the deprecated AsyncTask classes
 * (Insert/Update/Delete/BindViewHolder/FillEditScreen tasks). Database work
 * runs on a single background thread; results are delivered on the main
 * thread.
 */
object Background {

    private val executor = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler(Looper.getMainLooper())

    fun run(block: () -> Unit) {
        executor.execute(block)
    }

    fun <T> run(block: () -> T, onDone: (T) -> Unit) {
        executor.execute {
            val result = block()
            mainHandler.post { onDone(result) }
        }
    }
}
