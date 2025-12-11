package com.example.zd7_v4

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.zd7_v4.LibraryDatabase
import com.example.zd7_v4.Book
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import com.example.zd7_v4.Section
import com.example.zd7_v4.LoanWithDetails
import androidx.lifecycle.ViewModelProvider

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = LibraryDatabase.getDatabase(application).libraryDao()

    private val _books = MutableLiveData<List<Book>>()
    val books: LiveData<List<Book>> = _books

    private val _sections = MutableLiveData<List<Section>>()
    val sections: LiveData<List<Section>> = _sections

    private val _readers = MutableLiveData<List<Reader>>()
    val readers: LiveData<List<Reader>> = _readers

    private val _availableBooks = MutableLiveData<List<Book>>()
    val availableBooks: LiveData<List<Book>> = _availableBooks

    init {
        loadBooks()
        loadSections()
    }

    private fun loadBooks() {
        viewModelScope.launch {
            _books.postValue(dao.getAllBooks())
        }
    }

    private fun loadSections() {
        viewModelScope.launch {
            _sections.postValue(dao.getAllSections())
        }
    }

    fun loadReaders() {
        viewModelScope.launch {
            _readers.postValue(dao.getAllReaders())
        }
    }

    fun loadAvailableBooks() {
        viewModelScope.launch {
            val allBooks = dao.getAllBooks()
            val activeLoans = dao.getActiveLoans()
            val loanedBookIds = activeLoans.map { it.bookId }.toSet()
            val available = allBooks.filter { !it.isElectronic && !loanedBookIds.contains(it.id) }
            _availableBooks.postValue(available)
        }
    }

    fun deleteBook(id: Int) {
        viewModelScope.launch {
            dao.deleteBookById(id)
            loadBooks()
        }
    }

    suspend fun isReaderBanned(readerId: Int): Boolean {
        val loans = dao.getActiveLoans().filter { it.readerId == readerId }
        val now = System.currentTimeMillis()
        return loans.any { loan ->
            val daysOverdue = if (now > loan.dueDate) (now - loan.dueDate) / (24 * 60 * 60 * 1000) else 0L
            daysOverdue > 60
        }
    }

    fun getLoansWithPenalty(): LiveData<List<LoanWithDetails>> {
        val result = MutableLiveData<List<LoanWithDetails>>()
        viewModelScope.launch {
            val loans = dao.getActiveLoans()
            val books = dao.getAllBooks().associateBy { it.id }
            val readersMap = dao.getAllReaders().associateBy { it.id }
            val now = System.currentTimeMillis()
            val enriched = loans.map { loan ->
                val book = books[loan.bookId]
                val reader = readersMap[loan.readerId]
                val daysOverdue = if (now > loan.dueDate) {
                    (now - loan.dueDate) / (24 * 60 * 60 * 1000)
                } else 0L
                LoanWithDetails(
                    loan = loan,
                    bookTitle = book?.title ?: "Неизвестно",
                    readerName = reader?.name ?: "Неизвестно",
                    daysOverdue = daysOverdue,
                    currentPenalty = (daysOverdue * 10).toInt(),
                    isCurrentlyBanned = daysOverdue > 60
                )
            }
            result.postValue(enriched)
        }
        return result
    }
}