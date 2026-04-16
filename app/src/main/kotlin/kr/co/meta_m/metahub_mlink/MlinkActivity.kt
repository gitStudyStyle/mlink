package kr.co.meta_m.metahub_mlink

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.runBlocking
import kr.co.meta_m.metahub_mlink.core.data.repository.LoginRepository
import kr.co.meta_m.metahub_mlink.core.network.retry.NetworkMonitor
import kr.co.meta_m.metahub_mlink.core.ui.navigation.NavigationRoutes
import timber.log.Timber
import javax.inject.Inject

@AndroidEntryPoint
class MlinkActivity : ComponentActivity() {
    @Inject
    lateinit var loginRepository: LoginRepository
    
    @Inject
    lateinit var networkMonitor: NetworkMonitor
    
    private val mainRouteEvents = MutableSharedFlow<String>(extraBufferCapacity = 1)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle =
                SystemBarStyle.light(
                    Color.Transparent.toArgb(),
                    Color.Transparent.toArgb()
                ),
            navigationBarStyle =
                SystemBarStyle.light(
                    Color.Transparent.toArgb(),
                    Color.Transparent.toArgb()
                )
        )

        val initialRoute = intent?.getStringExtra(NavigationRoutes.EXTRA_MAIN_ROUTE)
        setContent {
            MlinkApp(
                finishActivity = { finishActivity() },
                initialMainRoute = initialRoute,
                mainRouteEvents = mainRouteEvents.asSharedFlow(),
                networkMonitor = networkMonitor
            )
        }
    }

    private fun finishActivity() {
        // FGS 중지 (onDestroy에서 서버에 mobileLoginYn="N" 전송됨)
        try {
            stopService(Intent(this, AppKillDetectService::class.java))
        } catch (e: Exception) {
            Timber.e(e, "Failed to stop AppKillDetectService")
        }
        
        try {
            runBlocking {
                val loginYn = loginRepository.getMobileLoginYn().first()
                if (loginYn == "Y") {
                    loginRepository.saveMobileLoginYn("N", shouldCallApi = true)
                    Timber.d("mobileLoginYn set to 'N' - app finished by user")
                }
            }
        } catch (e: Exception) {
            Timber.e(e, "Failed to save mobileLoginYn on finish")
        }
        
        finish()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        val route = intent.getStringExtra(NavigationRoutes.EXTRA_MAIN_ROUTE)
        if (!route.isNullOrEmpty()) {
            mainRouteEvents.tryEmit(route)
            intent.removeExtra(NavigationRoutes.EXTRA_MAIN_ROUTE)
        }
    }

    override fun onResume() {
        super.onResume()
        intent?.getStringExtra(NavigationRoutes.EXTRA_MAIN_ROUTE)?.let {
            mainRouteEvents.tryEmit(it)
            intent.removeExtra(NavigationRoutes.EXTRA_MAIN_ROUTE)
        }
    }
}