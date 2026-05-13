package com.example.dailyquest.ui

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.dailyquest.data.LongTermGoal
import com.example.dailyquest.databinding.ItemLongGoalBinding
import com.example.dailyquest.utils.DateUtils

class LongGoalAdapter(
    private val onComplete: (LongTermGoal) -> Unit,
    private val onDelete: (LongTermGoal) -> Unit
) : ListAdapter<LongTermGoal, LongGoalAdapter.VH>(DIFF) {

    inner class VH(val b: ItemLongGoalBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemLongGoalBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) {
        val goal = getItem(position)
        val today = DateUtils.today()
        val done = goal.completedDate == today
        val day = DateUtils.dayNumber(goal.startDate)
        val total = DateUtils.totalDays(goal.startDate, goal.targetDate)

        holder.b.tvTitle.text = goal.title
        holder.b.tvProgress.text = "第 $day 天 / 共 $total 天"
        holder.b.cbDone.isChecked = done
        applyStrike(holder.b.tvTitle, done)

        holder.b.cbDone.setOnClickListener { if (!done) onComplete(goal) }
        holder.b.root.setOnClickListener { if (!done) onComplete(goal) }
        holder.b.btnDelete.setOnClickListener { onDelete(goal) }
    }

    private fun applyStrike(tv: android.widget.TextView, strike: Boolean) {
        tv.paintFlags = if (strike) {
            tv.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
        } else {
            tv.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
        }
    }

    companion object {
        val DIFF = object : DiffUtil.ItemCallback<LongTermGoal>() {
            override fun areItemsTheSame(a: LongTermGoal, b: LongTermGoal) = a.id == b.id
            override fun areContentsTheSame(a: LongTermGoal, b: LongTermGoal) = a == b
        }
    }
}
