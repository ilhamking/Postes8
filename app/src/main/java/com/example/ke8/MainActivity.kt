package com.example.ke8

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.ke8.databinding.ActivityMainBinding
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class MainActivity : AppCompatActivity(), BookAdapter.OnItemClickListener {

    private lateinit var booksRef : DatabaseReference
    private lateinit var binding: ActivityMainBinding
    private val bookList = mutableListOf<Book>()
    private lateinit var adapter: BookAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)


        adapter = BookAdapter(bookList, this)
        binding.rvBooks.layoutManager = LinearLayoutManager(this)

        binding.rvBooks.adapter = adapter

        booksRef = FirebaseDatabase.getInstance().getReference("books")

        fetchData()
        setupAddButton()
    }

    private fun fetchData() {
        booksRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                bookList.clear()
                for (data in snapshot.children) {
                    val book = data.getValue(Book::class.java)
                    book?.id = data.key
                    book?.let { bookList.add(it) }
                }


                bookList.sortWith(compareBy<Book> { it.isCompleted }.thenBy { it.releaseDate })


                if (bookList.isEmpty()) {
                    binding.rvBooks.visibility = View.GONE
                    binding.layoutEmptyState.visibility = View.VISIBLE
                } else {
                    binding.rvBooks.visibility = View.VISIBLE
                    binding.layoutEmptyState.visibility = View.GONE

                    adapter.notifyDataSetChanged()
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@MainActivity, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun setupAddButton() {
        binding.fabAddBooks.setOnClickListener {
            AddBookDialog(this, booksRef).show()
        }
    }


    override fun onEditClick(book: Book) {
        AddBookDialog(this, booksRef, book).show()
    }

    override fun onDeleteClick(book: Book) {
        book.id?.let { id ->
            booksRef.child(id).removeValue()
                .addOnSuccessListener {
                    Snackbar.make(binding.root, "Tugas dihapus", Snackbar.LENGTH_LONG)
                        .setAnchorView(binding.fabAddBooks)
                        .show()
                }
        }
    }

    override fun onTaskCompletionChanged(book: Book, isDone: Boolean) {
        book.id?.let { id ->

            booksRef.child(id).child("completed").setValue(isDone)
                .addOnSuccessListener {
                }
        }
    }
}