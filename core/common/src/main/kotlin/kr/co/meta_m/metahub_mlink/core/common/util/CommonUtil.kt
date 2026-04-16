package kr.co.meta_m.metahub_mlink.core.common.util

import kr.co.meta_m.metahub_mlink.core.common.Constants.NOT_AVAILABLE
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

private val inFormat = DateTimeFormatter.ofPattern("yyyyMMddHHmmss")

private val outFormat = DateTimeFormatter.ofPattern("yyyy.MM.dd HH:mm")

fun formatTimestamp(stamp: String): String =
    runCatching { LocalDateTime.parse(stamp, inFormat).format(outFormat) }.getOrElse { NOT_AVAILABLE }