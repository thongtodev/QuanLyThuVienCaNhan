package com.example.quanlythuviencanhan

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.*

class AdapterComment(
    private val layoutId: Int,
    private val data: MutableList<CommentWithUser>
) : RecyclerView.Adapter<AdapterComment.VH>() {

    private val fmt = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val tvAvatar: TextView = v.findViewById(R.id.tvAvatar)
        val tvUser: TextView = v.findViewById(R.id.tvCmtUser)
        val tvTime: TextView = v.findViewById(R.id.tvCmtTime)
        val tvContent: TextView = v.findViewById(R.id.tvCmtContent)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(layoutId, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val c = data[position]

        holder.tvUser.text = c.username
        holder.tvTime.text = fmt.format(Date(c.createdAt.toLong()))
        holder.tvContent.text = c.content

        // Avatar chữ cái đầu
        holder.tvAvatar.text = c.username.firstOrNull()?.uppercaseChar()?.toString() ?: "?"
    }

    override fun getItemCount(): Int = data.size

    fun setData(newData: List<CommentWithUser>) {
        data.clear()
        data.addAll(newData)
        notifyDataSetChanged()
    }

    fun addTop(item: CommentWithUser) {
        data.add(0, item)
        notifyItemInserted(0)
    }
}
