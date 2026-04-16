package kr.co.meta_m.metahub_mlink.core.network.interceptor

import okhttp3.Interceptor
import okhttp3.MultipartBody
import okhttp3.Request
import okhttp3.Response
import okio.Buffer
import timber.log.Timber
import java.io.IOException

internal class MultipartLoggingInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        
        if (request.body is MultipartBody) {
            logMultipartRequest(request)
        }
        
        return chain.proceed(request)
    }
    
    private fun logMultipartRequest(request: Request) {
        val body = request.body as? MultipartBody ?: return
        
        val logBuilder = StringBuilder()
        logBuilder.appendLine("┌────── Multipart Request ──────")
        logBuilder.appendLine("URL: ${request.url}")
        logBuilder.appendLine("Method: ${request.method}")
        
        // Headers
        logBuilder.appendLine("Headers:")
        request.headers.forEach { header ->
            logBuilder.appendLine("  ${header.first}: ${header.second}")
        }
        
        logBuilder.appendLine("Parts:")
        
        // 필드명별로 그룹화하여 배열 형태 확인 가능하도록
        val partsByFieldName = mutableMapOf<String, MutableList<Pair<Int, MultipartBody.Part>>>()
        
        body.parts.forEachIndexed { index, part ->
            val headers = part.headers
            val contentDisposition = headers?.get("Content-Disposition")
            
            // 필드명 추출
            val fieldName = contentDisposition?.let { disposition ->
                Regex("name=\"([^\"]+)\"").find(disposition)?.groupValues?.get(1)
            } ?: "unknown"
            
            partsByFieldName.getOrPut(fieldName) { mutableListOf() }.add(index to part)
        }
        
        // 필드명별로 로깅 (같은 필드명이 여러 개면 배열로 표시)
        partsByFieldName.forEach { (fieldName, parts) ->
            if (parts.size > 1) {
                logBuilder.appendLine("  [$fieldName] (Array - ${parts.size} items):")
            } else {
                logBuilder.appendLine("  [$fieldName]:")
            }
            
            parts.forEach { (index, part) ->
                val headers = part.headers
                val contentDisposition = headers?.get("Content-Disposition")
                val contentType = headers?.get("Content-Type")
                
                if (parts.size > 1) {
                    logBuilder.appendLine("    [Item ${index + 1}/${parts.size}]")
                }
                
                // 파일명 추출 (예: filename="record.m4a")
                val fileName = contentDisposition?.let { disposition ->
                    Regex("filename=\"([^\"]+)\"").find(disposition)?.groupValues?.get(1)
                }
                
                if (fileName != null) {
                    // 파일인 경우
                    logBuilder.appendLine("      File Name: $fileName")
                    contentType?.let {
                        logBuilder.appendLine("      Content-Type: $it")
                    }
                    try {
                        val bodySize = part.body.contentLength()
                        if (bodySize > 0) {
                            logBuilder.appendLine("      Size: ${formatSize(bodySize)}")
                        }
                    } catch (e: IOException) {
                        logBuilder.appendLine("      Size: unknown")
                    }
                    
                    // 파일 바이너리 데이터 읽기
                    try {
                        val buffer = Buffer()
                        part.body.writeTo(buffer)
                        val bytes = buffer.readByteArray()
                        val hexString = bytes.joinToString(" ") { "%02X".format(it) }
                        // 처음 512바이트만 표시 (너무 길면 잘림)
                        val preview = if (hexString.length > 512) {
                            hexString.take(512) + "... (truncated)"
                        } else {
                            hexString
                        }
                        logBuilder.appendLine("      Value: $preview")
                    } catch (e: Exception) {
                        logBuilder.appendLine("      Value: (읽기 실패: ${e.message})")
                    }
                } else {
                    // 텍스트 파라미터인 경우 - 실제 값 표시
                    contentType?.let {
                        logBuilder.appendLine("      Content-Type: $it")
                    }
                    try {
                        val bodySize = part.body.contentLength()
                        if (bodySize > 0) {
                            logBuilder.appendLine("      Size: ${formatSize(bodySize)}")
                        }
                    } catch (e: IOException) {
                        // 크기 확인 실패 시 무시
                    }
                    
                    // 텍스트 파라미터의 실제 값 읽기
                    try {
                        val buffer = Buffer()
                        part.body.writeTo(buffer)
                        val content = buffer.readUtf8()
                        logBuilder.appendLine("      Value: $content")
                    } catch (e: Exception) {
                        logBuilder.appendLine("      Value: (읽기 실패: ${e.message})")
                    }
                }
                
                logBuilder.appendLine()
            }
        }
        
        logBuilder.appendLine("└────────────────────────────────")
        
        Timber.tag("OkHttp").d(logBuilder.toString())
    }
    
    private fun formatSize(bytes: Long): String {
        return when {
            bytes < 1024 -> "$bytes B"
            bytes < 1024 * 1024 -> "${bytes / 1024} KB"
            else -> "${bytes / (1024 * 1024)} MB"
        }
    }
}

