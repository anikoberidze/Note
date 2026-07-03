package com.example.notesapp.data

import kotlinx.coroutines.flow.Flow

/**
 * ერთი წყარო (single source of truth) მონაცემებისთვის.
 * ViewModel-ები Repository-ს ეკითხებიან და არ იციან, საიდან მოდის მონაცემი (Room, ქსელი და ა.შ.)
 */
class NoteRepository(private val noteDao: NoteDao) {

    val allNotes: Flow<List<Note>> = noteDao.getAllNotes()
    val favoriteNotes: Flow<List<Note>> = noteDao.getFavoriteNotes()

    suspend fun getNoteById(id: Int): Note? = noteDao.getNoteById(id)

    suspend fun insert(note: Note): Long = noteDao.insertNote(note)

    suspend fun update(note: Note) = noteDao.updateNote(note)

    suspend fun delete(note: Note) = noteDao.deleteNote(note)
}
