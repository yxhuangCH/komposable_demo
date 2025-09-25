package com.toggl.komposable.sample.todos.profile

import com.toggl.komposable.architecture.Effect
import com.toggl.komposable.architecture.ReduceResult
import com.toggl.komposable.architecture.Reducer
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flow

class SettingsReducer() : Reducer<SettingsState, SettingsAction> {
    override fun reduce(
        state: SettingsState,
        action: SettingsAction,
    ): ReduceResult<SettingsState, SettingsAction> = when (action) {
        is SettingsAction.ChangeTheme -> ReduceResult(
            state.copy(saving = true),
            Effect {
                flow {
                    delay(300)
                    emit(SettingsAction.ThemeSaved(action.theme))
                }
            },
        )

        is SettingsAction.ThemeSaved -> ReduceResult(
            state.copy(theme = action.theme, saving = false),
            Effect.none(),
        )
    }
}