package com.roshansahu.kosha.core.database

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.lang.reflect.Method

/**
 * TC-SEC-22 (L5, ARCHITECTURE.md AC-ARCH-03): every repository method
 * that can return content invokes the locker interceptor. This is the
 * reflective enumeration the spec demands — the methods of
 * [NoteRepository] are enumerated at runtime, each content-returning
 * one is invoked, and a recording interceptor proves the call went
 * through it.
 */
class LockerInterceptorReflectiveTest {
    /** Records every intercepted entity id + the session state it saw. */
    private class RecordingInterceptor : LockerInterceptor() {
        val calls = mutableListOf<Pair<Long, Boolean>>()

        override fun intercept(
            entity: NoteEntity,
            sessionOpen: Boolean,
        ): InterceptionResult {
            calls.add(entity.id to sessionOpen)
            return super.intercept(entity, sessionOpen)
        }
    }

    /**
     * The reflective enumeration itself: NoteRepository methods whose
     * return type mentions NoteEntity (directly, in a List, or in a
     * Flow) are the content-returning surface. `create`/`delete` take
     * content IN, not out, so they are excluded by the same rule — the
     * spec's "can return content".
     */
    private fun contentReturningMethods(): List<Method> =
        NoteRepository::class.java.methods.filter { m ->
            val ret = m.returnType.name + m.genericReturnType.typeName
            ret.contains("NoteEntity") || ret.contains("InterceptionResult")
        }

    @Test
    fun `the reflective enumeration finds the notes method - the surface is non-empty`() {
        val methods = contentReturningMethods()
        assertTrue(
            "expected at least one content-returning method, got ${methods.map { it.name }}",
            methods.isNotEmpty(),
        )
        assertTrue(methods.any { it.name == "notes" })
    }

    @Test
    fun `every content-returning method routes through the interceptor`() =
        runBlocking {
            val recording = RecordingInterceptor()
            val dao = FakeNoteDao()
            val repository =
                NoteRepository(
                    dao = dao,
                    interceptor = recording,
                    sessionOpen = { false },
                )
            dao.insert(
                NoteEntity(id = 1L, title = "A", body = "secret-A", createdAt = 1L, isLocked = true),
            )
            dao.insert(
                NoteEntity(id = 2L, title = "B", body = "plain-B", createdAt = 2L, isLocked = false),
            )

            for (method in contentReturningMethods()) {
                when (method.name) {
                    "notes" -> repository.notes().first()
                    else -> error("new content method '${method.name}' not covered here — extend this test")
                }
            }

            assertEquals(
                "both rows went through the interceptor under the recorded session state",
                listOf(1L to false, 2L to false),
                recording.calls,
            )
        }

    @Test
    fun `a locked row reached through the flow is masked - end to end`() =
        runBlocking {
            val dao = FakeNoteDao()
            val repository =
                NoteRepository(
                    dao = dao,
                    interceptor = LockerInterceptor(),
                    sessionOpen = { false },
                )
            dao.insert(NoteEntity(id = 1L, title = "A", body = "secret-A", createdAt = 1L, isLocked = true))
            val rows = repository.notes().first()
            val locked = rows.single() as InterceptionResult.Locked
            assertEquals("Locked note", locked.reference.maskedTitle)
            assertEquals("", locked.reference.body)
        }

    /** In-memory DAO double: observeAll + insert only, for the reflective test. */
    private class FakeNoteDao : NoteDao {
        private val rows = mutableListOf<NoteEntity>()

        override suspend fun insert(note: NoteEntity): Long {
            rows.add(note)
            return note.id
        }

        override fun observeAll(): Flow<List<NoteEntity>> = MutableStateFlow(rows.toList())

        override suspend fun findById(id: Long): NoteEntity? = rows.firstOrNull { it.id == id }

        override suspend fun moveToFolder(
            noteId: Long,
            folderId: Long?,
        ) {
            // The reflective double tracks nothing folder-related.
        }

        override suspend fun setPinned(
            noteId: Long,
            pinned: Boolean,
        ) {
            // The reflective double tracks nothing pin-related.
        }

        override suspend fun delete(note: NoteEntity) {
            rows.remove(note)
        }

        override suspend fun trash(
            id: Long,
            trashedAt: Long,
        ) {
            rows.indexOfFirst { it.id == id }.takeIf { it >= 0 }?.let { i ->
                rows[i] = rows[i].copy(deletedAt = trashedAt)
            }
        }

        override suspend fun restore(id: Long) {
            rows.indexOfFirst { it.id == id }.takeIf { it >= 0 }?.let { i ->
                rows[i] = rows[i].copy(deletedAt = null)
            }
        }

        override fun observeLive(): Flow<List<NoteEntity>> = observeAll()

        override fun observeTrashed(): Flow<List<NoteEntity>> =
            kotlinx.coroutines.flow.MutableStateFlow(rows.filter { it.deletedAt != null })
    }
}
