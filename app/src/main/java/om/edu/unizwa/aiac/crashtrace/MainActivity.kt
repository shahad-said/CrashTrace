package om.edu.unizwa.aiac.crashtrace

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.chaquo.python.Python
import com.chaquo.python.android.AndroidPlatform
import om.edu.unizwa.aiac.crashtrace.ui.MainViewModel
import om.edu.unizwa.aiac.crashtrace.ui.navigation.CrashTraceNavHost
import om.edu.unizwa.aiac.crashtrace.ui.theme.CrashTraceTheme

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!Python.isStarted()) {
            Python.start(AndroidPlatform(this))
        }
        enableEdgeToEdge()
        setContent {
            CrashTraceTheme {
                CrashTraceNavHost(viewModel = viewModel)
            }
        }
    }
}