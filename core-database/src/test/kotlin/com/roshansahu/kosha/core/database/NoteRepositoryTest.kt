package com.roshansahu.kosha.core.database

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * PH-02-01 vertical slice (session 6): the note entity, DAO and
 * repository against a REAL Room database (in-memory), test-first.
 * SQLCipher production wiring is exercised by [DatabaseFactoryTest].
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class NoteRepositoryTest {
    private lateinit var db: KoshaDatabase
    private lateinit var repository: NoteRepository

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db =
            Room
                .inMemoryDatabaseBuilder(context, KoshaDatabase::class.java)
                .allowMainThreadQueries()
                .build()
        repository = NoteRepository(db.noteDao())
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `create persists a note and list returns it`() =
        runBlocking {
            val id = repository.create(title = "First note", body = "Body text")
            assertTrue(id > 0)

            val notes = repository.notes().first()
            assertEquals(1, notes.size)
            val row = notes[0] as InterceptionResult.Passthrough
            assertEquals("First note", row.entity.title)
            assertEquals("Body text", row.entity.body)
        }

    @Test
    fun `list starts empty`() =
        runBlocking {
            assertEquals(0, repository.notes().first().size)
        }

    @Test
    fun `created notes carry a non-blank id and creation timestamp`() =
        runBlocking {
            repository.create(title = "T", body = "B")
            val note = repository.notes().first().single() as InterceptionResult.Passthrough
            assertTrue(note.entity.id > 0)
            assertTrue(note.entity.createdAt > 0)
        }

    @Test
    fun `delete removes the note`() =
        runBlocking {
            val id = repository.create(title = "Gone", body = "soon")
            repository.delete(id)
            assertEquals(0, repository.notes().first().size)
        }
}
