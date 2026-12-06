package com.roshansahu.kosha.diagnostics

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * PH-00-03: the debug build installs a StrictMode policy that crashes the
 * process on main-thread disk or network access, leaked closables and
 * leaked activities (CI-CD.md J-2 expectation: "StrictMode in debug";
 * docs/PROGRESS.md records the penaltyDeath requirement).
 *
 * JVM test: the installer's policy description and enabled flag are real
 * objects; on a device, AndroidJUnitRunner would read
 * StrictMode.getThreadPolicy/getVmPolicy. Here we assert what is
 * testable on the JVM: the installer declares the detections and the
 * death penalty, and refuses to install twice.
 */
class StrictModeInstallerTest {
    @Test
    fun `policy enables death penalty for all specified detections`() {
        val policy = StrictModeInstaller.debugPolicy()
        assertTrue("death on disk/network is the spec", policy.deathOnDiskAndNetwork)
        assertTrue("detect closable leaks", policy.detectClosableLeaks)
        assertTrue("detect activity leaks", policy.detectActivityLeaks)
        assertTrue("detect network on main", policy.detectNetworkOnMain)
    }

    @Test
    fun `installer refuses double installation from the same caller`() {
        var installed = 0
        val apply: () -> Unit = { installed++ }
        val app = Object()
        StrictModeInstaller.install(caller = app, applyPolicy = apply)
        val second = runCatching { StrictModeInstaller.install(caller = app, applyPolicy = apply) }
        assertTrue("second install from the same instance must throw", second.isFailure)
        assertNotNull(second.exceptionOrNull())
        assertTrue("first install applied once", installed == 1)
    }

    @Test
    fun `installer allows re-install from a new application instance`() {
        // Robolectric re-creates the application per test in one JVM: the
        // second (fresh) instance installs again without tripping the guard.
        var installed = 0
        val apply: () -> Unit = { installed++ }
        StrictModeInstaller.install(caller = Object(), applyPolicy = apply)
        StrictModeInstaller.install(caller = Object(), applyPolicy = apply)
        assertTrue("two fresh instances installed twice", installed == 2)
    }

    @Test
    fun `instrumented-test policy logs leaks instead of killing`() {
        val policy = StrictModeInstaller.instrumentedTestPolicy()
        assertTrue("death on disk/network stays the spec", policy.deathOnDiskAndNetwork)
        assertTrue("leak detection stays on", policy.detectClosableLeaks)
        assertTrue("closable-leak penalty becomes a log", policy.leakPenaltyLog)
    }

    @Test
    fun `debug policy keeps the leak death penalty`() {
        assertFalse("production debug builds kill on leaks", StrictModeInstaller.debugPolicy().leakPenaltyLog)
    }

    @Test
    fun `installer is a no-op policy holder in release`() {
        // Release builds never install the strict policy (the debug-only
        // gate is enforced by the build type, asserted here as a flag).
        assertFalse(StrictModeInstaller.IS_INSTALLABLE_IN_RELEASE)
    }
}
