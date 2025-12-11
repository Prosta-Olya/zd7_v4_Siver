package com.example.zd7_v4

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.*

@Dao
interface LibraryDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBook(book: Book): Long

    @Insert
    suspend fun insertAuthor(author: Author)

    @Insert
    suspend fun insertSection(section: Section)

    @Insert
    suspend fun insertReader(reader: Reader)

    @Insert
    suspend fun insertLoan(loan: BookLoan)

    @Query("SELECT * FROM books")
    suspend fun getAllBooks(): List<Book>

    @Query("SELECT * FROM books WHERE sectionId = :sectionId")
    suspend fun getBooksBySection(sectionId: Int): List<Book>

    @Query("SELECT * FROM sections")
    suspend fun getAllSections(): List<Section>

    @Query("SELECT * FROM readers")
    suspend fun getAllReaders(): List<Reader>

    @Query("SELECT * FROM authors")
    suspend fun getAllAuthors(): List<Author>

    @Query("SELECT * FROM book_loans WHERE isReturned = 0")
    suspend fun getActiveLoans(): List<BookLoan>

    @Query("UPDATE book_loans SET returnDate = :returnDate, isReturned = 1 WHERE id = :loanId")
    suspend fun updateReturnDate(loanId: Int, returnDate: Long)

    @Delete
    suspend fun deleteBook(book: Book)

    @Query("DELETE FROM books WHERE id = :id")
    suspend fun deleteBookById(id: Int)

    @Update
    suspend fun updateBook(book: Book)

    @Delete
    suspend fun deleteReader(reader: Reader)

    @Update
    suspend fun updateReader(reader: Reader)
}