package info.dourok.voicebot

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import android.content.res.Resources
import android.net.ConnectivityManager
import androidx.core.content.edit
import dagger.Module
import dagger.Provides
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityComponent
import dagger.hilt.components.SingletonComponent
import info.dourok.voicebot.data.model.DeviceInfo
import info.dourok.voicebot.data.model.DummyDataGenerator
import info.dourok.voicebot.data.model.fromJsonToDeviceInfo
import info.dourok.voicebot.data.model.toJson
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import javax.inject.Qualifier
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Singleton
    fun provideSharedPreferences(application: Application): SharedPreferences {
        return application.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
    }

    @Provides
    @Singleton
    fun provideApplicationContext(application: Application): Context {
        return application.applicationContext
    }

    @Provides
    @Singleton
    fun provideResources(application: Application): Resources {
        return application.resources
    }

    @Provides
    @Singleton
    fun provideConnectivityManager(application: Application): ConnectivityManager {
        return application.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    }

    @Provides
    @Singleton
    fun provideDeviceInfo(sp: SharedPreferences): DeviceInfo {
        // Xiaozhi nhận diện loa theo MAC thật và chủ loa đã kích hoạt MAC đó trước đây
        // (qua app cũ), nên phải dùng MAC Wi-Fi thật của loa, không dùng MAC ngẫu nhiên.
        val realMac = if (sp.getString("mac_mode", "real") == "random") null else realWifiMac()
        val stored = sp.getString("device_id", null)?.let { fromJsonToDeviceInfo(it) }
        val base = stored ?: DummyDataGenerator.generate()
        val deviceInfo = if (realMac != null && base.mac_address != realMac) {
            base.copy(mac_address = realMac)
        } else {
            base
        }
        if (stored == null || deviceInfo != stored) {
            sp.edit { putString("device_id", deviceInfo.toJson()) }
        }
        return deviceInfo
    }

    private fun realWifiMac(): String? {
        return try {
            val interfaces = java.net.NetworkInterface.getNetworkInterfaces()
            while (interfaces.hasMoreElements()) {
                val ni = interfaces.nextElement()
                if (ni.name != "wlan0") continue
                val bytes = ni.hardwareAddress ?: continue
                if (bytes.size != 6) continue
                val mac = bytes.joinToString(":") { String.format("%02x", it) }
                if (mac != "02:00:00:00:00:00") return mac
            }
            null
        } catch (e: Exception) {
            null
        }
    }

    @Provides
    @Singleton
    @ApplicationScope
    fun provideCoroutineScope(
        @DefaultDispatcher defaultDispatcher: CoroutineDispatcher
    ): CoroutineScope = CoroutineScope(SupervisorJob() + defaultDispatcher)

    @DefaultDispatcher
    @Provides
    fun providesDefaultDispatcher(): CoroutineDispatcher = Dispatchers.Default

}

@Module
@InstallIn(SingletonComponent::class)
object NavigationModule {
    @Provides
    @Singleton
    @NavigationEvents
    fun provideNavigationEvents(): MutableSharedFlow<String> {
        return MutableSharedFlow(extraBufferCapacity = 1)
    }
}

@EntryPoint
@InstallIn(ActivityComponent::class)
interface NavigationEntryPoint {
    @NavigationEvents
    fun getNavigationEvents(): MutableSharedFlow<String>
}

@Retention(AnnotationRetention.RUNTIME)
@Qualifier
annotation class NavigationEvents


@Retention(AnnotationRetention.RUNTIME)
@Qualifier
annotation class ApplicationScope

@Retention(AnnotationRetention.RUNTIME)
@Qualifier
annotation class DefaultDispatcher