package com.shahacademy.app.utils

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

fun <T> Flow<Resource<T>>.collectResource(
    scope: CoroutineScope,
    onLoading: () -> Unit = {},
    onSuccess: (T) -> Unit = {},
    onError: (String, Int?) -> Unit = { _, _ -> }
) {
    scope.launch {
        collect { res ->
            when (res) {
                is Resource.Loading -> onLoading()
                is Resource.Success -> onSuccess(res.data)
                is Resource.Error -> onError(res.message, res.code)
            }
        }
    }
}
