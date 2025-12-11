package com.example.zd7_v4

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.navigation.fragment.navArgs
import com.example.zd7_v4.LibraryDatabase
import com.example.zd7_v4.Book
import com.example.zd7_v4.databinding.FragmentEditBookBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import android.widget.Toast
import androidx.navigation.fragment.findNavController
import kotlinx.coroutines.launch
import androidx.navigation.fragment.findNavController
import kotlinx.coroutines.launch

class EditBookFragment : Fragment() {

    private var _binding: FragmentEditBookBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEditBookBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val bookId = arguments?.getInt("bookId")
        if (bookId == null) {
            Toast.makeText(context, "Ошибка: ID книги не передан", Toast.LENGTH_SHORT).show()
            findNavController().popBackStack()
            return
        }

        CoroutineScope(Dispatchers.IO).launch {
            val dao = LibraryDatabase.getDatabase(requireContext()).libraryDao()
            val book = dao.getAllBooks().find { it.id == bookId }

            if (book != null) {
                requireActivity().runOnUiThread {
                    binding.etTitle.setText(book.title)
                    binding.switchElectronic.isChecked = book.isElectronic

                    binding.btnSave.setOnClickListener {
                        val newTitle = binding.etTitle.text.toString().trim()
                        if (newTitle.isEmpty()) {
                            binding.etTitle.error = "Введите название"
                            return@setOnClickListener
                        }

                        val updatedBook = book.copy(
                            title = newTitle,
                            isElectronic = binding.switchElectronic.isChecked
                        )

                        CoroutineScope(Dispatchers.IO).launch {
                            dao.updateBook(updatedBook)
                            requireActivity().runOnUiThread {
                                Toast.makeText(context, "Сохранено", Toast.LENGTH_SHORT).show()
                                findNavController().popBackStack()
                            }
                        }
                    }
                }
            } else {
                requireActivity().runOnUiThread {
                    Toast.makeText(context, "Книга не найдена", Toast.LENGTH_SHORT).show()
                    findNavController().popBackStack()
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}