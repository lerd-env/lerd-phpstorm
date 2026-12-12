package sh.lerd.ide.site

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class WslPathsTest {
    @Test
    fun `reads the distro and linux path from the forms PhpStorm and Windows use`() {
        val want = WslPaths.Location("Ubuntu", "/home/dev/Lerd/app")
        assertEquals(want, WslPaths.parse("//wsl.localhost/Ubuntu/home/dev/Lerd/app"))
        assertEquals(want, WslPaths.parse("""\\wsl.localhost\Ubuntu\home\dev\Lerd\app"""))
        assertEquals(want.copy(host = "wsl$"), WslPaths.parse("//wsl$/Ubuntu/home/dev/Lerd/app/"))
        assertEquals(want.copy(host = "WSL.LOCALHOST"), WslPaths.parse("//WSL.LOCALHOST/Ubuntu/home/dev/Lerd/app"))
    }

    @Test
    fun `the distro root is the linux root`() {
        assertEquals(WslPaths.Location("Ubuntu-24.04", "/"), WslPaths.parse("//wsl.localhost/Ubuntu-24.04"))
    }

    @Test
    fun `any other path is not a WSL path`() {
        assertNull(WslPaths.parse("/home/dev/Lerd/app"))
        assertNull(WslPaths.parse("C:/Users/dev/app"))
        assertNull(WslPaths.parse("//fileserver/share/app"))
        assertNull(WslPaths.parse("//wsl.localhost/"))
    }

    @Test
    fun `builds the UNC path Windows reaches a linux path by`() {
        assertEquals(
            """\\wsl.localhost\Ubuntu\home\dev\.local\share\lerd\sites.yaml""",
            WslPaths.unc("Ubuntu", "/home/dev/.local/share/lerd/sites.yaml"),
        )
    }

    @Test
    fun `maps a linux path back under the same host the project was opened with`() {
        assertEquals(
            "//wsl$/Ubuntu/home/dev/Lerd/app/index.php",
            WslPaths.parse("""\\wsl$\Ubuntu\home\dev""")?.local("/home/dev/Lerd/app/index.php"),
        )
        assertEquals(
            "//wsl.localhost/Ubuntu/home/dev/Lerd/app",
            WslPaths.parse("//wsl.localhost/Ubuntu/home/dev/Lerd/app")?.local("/home/dev/Lerd/app"),
        )
    }
}
