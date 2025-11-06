package com.sourcegraph.amp

import com.intellij.openapi.project.DumbAware
import com.intellij.openapi.project.Project
import com.intellij.openapi.wm.ToolWindow
import com.intellij.openapi.wm.ToolWindowFactory
import com.intellij.ui.content.ContentFactory

class AmpToolWindowFactory : ToolWindowFactory, DumbAware {
    override fun createToolWindowContent(project: Project, toolWindow: ToolWindow) {
        val ampToolWindow = AmpToolWindowContent(project)
        val content = ContentFactory.getInstance()
            .createContent(ampToolWindow.getContent(), "", false)
        toolWindow.contentManager.addContent(content)
    }
}
