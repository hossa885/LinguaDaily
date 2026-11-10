package language.learning

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import android.content.Intent
import language.learning.notify.Reminders
import language.learning.ui.AppRoot
import language.learning.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    private val vm: LessonViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        Reminders.scheduleAll(this)
        setContent {
            MyApplicationTheme { AppRoot(vm) }
        }
    }

    override fun onStart() {
        super.onStart()
        vm.refresh() // a notification may have advanced the lesson while we were in the background
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        vm.refresh()
    }
}
