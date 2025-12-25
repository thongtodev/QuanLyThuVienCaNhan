package com.example.quanlythuviencanhan

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class AdapterBook(
    private val context: Context,
    private val res: Int,
    private val ds: MutableList<BookWithTheLoai>
) : ArrayAdapter<BookWithTheLoai>(context, res, ds) {

    private val bookDao = AppDatabase.getInstance(context).bookDao()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView ?: LayoutInflater.from(context)
            .inflate(res, parent, false)

        val tvTitle = view.findViewById<TextView>(R.id.tvTitle)
        val tvAuthor = view.findViewById<TextView>(R.id.tvAuthor)
        val tvYear = view.findViewById<TextView>(R.id.tvYear)
        val tvDesc = view.findViewById<TextView>(R.id.tvDesc)
        val tvTheLoai = view.findViewById<TextView>(R.id.tvTheLoai)
        val btnEdit = view.findViewById<Button>(R.id.btnEdit)
        val btnDelete = view.findViewById<Button>(R.id.btnDelete)

        val item = ds[position]
        val book = item.book
        val tenTL = item.theLoai?.tenTheLoai ?: "Chưa có / đã bị xoá"
        tvTitle.text = book.tenSach
        tvAuthor.text = "Tác giả: ${book.tacGia}"
        tvYear.text = "Năm: ${book.namXuatBan}"
        tvDesc.text = "Mô tả: ${book.moTa}"
        tvTheLoai.text = "Thể loại: $tenTL"



        // ===== SỬA =====
        btnEdit.setOnClickListener {
            val intent = Intent(context, MainCrudSach::class.java)
            intent.putExtra("BOOK_ID", book.id)
            context.startActivity(intent)
        }

        // ===== XOÁ =====
        btnDelete.setOnClickListener {
            AlertDialog.Builder(context)
                .setTitle("Xoá sách")
                .setMessage("Bạn có chắc muốn xoá \"${book.tenSach}\"?")
                .setPositiveButton("Xoá") { _, _ ->
                    bookDao.delete(book)
                    ds.removeAt(position)
                    notifyDataSetChanged()
                }
                .setNegativeButton("Huỷ", null)
                .show()
        }

        return view
    }
}
