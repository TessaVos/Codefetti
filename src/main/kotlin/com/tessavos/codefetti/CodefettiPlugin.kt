package com.tessavos.codefetti

import com.intellij.openapi.components.Service
import com.intellij.openapi.project.Project
import com.intellij.openapi.startup.ProjectActivity

@Service(Service.Level.PROJECT)
class CodefettiPlugin : ProjectActivity {
    
    override suspend fun execute(project: Project) {
        // Register the build listener when the project starts
        val buildListener = CodefettiBuildListener(project)
        buildListener.register()
    }
}