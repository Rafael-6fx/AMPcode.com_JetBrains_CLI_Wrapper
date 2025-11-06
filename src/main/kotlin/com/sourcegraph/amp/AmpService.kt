package com.sourcegraph.amp

import com.intellij.openapi.Disposable
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.components.Service
import com.intellij.openapi.diagnostic.Logger
import com.intellij.openapi.ide.CopyPasteManager
import com.intellij.openapi.project.Project
import java.awt.datatransfer.StringSelection

@Service(Service.Level.PROJECT)
class AmpService(private val project: Project) : Disposable {
    private val logger = Logger.getInstance(AmpService::class.java)

    var onOutputReceived: (String) -> Unit = {}

    fun sendToAmp(message: String) {
        try {
            // Copy message to clipboard
            val selection = StringSelection(message)
            CopyPasteManager.getInstance().setContents(selection)
            
            // Show notification
            com.intellij.notification.Notification(
                "Amp UI Wrapper",
                "Copied to Clipboard",
                "Message copied! Paste into amp terminal with Ctrl+V",
                com.intellij.notification.NotificationType.INFORMATION
            ).notify(project)
            
            logger.info("Copied message to clipboard: ${message.take(50)}...")
            
        } catch (e: Exception) {
            logger.error("Failed to copy to clipboard", e)
            com.intellij.notification.Notification(
                "Amp UI Wrapper",
                "Error",
                "Failed to copy: ${e.message}",
                com.intellij.notification.NotificationType.ERROR
            ).notify(project)
        }
    }

    override fun dispose() {
        logger.info("Disposing Amp service...")
    }
}
