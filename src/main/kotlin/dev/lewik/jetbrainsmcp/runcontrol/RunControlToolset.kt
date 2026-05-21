package dev.lewik.jetbrainsmcp.runcontrol

import com.intellij.execution.ExecutionManager
import com.intellij.execution.impl.ExecutionManagerImpl
import com.intellij.execution.ui.RunContentDescriptor
import com.intellij.execution.ui.RunContentManager
import com.intellij.mcpserver.McpToolset
import com.intellij.mcpserver.annotations.McpDescription
import com.intellij.mcpserver.annotations.McpTool
import com.intellij.mcpserver.util.buildSessionId
import com.intellij.openapi.project.Project
import com.intellij.openapi.project.ProjectManager

class RunControlToolset : McpToolset {
    @McpTool
    @McpDescription(
        "Lists currently running run configuration sessions. Use the returned sessionId with stop_run_configuration."
    )
    fun list_running_run_configurations(): String {
        return runningSessions()
            .joinToString(prefix = "[", postfix = "]") { it.toJson() }
    }

    @McpTool
    @McpDescription(
        "Requests termination of a running run configuration. Prefer sessionId returned by execute_run_configuration or list_running_run_configurations. If sessionId is omitted, configurationName must match a run configuration or display name exactly."
    )
    fun stop_run_configuration(
        @McpDescription("Session id returned by execute_run_configuration or list_running_run_configurations.")
        sessionId: String? = null,
        @McpDescription("Exact run configuration name or run content display name. Used only when sessionId is absent or as an additional safety filter.")
        configurationName: String? = null,
        @McpDescription("Stop all matches. By default the tool refuses ambiguous matches.")
        stopAllMatches: Boolean = false,
    ): String {
        val requestedSessionId = sessionId?.trim().orEmpty()
        val requestedConfigurationName = configurationName?.trim().orEmpty()

        if (requestedSessionId.isBlank() && requestedConfigurationName.isBlank()) {
            return errorJson("Pass sessionId or configurationName.")
        }

        val matches = matchingRunningSessions(requestedSessionId, requestedConfigurationName)

        if (matches.isEmpty()) {
            return errorJson(
                "No running run configuration matched.",
                "running" to list_running_run_configurations(),
            )
        }

        if (matches.size > 1 && !stopAllMatches) {
            return errorJson(
                "Ambiguous match: ${matches.size} sessions. Pass sessionId or stopAllMatches=true.",
                "matches" to matches.joinToString(prefix = "[", postfix = "]") { it.toJson() },
            )
        }

        matches.forEach { ExecutionManagerImpl.stopProcess(it.descriptor) }

        return buildString {
            append("""{"ok":true,"stopped":""")
            append(matches.joinToString(prefix = "[", postfix = "]") { it.toJson() })
            append("}")
        }
    }

    private fun runningSessions(): List<RunningSession> {
        return ProjectManager.getInstance().openProjects.flatMap { project ->
            val executionManager = ExecutionManager.getInstance(project)
            RunContentManager.getInstance(project).getAllDescriptors()
                .filter { descriptor ->
                    descriptor.processHandler?.let { !it.isProcessTerminated && !it.isProcessTerminating } == true
                }
                .map { descriptor -> descriptor.toRunningSession(project, executionManager) }
        }
    }

    private fun RunContentDescriptor.toRunningSession(
        project: Project,
        executionManager: ExecutionManager,
    ): RunningSession {
        val executorIds = executionManager.getExecutors(this).map { it.id }.sorted()
        val executorId = executorIds.firstOrNull() ?: "Run"
        val configurationName = runConfigurationName?.takeIf { it.isNotBlank() }
        val displayName = displayName?.takeIf { it.isNotBlank() }
        val sessionName = configurationName ?: displayName ?: "Unnamed"

        return RunningSession(
            projectName = project.name,
            projectPath = project.basePath.orEmpty(),
            sessionId = buildSessionId(project, executorId, sessionName, this),
            configurationName = configurationName,
            displayName = displayName,
            executorIds = executorIds,
            descriptor = this,
        )
    }

    private fun matchingRunningSessions(
        requestedSessionId: String,
        requestedConfigurationName: String,
    ): List<RunningSession> {
        return runningSessions().filter { session ->
            (requestedSessionId.isBlank() || session.sessionId == requestedSessionId) &&
                (requestedConfigurationName.isBlank() || session.names.contains(requestedConfigurationName))
        }
    }

    private data class RunningSession(
        val projectName: String,
        val projectPath: String,
        val sessionId: String,
        val configurationName: String?,
        val displayName: String?,
        val executorIds: List<String>,
        val descriptor: RunContentDescriptor,
    ) {
        val names: Set<String> = setOfNotNull(configurationName, displayName)
    }

    private fun RunningSession.toJson(): String {
        return buildString {
            append("{")
            appendJsonField("projectName", projectName)
            append(",")
            appendJsonField("projectPath", projectPath)
            append(",")
            appendJsonField("sessionId", sessionId)
            append(",")
            appendJsonField("configurationName", configurationName)
            append(",")
            appendJsonField("displayName", displayName)
            append(",")
            append("\"executorIds\":")
            append(executorIds.joinToString(prefix = "[", postfix = "]") { "\"${escapeJson(it)}\"" })
            append("}")
        }
    }

    private fun StringBuilder.appendJsonField(name: String, value: String?) {
        append("\"")
        append(escapeJson(name))
        append("\":")
        if (value == null) {
            append("null")
        } else {
            append("\"")
            append(escapeJson(value))
            append("\"")
        }
    }

    private fun errorJson(message: String, vararg fields: Pair<String, String>): String {
        return buildString {
            append("""{"ok":false,"error":"""")
            append(escapeJson(message))
            append("\"")
            fields.forEach { (name, value) ->
                append(",\"")
                append(escapeJson(name))
                append("\":")
                append(value)
            }
            append("}")
        }
    }

    private fun escapeJson(value: String): String {
        return buildString {
            value.forEach { char ->
                when (char) {
                    '\\' -> append("\\\\")
                    '"' -> append("\\\"")
                    '\b' -> append("\\b")
                    '\u000C' -> append("\\f")
                    '\n' -> append("\\n")
                    '\r' -> append("\\r")
                    '\t' -> append("\\t")
                    else -> {
                        if (char.code < 0x20) {
                            append("\\u")
                            append(char.code.toString(16).padStart(4, '0'))
                        } else {
                            append(char)
                        }
                    }
                }
            }
        }
    }
}
