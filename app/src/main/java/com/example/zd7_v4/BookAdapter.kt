package com.example.zd7_v4

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.zd7_v4.Book
import com.example.zd7_v4.databinding.ItemBookBinding
import com.example.zd7_v4.R

class BookAdapter(
    private val onBookClick: (Book) -> Unit,
    private val onEditClick: (Int) -> Unit
) : ListAdapter<Book, BookAdapter.BookViewHolder>(BookDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookViewHolder {
        val binding = ItemBookBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return BookViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BookViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class BookViewHolder(private val binding: ItemBookBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(book: Book) {
            binding.tvTitle.text = book.title
            binding.tvType.text = if (book.isElectronic) "Электронная" else "Бумажная"
            Glide.with(binding.ivCover)
                .load(book.coverUrl)
                .placeholder(R.drawable.ic_book_placeholder)
                .into(binding.ivCover)
            binding.root.setOnClickListener { onBookClick(book) }
            binding.btnEdit.setOnClickListener { onEditClick(book.id) }
        }
    }

    class BookDiffCallback : DiffUtil.ItemCallback<Book>() {
        override fun areItemsTheSame(oldItem: Book, newItem: Book): Boolean = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Book, newItem: Book): Boolean = oldItem == newItem
    }
}