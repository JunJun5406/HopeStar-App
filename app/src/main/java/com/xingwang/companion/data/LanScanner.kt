package com.xingwang.companion.data

import android.content.Context
import android.net.ConnectivityManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import java.net.Inet4Address
import java.net.InetSocketAddress
import java.net.Socket

/** 同一个 Wi-Fi 下扫 /24 网段，找出开着 RunCard 服务的电脑。 */
object LanScanner {

    fun localPrefix(context: Context): String? {
        return try {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            val props = cm.getLinkProperties(cm.activeNetwork) ?: return null
            val address = props.linkAddresses
                .map { it.address }
                .firstOrNull { it is Inet4Address && !it.isLoopbackAddress }
                ?: return null
            val host = address.hostAddress ?: return null
            host.substringBeforeLast('.', "")
        } catch (e: Exception) {
            null
        }
    }

    suspend fun scan(context: Context, port: Int): List<String> = withContext(Dispatchers.IO) {
        val prefix = localPrefix(context) ?: return@withContext emptyList()
        coroutineScope {
            (1..254).map { i ->
                async {
                    val host = "$prefix.$i"
                    if (probe(host, port)) host else null
                }
            }.awaitAll().filterNotNull()
        }
    }

    private fun probe(host: String, port: Int): Boolean {
        return try {
            Socket().use { socket ->
                socket.connect(InetSocketAddress(host, port), 250)
            }
            true
        } catch (e: Exception) {
            false
        }
    }
}
