package kr.co.meta_m.metahub_mlink.core.network.util

import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody

fun String.toPlain(): RequestBody = this.toRequestBody("text/plain".toMediaType())