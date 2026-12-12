package sh.lerd.ide.site

import java.nio.file.Files
import java.nio.file.Path

/**
 * What `lerd wsl:setup` installed on Windows: %LOCALAPPDATA%\lerd\bin holds
 * lerd.exe, a php.exe that runs lerd's php shim inside the distro, and the
 * lerd-wsl.conf naming that distro.
 */
data class WindowsSide(val dir: Path, val distro: String, val shims: String?) {
    /** lerd's sites.yaml inside the distro, beside the shim folder. */
    fun registry(): Path? {
        val dataDir = shims?.trimEnd('/')?.substringBeforeLast('/')?.takeIf { it.isNotEmpty() } ?: return null
        return Path.of(WslPaths.unc(distro, "$dataDir/sites.yaml"))
    }

    fun php(): Path? = dir.resolve("php.exe").takeIf { Files.isRegularFile(it) }

    companion object {
        fun installed(): WindowsSide? {
            val local = System.getenv("LOCALAPPDATA")?.takeIf { it.isNotBlank() } ?: return null
            return read(Path.of(local, "lerd", "bin"))
        }

        fun read(dir: Path): WindowsSide? {
            val file = dir.resolve("lerd-wsl.conf")
            if (!Files.isRegularFile(file)) return null
            val values = Files.readAllLines(file).mapNotNull { line ->
                line.trim().split('=', limit = 2).takeIf { it.size == 2 }?.let { it[0] to it[1] }
            }.toMap()
            val distro = values["distro"]?.takeIf { it.isNotBlank() } ?: return null
            return WindowsSide(dir, distro, values["shims"]?.takeIf { it.isNotBlank() })
        }
    }
}
