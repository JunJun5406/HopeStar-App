package com.xingwang.companion.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/**
 * 战绩图库：从 PC 端 RunCard 插件（局域网 HTTP 服务）拉取 PNG，
 * 落到 App 私有目录，离线也能翻。
 */
class RunCardRepository(context: Context) {

    private val dir = File(context.filesDir, "runcards").apply { if (!exists()) mkdirs() }

    data class CardEntry(
        val name: String,
        val title: String,
        val time: Long,
        val file: File,
    )

    fun localEntries(): List<CardEntry> {
        val files = dir.listFiles { f -> f.isFile && f.name.endsWith(".png", ignoreCase = true) } ?: emptyArray()
        return files.sortedByDescending { it.lastModified() }.map {
            CardEntry(it.name, it.nameWithoutExtension, it.lastModified(), it)
        }
    }

    /** 拉取列表并按名字增量下载新图；已经存在的文件不重复下载。 */
    suspend fun sync(baseUrl: String): Result<List<CardEntry>> = withContext(Dispatchers.IO) {
        runCatching {
            val base = baseUrl.trim().trimEnd('/')
            if (base.isEmpty()) error("还没填 PC 地址")
            val payload = httpText("$base/api/runcards")
            val root = JSONObject(payload)
            val items: JSONArray = root.optJSONArray("items") ?: JSONArray()
            for (i in 0 until items.length()) {
                val item = items.optJSONObject(i) ?: continue
                val name = item.optString("name")
                if (name.isBlank() || !name.endsWith(".png", ignoreCase = true)) continue
                val target = File(dir, name)
                if (target.exists() && target.length() > 0) continue
                val url = "$base/runcards/" + URLEncoder.encode(name, "UTF-8")
                val bytes = httpBytes(url) ?: continue
                if (bytes.isNotEmpty()) target.writeBytes(bytes)
            }
            localEntries()
        }
    }

    private fun httpText(url: String): String {
        val conn = open(url)
        try {
            val code = conn.responseCode
            if (code !in 200..299) error("HTTP $code")
            return conn.inputStream.bufferedReader().use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }

    private fun httpBytes(url: String): ByteArray? {
        val conn = open(url)
        return try {
            val code = conn.responseCode
            if (code !in 200..299) null else conn.inputStream.use { it.readBytes() }
        } finally {
            conn.disconnect()
        }
    }

    private fun open(url: String): HttpURLConnection {
        val conn = URL(url).openConnection() as HttpURLConnection
        conn.connectTimeout = 4000
        conn.readTimeout = 15000
        conn.requestMethod = "GET"
        conn.setRequestProperty("Accept", "*/*")
        return conn
    }
}
