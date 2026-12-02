package com.roshansahu.kosha.feature.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.roshansahu.kosha.core.database.InterceptionResult
import com.roshansahu.kosha.core.database.NoteRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Milliseconds [notes] stays hot after the last subscriber leaves. */
private const val STOP_TIMEOUT_MS = 5_000L

/** One-shot failure surface for note writes (HR-003 F-015). */
sealed interface LibraryUiEvent {
    /** A create/delete failed; the message is already resource-fitted. */
    data class NoteWriteFailed(
        val reason: LibraryWriteFailure,
    ) : LibraryUiEvent
}

/** Why a write failed — maps to ERROR-STATES.md rows. */
enum class LibraryWriteFailure { STORAGE, KEY_LOST }

/**
 * PH-02-01 vertical slice (session 6): the library screen's state.
 * Real repository, real database behind it (DI in the app module).
 *
 * HR-003 F-015 (fixed): create/delete used to be fire-and-forget — a
 * failure silently dropped the note the user had just typed. Both
 * writes now surface a typed failure through [events] that the screen
 * shows as a snackbar (ERROR-STATES.md Storage.WriteFailed /
 * Database.KeyLost).
 */
@HiltViewModel
class LibraryViewModel
    @Inject
    constructor(
        private val repository: NoteRepository,
    ) : ViewModel() {
        val notes: StateFlow<List<InterceptionResult>> =
            repository
                .notes()
                .stateIn(
                    viewModelScope,
                    SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                    emptyList(),
                )

        private val _events = MutableStateFlow<LibraryUiEvent?>(null)
        val events: StateFlow<LibraryUiEvent?> = _events.asStateFlow()

        /** Creates a note through the repository (title + body). */
        fun createNote(
            title: String,
            body: String,
        ) {
            viewModelScope.launch {
                runCatching { repository.create(title, body) }
                    .onFailure { publishFailure(it) }
            }
        }

        /** Deletes by id. */
        fun deleteNote(id: Long) {
            viewModelScope.launch {
                runCatching { repository.delete(id) }
                    .onFailure { publishFailure(it) }
            }
        }

        /** Clears the one-shot event (call after showing the snackbar). */
        fun eventConsumed() {
            _events.value = null
        }

        private fun publishFailure(t: Throwable) {
            val reason =
                when (t) {
                    is com.roshansahu.kosha.core.database.DatabaseKeyLostException -> LibraryWriteFailure.KEY_LOST
                    else -> LibraryWriteFailure.STORAGE
                }
            _events.value = LibraryUiEvent.NoteWriteFailed(reason)
        }
    }
