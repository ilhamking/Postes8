package com.example.ke8

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.LayoutInflater
import android.widget.Toast
import com.example.ke8.databinding.UploadDialogBinding
import com.google.firebase.database.DatabaseReference
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale


class AddBookDialog(
    private val context: Context,
    private val booksRef: DatabaseReference,
    private val bookToEdit: Book? = null
) {

    fun show() {
        val dialogBinding = UploadDialogBinding.inflate(LayoutInflater.from(context))


        if (bookToEdit != null) {

            dialogBinding.tvDialogTitle.text = "Edit Tugas"
            dialogBinding.editTextTitleBook.setText(bookToEdit.title)
            dialogBinding.editTextDesc.setText(bookToEdit.description)
            dialogBinding.editTextRelease.setText(bookToEdit.releaseDate)
        } else {

            dialogBinding.tvDialogTitle.text = "Tambah Tugas Baru"
        }

        dialogBinding.editTextRelease.setOnClickListener {
            val calendar = Calendar.getInstance()

            val year = calendar.get(Calendar.YEAR)
            val month = calendar.get(Calendar.MONTH)
            val day = calendar.get(Calendar.DAY_OF_MONTH)
            val datePickerDialog = DatePickerDialog(context, { _, selectedYear, selectedMonth, selectedDay ->
                val selectedCalendar = Calendar.getInstance()
                selectedCalendar.set(selectedYear, selectedMonth, selectedDay)
                val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                dialogBinding.editTextRelease.setText(dateFormat.format(selectedCalendar.time))
            }, year, month, day)
            datePickerDialog.show()
        }


        val dialogBuilder = AlertDialog.Builder(context)
        dialogBuilder.setView(dialogBinding.root)
        val dialog = dialogBuilder.create()

        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))


        dialogBinding.btnSave.setOnClickListener {
            val title = dialogBinding.editTextTitleBook.text.toString().trim()
            val desc = dialogBinding.editTextDesc.text.toString().trim()
            val release = dialogBinding.editTextRelease.text.toString().trim()

            if (title.isEmpty() || release.isEmpty()) {
                Toast.makeText(context, "Judul dan Deadline wajib diisi!", Toast.LENGTH_SHORT).show()
            } else {
                if (bookToEdit == null) {

                    createNewData(title, desc, release)
                } else {

                    bookToEdit.id?.let { id ->
                        updateData(id, title, desc, release)
                    }
                }
                dialog.dismiss()
            }
        }


        dialogBinding.btnCancel.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun createNewData(title: String, desc: String, release: String) {
        val id = booksRef.push().key
        id?.let {

            val newBook = Book(it, title, desc, release)
            booksRef.child(it).setValue(newBook)
                .addOnSuccessListener {
                    Toast.makeText(context, "Tugas berhasil ditambah!", Toast.LENGTH_SHORT).show()
                }
                .addOnFailureListener { error ->
                    Toast.makeText(context, "Gagal: ${error.message}", Toast.LENGTH_SHORT).show()
                }
        }
    }


    private fun updateData(id: String, title: String, desc: String, release: String) {

        val updatedBook = Book(id, title, desc, release)
        booksRef.child(id).setValue(updatedBook)
            .addOnSuccessListener {
                Toast.makeText(context, "Tugas berhasil diupdate!", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { error ->
                Toast.makeText(context, "Gagal update: ${error.message}", Toast.LENGTH_SHORT).show()
            }
    }
}