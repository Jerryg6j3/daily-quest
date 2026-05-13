package com.example.dailyquest.ui

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.dailyquest.data.ShortTodo
import com.example.dailyquest.databinding.ItemShortTodoBinding
import com.example.dailyquest.utils.DateUtils

class ShortTodoAdapter(
    private val onToggle: (ShortTodo) -> Unit,
    private val onDelete: (ShortTodo) -> Unit
) : ListAdapter<ShortTodo, ShortTodoAdapter.VH>(DIFF) {

    inner class VH(val b: ItemShortTodoBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemShortTodoBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) {
        val todo = getItem(position)
        val done = todo.completedDate == DateUtils.today()

        holder.b.tvTitle.text = todo.title
        holder.b.cbDone.isChecked = done
        applyStrike(holder.b.tvTitle, done)

        holder.b.cbDone.setOnClickListener { onToggle(todo) }
        holder.b.root.setOnClickListener { onToggle(todo) }
        holder.b.btnDelete.setOnClickListener { onDelete(todo) }
    }

    private fun applyStrike(tv: android.widget.TextView, strike: Boolean) {
        tv.paintFlags = if (strike) {
            tv.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
        } else {
            tv.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
        }
    }

    companion object {
        val DIFF = object : DiffUtil.ItemCallback<ShortTodo>() {
            override fun areItemsTheSame(a: ShortTodo, b: ShortTodo) = a.id == b.id
            override fun areContentsTheSame(a: ShortTodo, b: ShortTodo) = a == b
        }
    }
}
