package com.roshansahu.kosha.feature.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.roshansahu.kosha.core.database.NoteEntity
import com.roshansahu.kosha.core.database.NoteRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Milliseconds [notes] stays hot after the last subscriber leaves. */
private const val STOP_TIMEOUT_MS = 5_000L

/**
 * PH-02-01 vertical slice (session 6): the library screen's state.
 * Real repository, real database behind it (DI in the app module).
 */
@HiltViewModel
@Suppress("Indentation") // ktlint's canonical annotated-constructor form conflicts with detekt-formatting here
class LibraryViewModel
    @Inject
    constructor(
        private val repository: NoteRepository,
    ) : ViewModel() {
        val notes: StateFlow<List<NoteEntity>> =
            repository
                .notes()
                .stateIn(
                    viewModelScope,
                    SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                    emptyList(),
                )

        /** Creates a note through the repository (title + body). */
        fun createNote(
            title: String,
            body: String,
        ) {
            viewModelScope.launch { repository.create(title, body) }
        }

        /** Deletes by id. */
        fun deleteNote(id: Long) {
            viewModelScope.launch { repository.delete(id) }
        }
    }
