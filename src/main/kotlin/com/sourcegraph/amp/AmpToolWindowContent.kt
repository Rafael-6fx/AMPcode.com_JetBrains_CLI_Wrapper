package com.sourcegraph.amp

import com.intellij.openapi.actionSystem.ActionManager
import com.intellij.openapi.actionSystem.ActionToolbar
import com.intellij.openapi.actionSystem.DefaultActionGroup
import com.intellij.openapi.project.Project
import com.intellij.openapi.wm.ToolWindowManager
import com.intellij.ui.components.JBTextArea
import com.intellij.util.ui.JBUI
import org.jetbrains.plugins.terminal.TerminalToolWindowManager
import java.awt.BorderLayout
import java.awt.event.KeyAdapter
import java.awt.event.KeyEvent
import javax.swing.*

class AmpToolWindowContent(private val project: Project) {
    private val inputArea = JBTextArea(3, 50).apply {
        lineWrap = true
        wrapStyleWord = true
        font = font.deriveFont(13f)
    }

    private val mainPanel = JPanel(BorderLayout(0, 0))

    init {
        setupUI()
        setupInputHandler()
    }

    private fun setupUI() {
        // Get the terminal widget
        val terminalManager = TerminalToolWindowManager.getInstance(project)
        val terminalToolWindow = ToolWindowManager.getInstance(project).getToolWindow("Terminal")
        
        // Terminal panel will go on top
        val terminalPanel = JPanel(BorderLayout()).apply {
            border = JBUI.Borders.empty()
            add(JLabel("Amp Terminal (open Terminal tool window and run 'amp')"), BorderLayout.CENTER)
        }

        // Input panel at bottom
        val inputScroll = JScrollPane(inputArea).apply {
            verticalScrollBarPolicy = JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED
            border = JBUI.Borders.empty()
        }

        val sendButton = JButton("Send (Enter)").apply {
            addActionListener { sendMessage() }
        }

        val inputPanel = JPanel(BorderLayout(5, 5)).apply {
            border = JBUI.Borders.empty(5)
            add(JLabel("Input (Shift+Enter for newline):"), BorderLayout.NORTH)
            add(inputScroll, BorderLayout.CENTER)
            add(sendButton, BorderLayout.EAST)
        }

        // Combine
        mainPanel.apply {
            add(terminalPanel, BorderLayout.CENTER)
            add(inputPanel, BorderLayout.SOUTH)
        }
    }

    private fun setupInputHandler() {
        inputArea.addKeyListener(object : KeyAdapter() {
            override fun keyPressed(e: KeyEvent) {
                if (e.keyCode == KeyEvent.VK_ENTER) {
                    if (e.isShiftDown) {
                        // Shift+Enter: allow new line (default behavior)
                        return
                    } else {
                        // Plain Enter: send message
                        e.consume()
                        sendMessage()
                    }
                }
            }
        })
    }

    private fun sendMessage() {
        val message = inputArea.text.trim()
        if (message.isNotEmpty()) {
            project.getService(AmpService::class.java).sendToAmp(message)
            inputArea.text = ""
        }
    }

    fun getContent(): JComponent = mainPanel
}
