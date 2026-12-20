package app.carhub

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import app.carhub.data.SettingsRepo
import app.carhub.ui.CarHubApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repo = SettingsRepo(applicationContext)
        setContent { CarHubApp(repo) }
    }
}
