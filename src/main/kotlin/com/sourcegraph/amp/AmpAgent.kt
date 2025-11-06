package com.sourcegraph.amp

import com.intellij.openapi.diagnostic.Logger
import java.io.BufferedReader
import java.io.BufferedWriter
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.util.concurrent.CompletableFuture

class AmpAgent(private val process: Process) {
    private val logger = Logger.getInstance(AmpAgent::class.java)
    private val writer = BufferedWriter(OutputStreamWriter(process.outputStream))
    private val reader = BufferedReader(InputStreamReader(process.inputStream))
    
    @Volatile
    private var isRunning = true

    fun sendMessage(message: String) {
        try {
            writer.write(message)
            if (!message.endsWith("\n")) {
                writer.newLine()
            }
            writer.flush()
        } catch (e: Exception) {
            logger.error("Failed to send message to Amp", e)
        }
    }

    fun readOutput(callback: (String) -> Unit): CompletableFuture<Void> {
        return CompletableFuture.runAsync {
            try {
                while (isRunning) {
                    val line = reader.readLine() ?: break
                    val cleanLine = stripAnsiCodes(line)
                    if (cleanLine.isNotEmpty()) {
                        callback(cleanLine)
                    }
                }
            } catch (e: Exception) {
                if (isRunning) {
                    logger.error("Error reading Amp output", e)
                }
            }
        }
    }

    private fun stripAnsiCodes(text: String): String {
        // Remove ANSI escape sequences (colors, cursor movements, etc.)
        return text.replace(Regex("\u001B\\[[;\\d]*[A-Za-z]"), "")
    }

    fun stop() {
        isRunning = false
        try {
            writer.close()
            reader.close()
            process.destroy()
            if (!process.waitFor(5, java.util.concurrent.TimeUnit.SECONDS)) {
                process.destroyForcibly()
            }
        } catch (e: Exception) {
            logger.error("Error stopping Amp process", e)
        }
    }

    companion object {
        private val logger = Logger.getInstance(AmpAgent::class.java)

        fun start(): CompletableFuture<AmpAgent> {
            return CompletableFuture.supplyAsync {
                try {
                    val ampCommand = if (System.getProperty("os.name").lowercase().contains("win")) {
                        "amp.cmd"
                    } else {
                        "amp"
                    }

                    val processBuilder = ProcessBuilder(ampCommand, "--jetbrains")
                    processBuilder.redirectErrorStream(true)
                    
                    val process = processBuilder.start()
                    logger.info("Amp process started successfully")
                    
                    AmpAgent(process)
                } catch (e: Exception) {
                    logger.error("Failed to start Amp process", e)
                    throw e
                }
            }
        }
    }
}
