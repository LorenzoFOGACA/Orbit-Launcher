package app.orbit.launcher

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LauncherViewModelTest {

    @Test
    fun `gaveta comeca fechada e abre e fecha`() {
        val vm = LauncherViewModel()
        assertFalse(vm.drawerOpen.value)
        vm.openDrawer()
        assertTrue(vm.drawerOpen.value)
        vm.closeDrawer()
        assertFalse(vm.drawerOpen.value)
    }

    @Test
    fun `botao home fecha a gaveta`() {
        val vm = LauncherViewModel()
        vm.openDrawer()
        vm.onHomePressed()
        assertFalse(vm.drawerOpen.value)
    }

    @Test
    fun `estado de launcher padrao e atualizado`() {
        val vm = LauncherViewModel()
        assertFalse(vm.isDefaultLauncher.value)
        vm.setDefaultLauncher(true)
        assertTrue(vm.isDefaultLauncher.value)
    }
}
