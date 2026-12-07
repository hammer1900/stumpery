package io.github.hammer1900.unhook

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.graphics.toArgb
import io.github.hammer1900.unhook.record.EventLogFile
import io.github.hammer1900.unhook.record.RecordRepository
import io.github.hammer1900.unhook.ui.UnhookApp
import io.github.hammer1900.unhook.ui.theme.DarkPalette
import java.io.File

class MainActivity : ComponentActivity() {
    private val refreshSignal = mutableIntStateOf(0)

    private val repository by lazy {
        RecordRepository(EventLogFile(File(filesDir, "events.jsonl")))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val scrim = DarkPalette.background.toArgb()
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(scrim),
            navigationBarStyle = SystemBarStyle.dark(scrim),
        )
        setContent {
            UnhookApp(repository = repository, refreshSignal = refreshSignal.intValue)
        }
    }

    override fun onResume() {
        super.onResume()
        refreshSignal.intValue++
    }
}
