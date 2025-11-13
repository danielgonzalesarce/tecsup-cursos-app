package com.tecsup.evaluacion06gonzales.data.local

import android.content.Context
import fi.iki.elonen.NanoHTTPD
import java.io.IOException
import java.io.InputStream

/**
 * Servidor HTTP local que sirve el archivo JSON desde assets
 */
class LocalApiServer(private val context: Context, port: Int = 8080) : NanoHTTPD(port) {
    
    companion object {
        private const val JSON_FILE = "cursos.json"
        private var serverInstance: LocalApiServer? = null
        
        fun startServer(context: Context): LocalApiServer {
            if (serverInstance == null || !serverInstance!!.isAlive) {
                serverInstance = LocalApiServer(context)
                try {
                    // Iniciar servidor en un hilo separado para no bloquear el hilo principal
                    serverInstance!!.start(NanoHTTPD.SOCKET_READ_TIMEOUT, false)
                } catch (e: IOException) {
                    e.printStackTrace()
                    throw RuntimeException("Error al iniciar servidor local", e)
                }
            }
            return serverInstance!!
        }
        
        fun stopServer() {
            serverInstance?.stop()
            serverInstance = null
        }
        
        fun getBaseUrl(): String {
            return "http://127.0.0.1:8080/"
        }
        
        fun isServerRunning(): Boolean {
            return serverInstance?.isAlive == true
        }
    }
    
    override fun serve(session: IHTTPSession): Response {
        val uri = session.uri
        
        return when {
            uri == "/cursos" || uri == "/cursos/" -> {
                serveJsonFile()
            }
            else -> {
                newFixedLengthResponse(
                    Response.Status.NOT_FOUND,
                    MIME_PLAINTEXT,
                    "Not Found"
                )
            }
        }
    }
    
    private fun serveJsonFile(): Response {
        return try {
            val inputStream: InputStream = context.assets.open(JSON_FILE)
            val jsonContent = inputStream.bufferedReader().use { it.readText() }
            inputStream.close()
            
            newFixedLengthResponse(
                Response.Status.OK,
                "application/json",
                jsonContent
            ).apply {
                addHeader("Access-Control-Allow-Origin", "*")
                addHeader("Access-Control-Allow-Methods", "GET, POST, OPTIONS")
                addHeader("Access-Control-Allow-Headers", "Content-Type")
            }
        } catch (e: IOException) {
            e.printStackTrace()
            newFixedLengthResponse(
                Response.Status.INTERNAL_ERROR,
                MIME_PLAINTEXT,
                "Error reading JSON file: ${e.message}"
            )
        }
    }
}

