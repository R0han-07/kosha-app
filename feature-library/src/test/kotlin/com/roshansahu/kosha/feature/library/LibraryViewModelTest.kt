package com.roshansahu.kosha.feature.library

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.roshansahu.kosha.core.database.InterceptionResult
import com.roshansahu.kosha.core.database.NoteEntity
import com.roshansahu.kosha.core.database.NoteRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/**
 * PH-02-01 vertical slice (session 6): the library screen's ViewModel,
 * test-first against a hand-written fake repository (the real Room
 * path is covered by :core-database NoteRepositoryTest; no new
 * mocking dependency is added for this).
 */
@OptIn(ExperimentalCoroutinesApi::class)
class LibraryViewModelTest {
    @get:Rule
    val instantRule = InstantTaskExecutorRule()

    private val dispatcher = UnconfinedTestDispatcher()
    private val fake = FakeNoteDao()
    private val repository = NoteRepository(dao = fake, clock = { 42L })
    private lateinit var viewModel: LibraryViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        viewModel = LibraryViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `notes start as an empty list`() {
        assertEquals(0, viewModel.notes.value.size)
    }

    @Test
    fun `createNote persists through the repository`() =
        runTest(dispatcher) {
            viewModel.createNote(title = "A note", body = "Its body")
            assertEquals(1, fake.rows.size)
            assertEquals("A note", fake.rows[0].title)
            assertEquals("Its body", fake.rows[0].body)
        }

    @Test
    fun `created notes emitted by the repository reach the state`() =
        runTest(dispatcher) {
            fake.add(NoteEntity(id = 1, title = "T", body = "B", createdAt = 42L))
            val fresh = LibraryViewModel(repository)
            // WhileSubscribed: the flow only runs once collected
            val seen = java.util.concurrent.ConcurrentLinkedQueue<List<InterceptionResult>>()
            val job = this.launch { fresh.notes.collect { seen.add(it) } }
            testScheduler.advanceUntilIdle()
            job.cancel()
            // The collector must have seen the emitted list (StateFlow
            // replay plus upstream emission), even if stateIn's cache
            // timing races the .value assertion.
            assertTrue(
                "collector saw: " + seen.map { it.size },
                seen.any { it.size == 1 },
            )
        }

    @Test
    fun `deleteNote removes the row via the repository`() =
        runTest(dispatcher) {
            viewModel.createNote(title = "x", body = "y")
            viewModel.deleteNote(fake.rows[0].id)
            assertEquals(0, fake.rows.size)
        }

    @Test
    fun `a failing create surfaces a STORAGE event, not silence`() =
        runTest(dispatcher) {
            fake.failNextInsert = true
            viewModel.createNote(title = "doomed", body = "body")
            testScheduler.advanceUntilIdle()
            val event = viewModel.events.value
            assertTrue("event was: $event", event is LibraryUiEvent.NoteWriteFailed)
            assertEquals(LibraryWriteFailure.STORAGE, (event as LibraryUiEvent.NoteWriteFailed).reason)
        }

    @Test
    fun `a key-lost failure maps to the KEY_LOST event`() =
        runTest(dispatcher) {
            fake.failNextInsertWith =
                com.roshansahu.kosha.core.database
                    .DatabaseKeyLostException()
            viewModel.createNote(title = "locked", body = "body")
            testScheduler.advanceUntilIdle()
            val event = viewModel.events.value
            assertTrue("event was: $event", event is LibraryUiEvent.NoteWriteFailed)
            assertEquals(LibraryWriteFailure.KEY_LOST, (event as LibraryUiEvent.NoteWriteFailed).reason)
        }

    @Test
    fun `eventConsumed clears the one-shot event`() =
        runTest(dispatcher) {
            fake.failNextInsert = true
            viewModel.createNote(title = "once", body = "b")
            testScheduler.advanceUntilIdle()
            assertTrue(viewModel.events.value is LibraryUiEvent.NoteWriteFailed)
            viewModel.eventConsumed()
            assertEquals(null, viewModel.events.value)
        }

