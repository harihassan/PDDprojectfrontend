package com.yourname.harihassan

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class HistoryAdapter(private val assessments: List<Assessment>) : 
    RecyclerView.Adapter<HistoryAdapter.ViewHolder>() {
    
    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val icon: ImageView = view.findViewById(R.id.ivAssessmentIcon)
        val title: TextView = view.findViewById(R.id.tvAssessmentTitle)
        val date: TextView = view.findViewById(R.id.tvAssessmentDate)
        val score: TextView = view.findViewById(R.id.tvAssessmentScore)
        val statusBadge: TextView = view.findViewById(R.id.tvStatusBadge)
    }
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_history, parent, false)
        return ViewHolder(view)
    }
    
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val assessment = assessments[position]
        
        holder.icon.setImageResource(assessment.iconRes)
        holder.title.text = assessment.title
        holder.date.text = "${assessment.date} • ${assessment.details}"
        holder.score.text = "Form Score: ${assessment.score}"
        
        // Set status badge
        holder.statusBadge.text = assessment.status
        if (assessment.status == "Good") {
            holder.statusBadge.setBackgroundResource(R.drawable.badge_good)
            holder.statusBadge.setTextColor(holder.itemView.context.getColor(R.color.green))
        } else {
            holder.statusBadge.setBackgroundResource(R.drawable.badge_improve)
            holder.statusBadge.setTextColor(holder.itemView.context.getColor(android.R.color.holo_orange_dark))
        }

        // Click listener to view details
        holder.itemView.setOnClickListener {
            val context = it.context
            val intent = android.content.Intent(context, AnalysisResultsActivity::class.java)
            intent.putExtra("PUSHUP_COUNT", assessment.pushups)
            intent.putExtra("SQUAT_COUNT", assessment.squats)
            intent.putExtra("JUMP_COUNT", assessment.jumps)
            intent.putExtra("SITUP_COUNT", assessment.situps)
            intent.putExtra("DURATION_MS", assessment.duration.toLong() * 1000L) // Convert back to MS
            intent.putExtra("VALID_FRAMES", (assessment.accuracy / 4)) // Estimated from percentages
            intent.putExtra("IS_HISTORY", true)
            context.startActivity(intent)
        }
    }
    
    override fun getItemCount() = assessments.size
}
