package cn.hgz.gongshi

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import cn.hgz.gongshi.ui.AppRoot

class MainActivity : ComponentActivity() {
    private val vm: AppViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val route = intent?.getStringExtra("route")
        if (!route.isNullOrEmpty()) {
            intent?.removeExtra("route")
            vm.handleRoute(route)
        }
        setContent {
            AppRoot(vm)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val route = intent.getStringExtra("route")
        if (!route.isNullOrEmpty()) {
            intent.removeExtra("route")
            vm.handleRoute(route)
        }
    }

    override fun onResume() {
        super.onResume()
        vm.onAppResume()
    }
}