    @Test
    fun `sortedNotes re-sorts through the engine when a sort is chosen`() =
        runTest(dispatcher) {
            fake.add(NoteEntity(id = 1, title = "B", body = "x", createdAt = 10L))
            fake.add(NoteEntity(id = 2, title = "A", body = "y", createdAt = 20L))
            val store = SortPreferencesStore.inMemory()
            val vm = LibraryViewModel(repository, store)
            val seen = java.util.concurrent.ConcurrentLinkedQueue<List<InterceptionResult>>()
            val job = launch { vm.sortedNotes.collect { seen.add(it) } }
            testScheduler.advanceUntilIdle()

            viewModel.chooseSort(SortFields.TITLE, ascending = true)
            testScheduler.advanceUntilIdle()
            job.cancel()

            val last = seen.last()
            assertEquals(
                listOf("A", "B"),
                last.map {
                    (it as InterceptionResult.Passthrough).entity.title
                },
            )
        }

    @Test
    fun `chooseSort persists the choice per collection immediately`() =
        runTest(dispatcher) {
            val store = SortPreferencesStore.inMemory()
            val vm = LibraryViewModel(repository, store)
            vm.chooseSort(SortFields.SIZE, ascending = false)
            assertEquals(
                SortChoice(field = SortFields.SIZE, ascending = false),
                store.load(SortCollection.LIBRARY),
            )
        }

    @Test
    fun `default sort is CREATED desc so the list does not move`() =
        runTest(dispatcher) {
            val store = SortPreferencesStore.inMemory()
            val vm = LibraryViewModel(repository, store)
            assertEquals(SortFields.CREATED, vm.sortChoice.value.field)
            assertEquals(false, vm.sortChoice.value.ascending)
        }

    @Test
    fun `a stored choice is restored on construction`() =
        runTest(dispatcher) {
            val store = SortPreferencesStore.inMemory()
            store.save(
                SortCollection.LIBRARY,
                SortChoice(field = SortFields.TITLE, ascending = false),
            )
            val vm = LibraryViewModel(repository, store)
            assertEquals(SortFields.TITLE, vm.sortChoice.value.field)
        }

    private class FakeNoteDao : com.roshansahu.kosha.core.database.NoteDao {
        private val _rows = mutableListOf<NoteEntity>()
        val rows: List<NoteEntity> get() = _rows

        var failNextInsert: Boolean = false
        var failNextInsertWith: RuntimeException? = null
        private val flow = MutableStateFlow<List<NoteEntity>>(emptyList())

        override suspend fun insert(note: NoteEntity): Long {
            failNextInsertWith?.let { e ->
                failNextInsertWith = null
                throw e
            }
            if (failNextInsert) {
                failNextInsert = false
                error("simulated storage failure")
            }
            _rows += note
            flow.value = _rows.toList()
            return _rows.size.toLong()
        }

        override fun observeAll(): Flow<List<NoteEntity>> = flow.asStateFlow()

        override suspend fun findById(id: Long): NoteEntity? = _rows.firstOrNull { it.id == id }

        override suspend fun delete(note: NoteEntity) {
            _rows -= note
            flow.value = _rows.toList()
        }

        // V6 (session 36): the folder columns' two new DAO legs — the
        // view-model suite tracks neither, so they are recording stubs.
        override suspend fun moveToFolder(
            noteId: Long,
            folderId: Long?,
        ) {
            _rows.indexOfFirst { it.id == noteId }.takeIf { it >= 0 }?.let { i ->
                _rows[i] = _rows[i].copy(folderId = folderId)
                flow.value = _rows.toList()
            }
        }

        override suspend fun setPinned(
            noteId: Long,
            pinned: Boolean,
        ) {
            _rows.indexOfFirst { it.id == noteId }.takeIf { it >= 0 }?.let { i ->
                _rows[i] = _rows[i].copy(pinned = pinned)
                flow.value = _rows.toList()
            }
        }

        override suspend fun trash(
            id: Long,
            trashedAt: Long,
        ) {
            val i = _rows.indexOfFirst { it.id == id }
            if (i >= 0) {
                _rows[i] = _rows[i].copy(deletedAt = trashedAt)
                flow.value = _rows.toList()
            }
        }

        override suspend fun restore(id: Long) {
            val i = _rows.indexOfFirst { it.id == id }
            if (i >= 0) {
                _rows[i] = _rows[i].copy(deletedAt = null)
                flow.value = _rows.toList()
            }
        }

        override fun observeLive(): Flow<List<NoteEntity>> = flow.asStateFlow()

        override fun observeTrashed(): Flow<List<NoteEntity>> = MutableStateFlow(_rows.filter { it.deletedAt != null })

        fun add(note: NoteEntity) {
            _rows += note
            flow.value = _rows.toList()
        }
    }
}
