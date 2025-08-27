package com.tessavos.codefetti

import com.intellij.openapi.project.Project
import com.intellij.task.ProjectTaskManager
import com.intellij.task.ProjectTaskListener
import com.intellij.openapi.application.ApplicationManager
import com.intellij.util.messages.MessageBusConnection

class CodefettiBuildListener(private val project: Project) {
    
    private var connection: MessageBusConnection? = null
    
    fun register() {
        val listener = object : ProjectTaskListener {
            override fun finished(result: ProjectTaskManager.Result) {
                // Check if the build was successful (no errors and no aborted tasks)
                if (!result.hasErrors() && !result.isAborted) {
                    onBuildSuccess()
                }
            }
        }
        
        // Register the listener with the project task manager
        connection = project.messageBus.connect()
        connection?.subscribe(ProjectTaskListener.TOPIC, listener)
    }
    
    private fun onBuildSuccess() {
        ApplicationManager.getApplication().invokeLater {
            // Start the confetti animation!
            val confettiAnimation = ConfettiAnimation(project)
            confettiAnimation.startAnimation()
        }
    }
    
    fun unregister() {
        connection?.disconnect()
        connection = null
    }
}