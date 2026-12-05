package gay.`object`.hexdebug.adapter.proxy

import dev.architectury.event.events.client.ClientPlayerEvent
import gay.`object`.hexdebug.HexDebug
import gay.`object`.hexdebug.config.HexDebugClientConfig
import gay.`object`.hexdebug.items.DebuggerItem
import gay.`object`.hexdebug.items.EvaluatorItem
import gay.`object`.hexdebug.networking.msg.MsgDebugAdapterProxy
import net.minecraft.client.Minecraft
import net.minecraft.world.InteractionResult
import org.eclipse.lsp4j.jsonrpc.JsonRpcException
import org.eclipse.lsp4j.jsonrpc.json.ConcurrentMessageProcessor
import org.eclipse.lsp4j.jsonrpc.json.StreamMessageConsumer
import org.eclipse.lsp4j.jsonrpc.json.StreamMessageProducer
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.net.InetSocketAddress
import java.net.ServerSocket
import java.net.Socket
import java.nio.charset.StandardCharsets
import kotlin.concurrent.thread

data class DebugProxyClient(val input: InputStream, val output: OutputStream) {
    private constructor(socket: Socket) : this(
        socket.getInputStream(),
        socket.getOutputStream(),
    )

    private val proxyProducer = DebugProxyClientProducer(input)
    private val proxyConsumer = DebugProxyClientConsumer(output)

    // no need to pass consumer here, we're not using the consume(Message) method on this side
    private val processor = ConcurrentMessageProcessor(proxyProducer, null)

    fun consume(content: String) = proxyConsumer.consume(content)

    companion object {
        @Volatile
        var instance: DebugProxyClient? = null
            private set

        private val enabled get() = HexDebugClientConfig.config.openDebugPort
        private val port get() = HexDebugClientConfig.config.debugPort

        private val socketLock = Any()
        private var listener: ServerSocket? = null
        private var connectedSocket: Socket? = null

        fun init() {
            HexDebugClientConfig.holder.registerSaveListener { _, _ ->
                reload()
                InteractionResult.PASS
            }
            ClientPlayerEvent.CLIENT_PLAYER_JOIN.register {
                DebuggerItem.debugStates.clear()
                EvaluatorItem.evalStates.clear()
                start()
            }
            ClientPlayerEvent.CLIENT_PLAYER_RESPAWN.register { _, _ ->
                DebuggerItem.debugStates.clear()
                EvaluatorItem.evalStates.clear()
            }
            ClientPlayerEvent.CLIENT_PLAYER_QUIT.register {
                stop()
            }
        }

        private fun start() = synchronized(socketLock) {
            if (!enabled || listener != null) return@synchronized
            val server = ServerSocket()
            try {
                server.reuseAddress = true
                server.bind(InetSocketAddress(port))
            } catch (e: IOException) {
                server.close()
                HexDebug.LOGGER.error("Failed to open local proxy server!", e)
                return@synchronized
            }

            listener = server
            HexDebug.LOGGER.info("Listening for debug client on port {}...", port)
            thread(name = "DebugAdapterProxyClient", isDaemon = true) { acceptClients(server) }
        }

        private fun reload() {
            stop()
            if (Minecraft.getInstance().player != null) start()
        }

        private fun stop() = synchronized(socketLock) {
            val server = listener ?: return@synchronized
            listener = null
            instance = null
            val client = connectedSocket
            connectedSocket = null
            // Closing both sockets releases a blocked accept or read without blocking the game thread.
            server.close()
            client?.close()
        }

        private fun acceptClients(server: ServerSocket) {
            try {
                while (!server.isClosed) {
                    server.accept().use { socket ->
                        val client = synchronized(socketLock) {
                            if (listener !== server) return
                            DebugProxyClient(socket).also {
                                connectedSocket = socket
                                instance = it
                            }
                        }
                        HexDebug.LOGGER.debug("Debug client connected!")
                        try {
                            client.processor.run()
                        } finally {
                            synchronized(socketLock) {
                                if (connectedSocket === socket) {
                                    connectedSocket = null
                                    instance = null
                                }
                            }
                        }
                    }
                }
            } catch (e: IOException) {
                if (!server.isClosed) HexDebug.LOGGER.error("Debug proxy socket failed", e)
            } finally {
                synchronized(socketLock) {
                    if (listener === server) listener = null
                    server.close()
                }
            }
        }
    }
}

class DebugProxyClientProducer(input: InputStream) : StreamMessageProducer(input, null) {
    override fun handleMessage(input: InputStream, headers: Headers): Boolean {
        try {
            val contentLength = headers.contentLength
            val buffer = ByteArray(contentLength)
            var bytesRead = 0

            while (bytesRead < contentLength) {
                val readResult = input.read(buffer, bytesRead, contentLength - bytesRead)
                if (readResult == -1) return false
                bytesRead += readResult
            }

            // instead of parsing the message here, just forward it to the server
            val content = String(buffer, charset(headers.charset))
            MsgDebugAdapterProxy(content).sendToServer()
        } catch (exception: Exception) {
            // UnsupportedEncodingException can be thrown by String constructor
            // JsonParseException can be thrown by jsonHandler
            // We also catch arbitrary exceptions that are thrown by message consumers in order to keep this thread alive
            fireError(exception)
        }
        return true
    }
}

class DebugProxyClientConsumer(output: OutputStream) : StreamMessageConsumer(output, null) {
    private val encoding = StandardCharsets.UTF_8.name()
    private val outputLock = Any()

    fun consume(content: String) {
        try {
            val contentBytes = content.toByteArray(charset(encoding))
            val contentLength = contentBytes.size

            val header = getHeader(contentLength)
            val headerBytes = header.toByteArray(StandardCharsets.US_ASCII)

            synchronized(outputLock) {
                output.write(headerBytes)
                output.write(contentBytes)
                output.flush()
            }
        } catch (exception: IOException) {
            throw JsonRpcException(exception)
        }
    }
}
