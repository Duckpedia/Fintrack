package com.example.fintrack.ui.home

import android.content.res.ColorStateList
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.fintrack.R
import com.example.fintrack.data.Transaction
import com.example.fintrack.data.TransactionRepository
import com.example.fintrack.ui.calendar.AddTransactionFragment
import com.google.android.material.button.MaterialButton
import java.time.format.TextStyle
import java.util.*

class AllTransactionsFragment : Fragment(R.layout.fragment_all_transactions) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        view.findViewById<MaterialButton>(R.id.btnBack).setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        val rv = view.findViewById<RecyclerView>(R.id.rvAllTransactions)
        rv.layoutManager = LinearLayoutManager(requireContext())
        
        val allTrans = TransactionRepository.all().sortedByDescending { it.date.toEpochDay() }
        rv.adapter = AllTransAdapter(allTrans) { trans ->
            val fragment = AddTransactionFragment.newInstance(trans.date, trans.id)
            parentFragmentManager.beginTransaction()
                .replace(R.id.container, fragment)
                .addToBackStack(null)
                .commit()
        }
    }
    class AllTransAdapter(
        private val list: List<Transaction>,
        private val onItemClick: (Transaction) -> Unit
    ) : RecyclerView.Adapter<AllTransAdapter.VH>() {
        
        class VH(v: View) : RecyclerView.ViewHolder(v) {
            val typeColor: View = v.findViewById(R.id.typeColor)
            val titleText: TextView = v.findViewById(R.id.titleText)
            val amountText: TextView = v.findViewById(R.id.amountText)
            val dateText: TextView = v.findViewById(R.id.dateText)
            val repeatText: TextView = v.findViewById(R.id.repeatText)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
            VH(LayoutInflater.from(parent.context).inflate(R.layout.item_transaction, parent, false))

        override fun onBindViewHolder(holder: VH, position: Int) {
            val trans = list[position]
            holder.typeColor.backgroundTintList = ColorStateList.valueOf(trans.category.color)
            holder.titleText.text = trans.title
            holder.amountText.text = String.format("%s%.2f €", if (trans.amount > 0) "+" else "", trans.amount)
            holder.dateText.text = String.format("%d %s", trans.date.dayOfMonth, trans.date.month.getDisplayName(TextStyle.SHORT, Locale.getDefault()))
            holder.repeatText.visibility = if (trans.isRepeating) View.VISIBLE else View.GONE
            
            holder.itemView.setOnClickListener { onItemClick(trans) }
        }

        override fun getItemCount() = list.size
    }
}
