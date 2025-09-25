package com.toggl.komposable.sample.todos.profile

import android.util.Log
import com.toggl.komposable.architecture.Effect
import com.toggl.komposable.architecture.ReduceResult
import com.toggl.komposable.architecture.Reducer

class ProfileReducer(

):  Reducer<ProfileState, ProfileAction> {
    override fun reduce(
        state: ProfileState,
        action: ProfileAction,
    ): ReduceResult<ProfileState, ProfileAction> =  when (action) {
        ProfileAction.LoadProfile -> {
            Log.d("ProfileReducer", "LoadProfile")
            ReduceResult(
                state.copy(isLoading = true, error = null),
                Effect.none() // 具体 effect 由全局 reducer 触发
            )
        }
        is ProfileAction.ProfileLoaded ->{
            Log.d("ProfileAllReducer", "ProfileLoaded")
            ReduceResult(
                state.copy(isLoading = false, user = action.user),
                Effect.none()
            )
        }

        is ProfileAction.Error -> {
            Log.d("ProfileAllReducer", "Error")
            ReduceResult(
                state.copy(isLoading = false, error = action.message),
                Effect.none()
            )
        }
    }
}