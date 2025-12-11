package com.example.zd7_v4

import android.app.Application
import com.example.zd7_v4.LibraryDatabase
import com.example.zd7_v4.Author
import com.example.zd7_v4.Book
import com.example.zd7_v4.Reader
import com.example.zd7_v4.Section
import com.example.zd7_v4.BookLoan
import com.example.zd7_v4.AuthManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class LibraryApp : Application() {

    override fun onCreate() {
        super.onCreate()
        if (!AuthManager.isLoggedIn(this)) {
            initDemoData()
        }
    }

    private fun initDemoData() {
        CoroutineScope(Dispatchers.IO).launch {
            val db = LibraryDatabase.getDatabase(this@LibraryApp)
            val dao = db.libraryDao()

            dao.insertSection(Section(1, "Художественная литература"))
            dao.insertSection(Section(2, "Наука"))

            dao.insertAuthor(Author(1, "Л.Н. Толстой"))
            dao.insertAuthor(Author(2, "С. Хокинг"))

            dao.insertBook(Book(title = "Война и мир", authorId = 1, sectionId = 1, isElectronic = false))
            dao.insertBook(Book(title = "Краткая история времени", authorId = 2, sectionId = 2, isElectronic = true))

            dao.insertReader(Reader(1, "Иван Иванов", "ivan@example.com"))

            val now = System.currentTimeMillis()
            val issueDate = now - 70 * 24 * 60 * 60 * 1000
            val dueDate = now - 56 * 24 * 60 * 60 * 1000
            dao.insertLoan(BookLoan(bookId = 1, readerId = 1, issueDate = issueDate, dueDate = dueDate))
        }
    }
}