package com.example.notesapp.ui.notes

import androidx.lifecycle.*
import com.example.notesapp.data.Note
import com.example.notesapp.data.NoteRepository
import kotlinx.coroutines.launch

class NotesViewModel(private val repository: NoteRepository) : ViewModel() {

    private val showFavoritesOnly = MutableLiveData(false)

    val notes: LiveData<List<Note>> = showFavoritesOnly.switchMap { favoritesOnly ->
        val flow = if (favoritesOnly) repository.favoriteNotes else repository.allNotes
        flow.asLiveData()
    }

    fun setFilter(favoritesOnly: Boolean) {
        showFavoritesOnly.value = favoritesOnly
    }

    fun toggleFavorite(note: Note) = viewModelScope.launch {
        repository.update(note.copy(isFavorite = !note.isFavorite))
    }

    fun deleteNote(note: Note) = viewModelScope.launch {
        repository.delete(note)
    }
}

class NotesViewModelFactory(private val repository: NoteRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(NotesViewModel::class.java)) {
            return NotesViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
