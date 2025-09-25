package com.toggl.komposable.sample.todos.profile

import android.util.Log
import com.toggl.komposable.extensions.createStore
import com.toggl.komposable.sample.todos.dispatcherProvider
import com.toggl.komposable.sample.todos.storeScopeProvider
import com.toggl.komposable.utils.debugChanges
import com.toggl.komposable.utils.simplePrinter
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

// ---------- 数据模型 ----------
data class User(val id: Int, val name: String)

// ---------- Profile 模块 ----------
data class ProfileState(
    val isLoading: Boolean = false,
    val user: User? = null,
    val error: String? = null,
)

sealed class ProfileAction {
    object LoadProfile : ProfileAction()
    data class ProfileLoaded(val user: User) : ProfileAction()
    data class Error(val message: String) : ProfileAction()
}

// ---------- Settings 模块 ----------
data class SettingsState(
    val theme: String = "Light",
    val saving: Boolean = false,
)

sealed class SettingsAction {
    data class ChangeTheme(val theme: String) : SettingsAction()
    data class ThemeSaved(val theme: String) : SettingsAction()
}

// ---------- App 全局 ----------
data class AppState(
    val profile: ProfileState = ProfileState(),
    val settings: SettingsState = SettingsState(),
    val loggedIn: Boolean = true,
    val authToken: String? = null
)

sealed class AppAction {
    object Init : AppAction()
    object AuthTokenLoaded : AppAction()
    data class AuthTokenLoadedVal(val token: String) : AppAction()
    data class Profile(val action: ProfileAction) : AppAction()
    data class Settings(val action: SettingsAction) : AppAction()
}

// ---------- 模拟 API ----------
object FakeApi {
    suspend fun getAuthToken(): String {
        delay(300)
        return "token_123"
    }

    suspend fun getProfile(token: String): User {
        delay(500)
        return User(1, "Alice")
    }
}

// ---------- 演示 ----------
fun main() = runBlocking {
    val profileStore = createStore(
        initialState = AppState(),
        reducer = ProfileAllReducer().debugChanges(
            logger = { Log.d("debug", it) },
            printer = simplePrinter("ProfileAllReducer"),
        ),
        storeScopeProvider = storeScopeProvider,
        dispatcherProvider = dispatcherProvider,
    )

    // 订阅 state 变化
    val job = launch {
        profileStore.state.collect {
            println("State: $it")
        }
    }

    // 触发 Init，AuthToken -> LoadProfile 依赖 + SaveTheme 并行
    profileStore.send(AppAction.Init)

    delay(2000) // 等待所有 Effect 执行完成
    job.cancel()
}
