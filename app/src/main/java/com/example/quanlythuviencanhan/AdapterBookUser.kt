package com.example.quanlythuviencanhan

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView

class AdapterBookUser(
    context: Context,
    private val layoutId: Int,
    private val data: MutableList<BookWithTheLoai>,
    private val statusMap: Map<Int, Int> = emptyMap() // ✅ bookId -> trangThaiDoc (theo user_books)
) : ArrayAdapter<BookWithTheLoai>(context, layoutId, data) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val v = convertView ?: LayoutInflater.from(context).inflate(layoutId, parent, false)
        val item = data[position]

        // ===== bind info cơ bản =====
        v.findViewById<TextView>(R.id.tvTenSach).text = item.book.tenSach
        v.findViewById<TextView>(R.id.tvTacGia).text = "Tác giả: ${item.book.tacGia}"

        val tenTL = item.theLoai?.tenTheLoai ?: "Chưa có"
        v.findViewById<TextView>(R.id.tvTheLoai).text = "Thể loại: $tenTL"

        // ===== bind trạng thái đọc theo user =====
        val tvTrangThai = v.findViewById<TextView?>(R.id.tvTrangThai)
        tvTrangThai?.let { tv ->
            val status = statusMap[item.book.id] ?: 0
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

        return v
    }
}
