package com.example.notesapp.ui.notes

import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.notesapp.NotesApplication
import com.example.notesapp.data.Note
import com.example.notesapp.databinding.FragmentNotesListBinding
import java.util.Locale

class NotesListFragment : Fragment() {

    private var _binding: FragmentNotesListBinding? = null
    private val binding get() = _binding!!

    private var textToSpeech: TextToSpeech? = null

    private val viewModel: NotesViewModel by viewModels {
        NotesViewModelFactory((requireActivity().application as NotesApplication).repository)
    }

    private val args: NotesListFragmentArgs by navArgs()

    private lateinit var adapter: NotesAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentNotesListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // "ახალი ფუნქციონალი" — ტექსტი-ხმაში გარდაქმნა (Text-to-Speech)
        textToSpeech = TextToSpeech(requireContext()) { status ->
            if (status == TextToSpeech.SUCCESS) {
                textToSpeech?.language = Locale("ka", "GE").let {
                    if (textToSpeech?.isLanguageAvailable(it) == TextToSpeech.LANG_AVAILABLE) it
                    else Locale.getDefault()
                }
            }
        }

        adapter = NotesAdapter(
            onItemClick = { note ->
                val action = NotesListFragmentDirections
                    .actionNotesListFragmentToAddEditNoteFragment(note.id)
                findNavController().navigate(action)
            },
            onFavoriteClick = { note -> viewModel.toggleFavorite(note) },
            onDeleteClick = { note -> viewModel.deleteNote(note) },
            onSpeakClick = { note -> speak(note) }
        )

        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = adapter

        viewModel.setFilter(args.showFavoritesOnly)

        viewModel.notes.observe(viewLifecycleOwner) { notes ->
            adapter.submitList(notes)
            binding.tvEmpty.visibility = if (notes.isEmpty()) View.VISIBLE else View.GONE
        }

        binding.fabAdd.setOnClickListener {
            val action = NotesListFragmentDirections
                .actionNotesListFragmentToAddEditNoteFragment(-1)
            findNavController().navigate(action)
        }
    }

    private fun speak(note: Note) {
        val text = "${note.title}. ${note.content}"
        textToSpeech?.speak(text, TextToSpeech.QUEUE_FLUSH, null, note.id.toString())
    }

    override fun onDestroyView() {
        super.onDestroyView()
        textToSpeech?.stop()
        textToSpeech?.shutdown()
        textToSpeech = null
        _binding = null
    }
}
