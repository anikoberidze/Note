package com.example.notesapp.ui.addedit

import androidx.lifecycle.*
import com.example.notesapp.data.Note
import com.example.notesapp.data.NoteRepository
import kotlinx.coroutines.launch

class AddEditViewModel(private val repository: NoteRepository) : ViewModel() {

    private val _note = MutableLiveData<Note?>()
    val note: LiveData<Note?> = _note

    private val _saved = MutableLiveData(false)
    val saved: LiveData<Boolean> = _saved

    fun loadNote(noteId: Int) {
        if (noteId == -1) {
            _note.value = null
            return
        }
        viewModelScope.launch {
            _note.value = repository.getNoteById(noteId)
        }
    }

    fun save(noteId: Int, title: String, content: String) = viewModelScope.launch {
        if (title.isBlank() && content.isBlank()) return@launch

        if (noteId == -1) {
            repository.insert(Note(title = title, content = content))
        } else {
            val existing = repository.getNoteById(noteId)
            val updated = (existing ?: Note(id = noteId, title = title, content = content))
                .copy(title = title, content = content)
            repository.update(updated)
        }
        _saved.value = true
    }
}

class AddEditViewModelFactory(private val repository: NoteRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AddEditViewModel::class.java)) {
            return AddEditViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
