package com.example.zd7_v4

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.zd7_v4.R
import com.example.zd7_v4.BookAdapter
import com.example.zd7_v4.AuthManager
import com.example.zd7_v4.databinding.FragmentMainLibraryBinding
import androidx.core.os.bundleOf
import com.example.zd7_v4.Book
import android.widget.Toast

class MainLibraryFragment : Fragment() {

    private var _binding: FragmentMainLibraryBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: MainViewModel
    private lateinit var adapter: BookAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMainLibraryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel = ViewModelProvider(this)[MainViewModel::class.java]

        adapter = BookAdapter(
            onBookClick = {  },
            onEditClick = { bookId ->
                val bundle = bundleOf("bookId" to bookId)
                findNavController().navigate(R.id.editBookFragment, bundle)
            }
        )

        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = this@MainLibraryFragment.adapter
        }

        viewModel.books.observe(viewLifecycleOwner) { books ->
            adapter.submitList(books)
        }

        binding.btnMyBooks.setOnClickListener {
            findNavController().navigate(R.id.action_main_to_reader_books)
        }

        if (AuthManager.getUserRole(requireContext()) == "librarian") {
            binding.fabManage.show()
            binding.fabManage.setOnClickListener {
                findNavController().navigate(R.id.action_main_to_manage_books)
            }
        } else {
            binding.fabManage.hide()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}