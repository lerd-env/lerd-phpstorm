package sh.lerd.ide.site

import org.junit.jupiter.api.io.TempDir
import java.nio.file.Files
import java.nio.file.Path
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class WindowsSideTest {
    @TempDir
    lateinit var tmp: Path

    @Test
    fun `reads the distro and lerd's data folder from the config wsl setup wrote`() {
        Files.writeString(
            tmp.resolve("lerd-wsl.conf"),
            "distro=Ubuntu-24.04\nlerd=/home/dev/.local/bin/lerd\ntld=test\nshims=/home/dev/.local/share/lerd/bin\nmount=/mnt\nuser=dev\n",
        )

        val side = WindowsSide.read(tmp)

        assertEquals("Ubuntu-24.04", side?.distro)
        assertEquals("""\\wsl.localhost\Ubuntu-24.04\home\dev\.local\share\lerd\sites.yaml""", side?.registry().toString())
    }

    @Test
    fun `no config means no Windows side, and a config without shims has no registry`() {
        assertNull(WindowsSide.read(tmp))

        Files.writeString(tmp.resolve("lerd-wsl.conf"), "distro=Ubuntu\nlerd=/usr/local/bin/lerd\n")
        assertEquals("Ubuntu", WindowsSide.read(tmp)?.distro)
        assertNull(WindowsSide.read(tmp)?.registry())
    }
}
