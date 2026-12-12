package sh.lerd.ide.logs

import sh.lerd.ide.site.WslPaths
import java.nio.file.Path

/**
 * Where a path logged by lerd might live on disk.
 *
 * Containers bind-mount the user's home at the same absolute path
 * (Volume=%h:%h), so a path a container logged is already the host's. Only a
 * relative one needs the site root put back in front of it.
 */
object LogPaths {
    fun candidates(path: String, siteRoot: String?, wsl: WslPaths.Location? = null): List<String> {
        if (wsl != null) return linuxCandidate(path, siteRoot)?.let { listOf(wsl.local(it)) }.orEmpty()
        return when {
            path.startsWith("/") -> listOf(path)
            siteRoot.isNullOrBlank() -> emptyList()
            else -> listOf(Path.of(siteRoot, path).normalize().toString())
        }
    }

    // Normalised by hand: java.nio on a Windows JVM would turn a linux path into C:\-style.
    private fun linuxCandidate(path: String, siteRoot: String?): String? {
        val full = when {
            path.startsWith("/") -> path
            siteRoot.isNullOrBlank() -> return null
            else -> siteRoot.trimEnd('/') + "/" + path
        }
        val out = ArrayDeque<String>()
        for (part in full.split('/')) {
            when (part) {
                "", "." -> Unit
                ".." -> out.removeLastOrNull()
                else -> out.addLast(part)
            }
        }
        return "/" + out.joinToString("/")
    }
}
