package com.example.ke8

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.ke8.databinding.ItemBookBinding

class BookAdapter(
    private val books: List<Book>,
    private val listener: OnItemClickListener
) : RecyclerView.Adapter<BookAdapter.BookViewHolder>() {

    interface OnItemClickListener {
        fun onEditClick(book: Book)
        fun onDeleteClick(book: Book)
        fun onTaskCompletionChanged(book: Book, isDone: Boolean)
    }

    inner class BookViewHolder(private val binding: ItemBookBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(book: Book){
            binding.tvTitle.text = book.title
            binding.tvRelease.text = book.releaseDate

            binding.cbTask.setOnCheckedChangeListener(null)
            binding.cbTask.isChecked = book.isCompleted

            if (book.isCompleted) {
                binding.tvTitle.paintFlags = binding.tvTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                binding.tvTitle.alpha = 0.5f
                binding.tvDescription.alpha = 0.5f
                binding.tvRelease.alpha = 0.5f
            } else {
                binding.tvTitle.paintFlags = binding.tvTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
                binding.tvTitle.alpha = 1.0f
                binding.tvDescription.alpha = 1.0f
                binding.tvRelease.alpha = 1.0f
            }

            if (book.description.isNullOrEmpty()) {
                binding.tvDescription.visibility = View.GONE
            } else {
                binding.tvDescription.visibility = View.VISIBLE
                binding.tvDescription.text = book.description
            }

            binding.cbTask.setOnCheckedChangeListener { _, isChecked ->
                listener.onTaskCompletionChanged(book, isChecked)
            }

            binding.root.setOnClickListener {
                listener.onEditClick(book)
            }

            binding.btnDelete.setOnClickListener {
                listener.onDeleteClick(book)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookViewHolder {
        val binding = ItemBookBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return BookViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BookViewHolder, position: Int) {
        val book = books[position]
        holder.bind(book)
    }

    override fun getItemCount() = books.size
}