package kr.co.meta_m.metahub_mlink.core.data.util

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

internal suspend fun <T> Flow<T>.firstOrNullSafe(): T? = runCatching { first() }.getOrNull()

internal suspend fun Flow<String>.firstOrEmpty(): String = runCatching { first() }.getOrDefault("")