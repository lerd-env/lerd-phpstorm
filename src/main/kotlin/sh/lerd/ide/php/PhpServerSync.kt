package sh.lerd.ide.php

import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.diagnostic.thisLogger
import com.intellij.openapi.project.Project
import com.jetbrains.php.config.servers.PhpServer
import com.jetbrains.php.config.servers.PhpServersWorkspaceStateComponent
import com.intellij.util.PathMappingSettings
import sh.lerd.ide.site.LerdState
import sh.lerd.ide.site.WslPaths

/**
 * Registers the site as a PHP server, which is what Xdebug needs to turn an
 * incoming connection into breakpoints in this project rather than a prompt.
 *
 * No path mappings on Linux and macOS: lerd bind-mounts the home directory at
 * the same absolute path inside its containers, so the paths the debugger
 * reports are already the paths on disk. A project PhpStorm on Windows opened
 * through \\wsl.localhost is the exception, it maps the site root back.
 */
object PhpServerSync {
    // PhpStorm's own id; any other value shows the server as Zend Debugger.
    private const val XDEBUG = "php.debugger.XDebug"

    fun apply(project: Project, state: LerdState) {
        val site = state.site ?: return
        val domain = site.domain.takeIf { it.isNotBlank() } ?: return
        val port = if (site.site.tls) 443 else 80
        val wsl = project.basePath?.let(WslPaths::parse)
        val mappings = site.path?.takeIf { wsl != null }
            ?.let { listOf(PathMappingSettings.PathMapping(wsl!!.local(it), it)) }
            .orEmpty()

        ApplicationManager.getApplication().invokeLater({
            if (project.isDisposed) return@invokeLater
            try {
                val component = PhpServersWorkspaceStateComponent.getInstance(project)
                val servers = component.servers.orEmpty().toMutableList()
                val existing = servers.find { it.name == domain }

                if (existing != null) {
                    if (existing.host == domain && existing.port == port && existing.debuggerId == XDEBUG && existing.mappings == mappings) return@invokeLater
                    existing.setHost(domain)
                    existing.setPort(port)
                    existing.setDebuggerId(XDEBUG)
                    existing.setMappings(mappings)
                    existing.setUsePathMappings(mappings.isNotEmpty())
                } else {
                    servers.add(PhpServer(domain, domain, port, XDEBUG, mappings, mappings.isNotEmpty()))
                }
                component.servers = servers
            } catch (e: Exception) {
                thisLogger().warn("could not register $domain as a PHP server", e)
            }
        }) { project.isDisposed }
    }
}
