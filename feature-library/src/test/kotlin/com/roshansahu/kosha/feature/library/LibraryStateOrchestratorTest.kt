package com.roshansahu.kosha.feature.library

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * PH-04-02 (SCREENS.md U-01, TC-ERR-01..12's state leg): the seven canonical
 * states on the library screen. The orchestrator derives the UI state from
 * the load pipeline: Loading before the first emission, Empty after a clean
 * empty load, Error/Offline from the repository's failure channel (offline
 * = connectivity-unavailable, otherwise Error), PermissionDenied when the
 * vault access is refused, Locked while the locker row says locked, Default
 * with rows.
 *
 * Precedence: PermissionDenied > Locked > Error/Offline > Loading > Empty/
 * Default — a locked vault is shown even if a stale load error exists
 * (TC-ERR-12's no-fabricated-content rule).
 */
class LibraryStateOrchestratorTest {
    private val orchestrator = LibraryStateOrchestrator()

    @Test
    fun `before the first emission the state is Loading`() {
        assertEquals(
            LibraryUiState.Loading,
            orchestrator.derive(
                rowsEmitted = false,
                rows = emptyList(),
                failure = null,
                offline = false,
                lockerLocked = false,
                permissionDenied = false,
            ),
        )
    }

    @Test
    fun `a clean load of zero rows is Empty with an explanation`() {
        val state =
            orchestrator.derive(
                rowsEmitted = true,
                rows = emptyList(),
                failure = null,
                offline = false,
                lockerLocked = false,
                permissionDenied = false,
            )
        assertEquals(LibraryUiState.Empty, state)
    }

    @Test
    fun `rows present is Default`() {
        val state =
            orchestrator.derive(
                rowsEmitted = true,
                rows = listOf(Any()),
                failure = null,
                offline = false,
                lockerLocked = false,
                permissionDenied = false,
            )
        assertEquals(LibraryUiState.Default::class, state::class)
    }

    @Test
    fun `failure while offline is Offline not Error`() {
        assertEquals(
            LibraryUiState.Offline,
            orchestrator.derive(
                rowsEmitted = true,
                rows = emptyList(),
                failure = LibraryLoadFailure.OFFLINE,
                offline = true,
                lockerLocked = false,
                permissionDenied = false,
            ),
        )
    }

    @Test
    fun `failure while online is Error`() {
        assertEquals(
            LibraryUiState.Error::class,
            orchestrator.derive(
                rowsEmitted = true,
                rows = emptyList(),
                failure = LibraryLoadFailure.UNKNOWN,
                offline = false,
                lockerLocked = false,
                permissionDenied = false,
            )::class,
        )
    }

    @Test
    fun `a locked vault beats a stale load failure`() {
        assertEquals(
            LibraryUiState.Locked,
            orchestrator.derive(
                rowsEmitted = true,
                rows = emptyList(),
                failure = LibraryLoadFailure.UNKNOWN,
                offline = false,
                lockerLocked = true,
                permissionDenied = false,
            ),
        )
    }

    @Test
    fun `permission denial beats everything`() {
        assertEquals(
            LibraryUiState.PermissionDenied,
            orchestrator.derive(
                rowsEmitted = false,
                rows = emptyList(),
                failure = null,
                offline = true,
                lockerLocked = true,
                permissionDenied = true,
            ),
        )
    }
}
