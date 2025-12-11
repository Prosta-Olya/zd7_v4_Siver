package com.example.zd7_v4

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.navigation.fragment.findNavController
import com.example.zd7_v4.R
import com.example.zd7_v4.LibraryDatabase
import com.example.zd7_v4.Book
import com.example.zd7_v4.databinding.FragmentBookManagerBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import android.widget.Toast
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class BookManagementFragment : Fragment() {
    private var _binding: FragmentBookManagerBinding? = null
    private val binding get() = _binding!!

    private val booksApi: BooksApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://www.googleapis.com/books/v1/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(BooksApi::class.java)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentBookManagerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnAddBook.setOnClickListener {
            val title = binding.etTitle.text.toString().trim()
            val isElectronic = binding.switchElectronic.isChecked
            if (title.isEmpty()) {
                Toast.makeText(context, "Введите название книги", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            CoroutineScope(Dispatchers.IO).launch {
                var coverUrl: String? = null
                var authorName = "Неизвестный автор"

                try {
                    val response = booksApi.searchBooks(title)
                    val firstItem = response.body()?.items?.firstOrNull()
                    coverUrl = firstItem?.volumeInfo?.imageLinks?.thumbnail?.replace("http://", "https://")
                    authorName = firstItem?.volumeInfo?.authors?.firstOrNull() ?: "Неизвестный автор"
                } catch (e: Exception) {
                    e.printStackTrace()
                }

                val dao = LibraryDatabase.getDatabase(requireContext()).libraryDao()
                val existingAuthor = dao.getAllAuthors().find { it.name == authorName }
                val authorId = if (existingAuthor != null) {
                    existingAuthor.id
                } else {
                    val newId = (dao.getAllAuthors().maxOfOrNull { it.id } ?: 0) + 1
                    dao.insertAuthor(Author(newId, authorName))
                    newId
                }

                dao.insertBook(
                    Book(
                        title = title,
                        authorId = authorId,
                        sectionId = 1,
                        isElectronic = isElectronic,
                        coverUrl = coverUrl
                    )
                )

                requireActivity().runOnUiThread {
                    Toast.makeText(context, "Книга добавлена", Toast.LENGTH_SHORT).show()
                    findNavController().popBackStack()
                }
            }
        }

        binding.btnIssueBook.setOnClickListener {
            findNavController().navigate(R.id.action_manage_to_issue_book)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}