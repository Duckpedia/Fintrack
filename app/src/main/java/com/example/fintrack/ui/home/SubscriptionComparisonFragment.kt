package com.example.fintrack.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.fintrack.R
import com.google.android.material.button.MaterialButton

class SubscriptionComparisonFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_subscription_comparison, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<MaterialButton>(R.id.btnBack).setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        val tvSummary = view.findViewById<TextView>(R.id.tvComparisonSummary)
        tvSummary.text = "Your subscriptions have gone up since the last month."
        
        val tvNew = view.findViewById<TextView>(R.id.tvNewSubs)
        tvNew.text = "Nothing here for now. Check back later for more insights."
    }
}
