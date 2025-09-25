package com.toggl.komposable.sample.todos

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import com.toggl.komposable.extensions.createStore
import com.toggl.komposable.sample.todos.profile.AppAction
import com.toggl.komposable.sample.todos.profile.AppState
import com.toggl.komposable.sample.todos.profile.ProfileAllReducer
import com.toggl.komposable.sample.todos.ui.theme.TodosTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class TodosActivity : ComponentActivity() {

    val profileStore = createStore(
        initialState = AppState(),
        reducer = ProfileAllReducer(),
        storeScopeProvider = storeScopeProvider,
        dispatcherProvider = dispatcherProvider,
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TodosTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    TodosApp()
                }
            }
        }

       lifecycleScope.launch {
           // 订阅 state 变化
           val job = launch {
               profileStore.state.collect { println("State: $it") }
           }

            // 触发 Init，AuthToken -> LoadProfile 依赖 + SaveTheme 并行
           profileStore.send(AppAction.Init)

           delay(2000) // 等待所有 Effect 执行完成
           job.cancel()
       }
    }
}
