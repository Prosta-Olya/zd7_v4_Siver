package com.example.zd7_v4

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.lifecycle.ViewModelProvider
import com.example.zd7_v4.databinding.FragmentIssueBookBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import android.widget.AdapterView

class IssueBookFragment : Fragment() {

    private var _binding: FragmentIssueBookBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: MainViewModel

    private var selectedReader: Reader? = null
    private var selectedBook: Book? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentIssueBookBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel = ViewModelProvider(this)[MainViewModel::class.java]
        loadAvailableBooks()

        binding.btnFindReader.setOnClickListener {
            findReaderByEmail()
        }

        binding.btnIssue.setOnClickListener {
            if (selectedReader == null) {
                showError("Сначала найдите читателя")
                return@setOnClickListener
            }
            if (selectedBook == null) {
                Toast.makeText(context, "Выберите книгу", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            CoroutineScope(Dispatchers.IO).launch {
                val isBanned = viewModel.isReaderBanned(selectedReader!!.id)
                if (isBanned) {
                    requireActivity().runOnUiThread {
                        Toast.makeText(
                            context,
                            "Читатель заблокирован: просрочка > 60 дней",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                    return@launch
                }

                val now = System.currentTimeMillis()
                val dueDate = now + 14 * 24 * 60 * 60 * 1000L
                val loan = BookLoan(
                    bookId = selectedBook!!.id,
                    readerId = selectedReader!!.id,
                    issueDate = now,
                    dueDate = dueDate,
                    isReturned = false
                )

                val dao = LibraryDatabase.getDatabase(requireContext()).libraryDao()
                dao.insertLoan(loan)

                requireActivity().runOnUiThread {
                    Toast.makeText(context, "Книга выдана ${selectedReader!!.name}!", Toast.LENGTH_SHORT).show()
                    requireActivity().onBackPressed()
                }
            }
        }
    }

    private fun findReaderByEmail() {
        val email = binding.etReaderEmail.text.toString().trim()
        if (email.isEmpty()) {
            showError("Введите email читателя")
            return
        }

        CoroutineScope(Dispatchers.IO).launch {
            val readers = LibraryDatabase.getDatabase(requireContext()).libraryDao().getAllReaders()
            val reader = readers.find { it.email == email }

            requireActivity().runOnUiThread {
                if (reader != null) {
                    selectedReader = reader
                    binding.tvSelectedReader.text = "Найден: ${reader.name}"
                    binding.tvSelectedReader.setTextColor(requireContext().getColor(android.R.color.holo_green_dark))
                } else {
                    selectedReader = null
                    showError("Читатель с email '$email' не найден")
                }
            }
        }
    }

    private fun showError(message: String) {
        binding.tvSelectedReader.text = "⚠️ $message"
        binding.tvSelectedReader.setTextColor(requireContext().getColor(android.R.color.holo_red_dark))
    }

    private fun loadAvailableBooks() {
        viewModel.loadAvailableBooks()
        viewModel.availableBooks.observe(viewLifecycleOwner) { books ->
            val titles = books.mapIndexed { index, book -> "${index + 1}. ${book.title}" }
            binding.spinnerBooks.adapter = ArrayAdapter(
                requireContext(),
                android.R.layout.simple_spinner_dropdown_item,
                titles
            )
            binding.spinnerBooks.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(parent: AdapterView<*>, view: View?, pos: Int, id: Long) {
                    selectedBook = viewModel.availableBooks.value?.getOrNull(pos)
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {
                    selectedBook = null
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}