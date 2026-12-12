package com.marriott.mrt.core.extensions

import android.content.SharedPreferences
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged

fun <T> SharedPreferences.observe(key: String, invoker: () -> T): Flow<T> = callbackFlow {
    trySend(invoker())

    val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, changedKey ->
        if (changedKey == key) {
            trySend(invoker())
        }
    }

    registerOnSharedPreferenceChangeListener(listener)

    awaitClose {
        unregisterOnSharedPreferenceChangeListener(listener)
    }
}.distinctUntilChanged()

fun SharedPreferences.getIntFlow(key: String, defaultValue: Int) =
    observe(
        key = key,
        invoker = {
            getInt(key, defaultValue)
        }
    )
