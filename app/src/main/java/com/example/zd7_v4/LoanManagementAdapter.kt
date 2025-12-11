package com.example.zd7_v4

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.zd7_v4.databinding.ItemLoanManagementBinding

class LoanManagementAdapter(
    private val onReturnClick: (Int) -> Unit
) : ListAdapter<LoanWithDetails, LoanManagementAdapter.LoanViewHolder>(LoanDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LoanViewHolder {
        val binding = ItemLoanManagementBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return LoanViewHolder(binding)
    }

    override fun onBindViewHolder(holder: LoanViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class LoanViewHolder(private val binding: ItemLoanManagementBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(item: LoanWithDetails) {
            binding.tvBook.text = item.bookTitle
            binding.tvDays.text = "${item.daysOverdue} дней просрочки"
            binding.tvPenalty.text = "Штраф: ${item.currentPenalty} руб."
            binding.tvStatus.text = if (item.isCurrentlyBanned) "ЗАПРЕЩЕНО" else "Разрешено"

            binding.btnReturn.setOnClickListener {
                onReturnClick(item.loan.id)
            }

            binding.btnReturn.isVisible = !item.loan.isReturned
        }
    }

    class LoanDiffCallback : DiffUtil.ItemCallback<LoanWithDetails>() {
        override fun areItemsTheSame(oldItem: LoanWithDetails, newItem: LoanWithDetails): Boolean =
            oldItem.loan.id == newItem.loan.id

        override fun areContentsTheSame(oldItem: LoanWithDetails, newItem: LoanWithDetails): Boolean =
            oldItem == newItem
    }
}