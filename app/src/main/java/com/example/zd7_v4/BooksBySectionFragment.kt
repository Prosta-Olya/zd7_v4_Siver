package com.example.zd7_v4

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.zd7_v4.LibraryDatabase
import com.example.zd7_v4.databinding.FragmentBooksBySectionBinding
import com.example.zd7_v4.BookAdapter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch


class BooksBySectionFragment : Fragment() {

    private var _binding: FragmentBooksBySectionBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: BookAdapter

    companion object {
        private const val ARG_SECTION_ID = "section_id"
        fun newInstance(sectionId: Int): BooksBySectionFragment {
            val fragment = BooksBySectionFragment()
            val args = Bundle().apply {
                putInt(ARG_SECTION_ID, sectionId)
            }
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBooksBySectionBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val sectionId = arguments?.getInt(ARG_SECTION_ID) ?: 1

        adapter = BookAdapter(
            onBookClick = { },
            onEditClick = { }
        )

        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = this@BooksBySectionFragment.adapter
        }

        loadBooks(sectionId)
    }

    private fun loadBooks(sectionId: Int) {
        CoroutineScope(Dispatchers.IO).launch {
            val dao = LibraryDatabase.getDatabase(requireContext()).libraryDao()
            val books = dao.getBooksBySection(sectionId)
            requireActivity().runOnUiThread {
                adapter.submitList(books)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}