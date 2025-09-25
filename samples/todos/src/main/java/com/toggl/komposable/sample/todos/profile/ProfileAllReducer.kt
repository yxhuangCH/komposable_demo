package com.toggl.komposable.sample.todos.profile

import android.util.Log
import com.toggl.komposable.architecture.Effect
import com.toggl.komposable.architecture.ReduceResult
import com.toggl.komposable.architecture.Reducer
import com.toggl.komposable.extensions.map
import com.toggl.komposable.extensions.merge
import com.toggl.komposable.sample.todos.profile.AppAction.AuthTokenLoadedVal
import com.toggl.komposable.sample.todos.profile.AppAction.Profile
import com.toggl.komposable.sample.todos.profile.AppAction.Settings
import com.toggl.komposable.sample.todos.profile.ProfileAction.Error
import com.toggl.komposable.sample.todos.profile.ProfileAction.ProfileLoaded
import com.toggl.komposable.sample.todos.profile.SettingsAction.ThemeSaved
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flatMapConcat
import kotlinx.coroutines.flow.flow

class ProfileAllReducer(
    private val profileReducer: Reducer<ProfileState, ProfileAction> = ProfileReducer(),
    private val settingsReducer: Reducer<SettingsState, SettingsAction> = SettingsReducer(),
) : Reducer<AppState, AppAction> {
    override fun reduce(
        state: AppState,
        action: AppAction,
    ): ReduceResult<AppState, AppAction> =  when (action) {
        is AppAction.Init -> {
            Log.d("ProfileAllReducer", "Init")
            // ⭐ AuthTokenEffect
            val authTokenEffect: Effect<AppAction> = Effect {
                flow {
                    val token = FakeApi.getAuthToken()
                    Log.d("ProfileAllReducer", "authTokenEffect got token: $token")
                    emit(AuthTokenLoadedVal(token))// reset action
                }
            }

            // ⭐ LoadProfileEffect 依赖 token
            val loadProfileEffect: (String) -> Effect<AppAction> = { token ->
                Effect {
                    flow {
                        try {
                            val user = FakeApi.getProfile(token)
                            Log.d("ProfileAllReducer", "loadProfileEffect got user: $user")
                            emit(Profile(ProfileLoaded(user)))
                        } catch (e: Exception) {
                            emit(Profile(Error(e.message ?: "Unknown")))
                        }
                    }
                }
            }

            // ⭐ SaveThemeEffect 可以并行
            val saveThemeEffect: Effect<AppAction> = Effect {
                flow {
                    delay(400)
                    Log.d("ProfileAllReducer", "saveThemeEffect")
                    emit(Settings(ThemeSaved("Dark")))
                }
            }

            // 使用 merge + flatMap + map 实现依赖与并行
            val combinedEffect: Effect<AppAction> = Effect.merge(
                saveThemeEffect,
                authTokenEffect.flatMap { action ->
                    Log.d("ProfileAllReducer", "authTokenEffect got action: $action")
                    if (action is AppAction.AuthTokenLoadedVal) {
                        // reset state
                        loadProfileEffect(action.token)
                    } else {
                        Effect.none()
                    }
                }
            )
            ReduceResult(state, combinedEffect)
        }

        is AppAction.AuthTokenLoadedVal -> {
            Log.d("ProfileAllReducer", "AuthTokenLoadedVal")
            ReduceResult(state.copy(authToken = action.token), Effect.none())
        }

        is AppAction.Profile -> {
            val (profile, effect) = profileReducer.reduce(state.profile, action.action)
            Log.d("ProfileAllReducer", "Profile action: ${action.action}  state: $state -> $profile")
            ReduceResult(state.copy(profile = profile), effect.map { Profile(it) })
        }

        is AppAction.Settings -> {
            val (newSettings, effect) = settingsReducer.reduce(state.settings, action.action)
            Log.d("ProfileAllReducer", "Settings action: ${action.action}  state: $state -> $newSettings")
            ReduceResult(state.copy(settings = newSettings), effect.map { Settings(it) })
        }

        AppAction.AuthTokenLoaded -> {
            Log.d("ProfileAllReducer", "AuthTokenLoaded")
            ReduceResult(state, Effect.none())
        }
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
fun <A, B> Effect<A>.flatMap(transform: (A) -> Effect<B>): Effect<B> =
    Effect {
        this.run().flatMapConcat { action ->
            Log.d("ProfileAllReducer", "Effect flatMap action: $action")
            transform(action).run()
        }
    }