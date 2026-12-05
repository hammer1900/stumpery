package io.github.hammer1900.stumpery

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.mutableIntStateOf
import io.github.hammer1900.stumpery.record.EventLogFile
import io.github.hammer1900.stumpery.record.RecordRepository
import io.github.hammer1900.stumpery.ui.StumperyApp
import java.io.File

class MainActivity : ComponentActivity() {
    private val refreshSignal = mutableIntStateOf(0)

    private val repository by lazy {
        RecordRepository(EventLogFile(File(filesDir, "events.jsonl")))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            StumperyApp(repository = repository, refreshSignal = refreshSignal.intValue)
        }
    }

    override fun onResume() {
        super.onResume()
        refreshSignal.intValue++
    }
}
