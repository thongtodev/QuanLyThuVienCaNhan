package com.example.quanlythuviencanhan

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.TextView

class AdapterBookView(
    context: Context,
    private val res: Int,
    private val ds: MutableList<BookWithTheLoai>,
    private val statusMap: Map<Int, Int> = emptyMap() // ✅ bookId -> trangThaiDoc (theo user_books)
) : ArrayAdapter<BookWithTheLoai>(context, res, ds) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView ?: LayoutInflater.from(context).inflate(res, parent, false)

        val tvTitle = view.findViewById<TextView>(R.id.tvTitle)
        val tvAuthor = view.findViewById<TextView>(R.id.tvAuthor)
        val tvYear = view.findViewById<TextView>(R.id.tvYear)
        val tvDesc = view.findViewById<TextView>(R.id.tvDesc)
        val tvTheLoai = view.findViewById<TextView>(R.id.tvTheLoai)

        // ✅ để tránh crash nếu item layout nào đó không có tvTrangThai
        val tvTrangThai = view.findViewById<TextView?>(R.id.tvTrangThai)

        val item = ds[position]
        val book = item.book
        val tenTL = item.theLoai?.tenTheLoai ?: "Chưa có / đã bị xoá"

        tvTitle.text = book.tenSach
        tvAuthor.text = "Tác giả: ${book.tacGia}"
        tvYear.text = "Năm XB: ${book.namXuatBan}"
        tvDesc.text = "Mô tả: ${book.moTa}"
        tvTheLoai.text = "Thể loại: $tenTL"

        // ✅ Hiển thị trạng thái theo từng user (lấy từ statusMap)
        tvTrangThai?.let { tv ->
            val status = statusMap[book.id] ?: 0
            when (status) {
                0 -> {
                    tv.text = "Chưa đọc"
                    tv.setBackgroundResource(R.drawable.bg_status_unread)
                }
                1 -> {
                    tv.text = "Đang đọc"
                    tv.setBackgroundResource(R.drawable.bg_status_reading)
                }
                2 -> {
                    tv.text = "Đã đọc"
                    tv.setBackgroundResource(R.drawable.bg_status_done)
                }
                else -> {
                    tv.text = "Không rõ"
                    tv.setBackgroundResource(R.drawable.bg_status_unread)
                }
            }
        }

        return view
    }
}
