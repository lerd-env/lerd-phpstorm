package sh.lerd.ide.site

/**
 * PhpStorm on Windows opens a WSL project as \\wsl.localhost\<distro>\..., while
 * lerd, running inside that distro, knows the same folder by its linux path.
 * Mirrors lerd's own winshim.LinuxPath.
 */
object WslPaths {
    data class Location(val distro: String, val linuxPath: String, val host: String = "wsl.localhost") {
        /** Where the IDE sees a linux path of this distro, under the host the project was opened with. */
        fun local(linuxPath: String): String = "//$host/$distro" + linuxPath.trimEnd('/')
    }

    private val hosts = listOf("wsl.localhost", "wsl$")

    /** The distro and linux path behind a WSL UNC path, in either slash style; null for any other path. */
    fun parse(path: String): Location? {
        val p = path.replace('\\', '/')
        if (!p.startsWith("//")) return null
        val parts = p.removePrefix("//").split('/').filter { it.isNotEmpty() }
        if (parts.size < 2 || hosts.none { it.equals(parts[0], ignoreCase = true) }) return null
        return Location(parts[1], "/" + parts.drop(2).joinToString("/"), parts[0])
    }

    fun unc(distro: String, linuxPath: String): String =
        """\\wsl.localhost\""" + distro + linuxPath.replace('/', '\\')
}
