package com.yourname.harihassan

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class CompletedTestsAdapter(private val tests: List<CompletedTest>) : 
    RecyclerView.Adapter<CompletedTestsAdapter.ViewHolder>() {
    
    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val icon: ImageView = view.findViewById(R.id.ivTestIcon)
        val name: TextView = view.findViewById(R.id.tvTestName)
        val date: TextView = view.findViewById(R.id.tvTestDate)
        val score: TextView = view.findViewById(R.id.tvTestScore)
    }
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_completed_test, parent, false)
        return ViewHolder(view)
    }
    
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val test = tests[position]
        
        holder.icon.setImageResource(test.iconRes)
        holder.name.text = test.name
        holder.date.text = test.date
        holder.score.text = String.format("%.1f/10", test.score)
        holder.score.setTextColor(holder.itemView.context.getColor(R.color.orange))
    }
    
    override fun getItemCount() = tests.size
}
