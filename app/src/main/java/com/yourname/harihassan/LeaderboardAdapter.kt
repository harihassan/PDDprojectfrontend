package com.yourname.harihassan

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class LeaderboardAdapter(private val athletes: List<Athlete>) : 
    RecyclerView.Adapter<LeaderboardAdapter.ViewHolder>() {
    
    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val rankBadge: TextView = view.findViewById(R.id.tvRank)
        val athleteImage: ImageView = view.findViewById(R.id.ivAthlete)
        val athleteName: TextView = view.findViewById(R.id.tvAthleteName)
        val activityName: TextView = view.findViewById(R.id.tvActivity)
        val score: TextView = view.findViewById(R.id.tvScore)
    }
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_leaderboard, parent, false)
        return ViewHolder(view)
    }
    
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val athlete = athletes[position]
        val context = holder.itemView.context
        val sessionManager = SessionManager(context)
        val currentUserPhone = sessionManager.getPhoneNumber()
        
        holder.rankBadge.text = athlete.rank.toString()
        
        // Highlight current user
        if (athlete.phoneNumber == currentUserPhone) {
            holder.itemView.setBackgroundColor(context.getColor(R.color.light_orange))
            holder.athleteName.text = "${athlete.name} (You)"
        } else {
            holder.itemView.setBackgroundColor(android.graphics.Color.TRANSPARENT)
            holder.athleteName.text = athlete.name
        }
        
        // Load image using Glide
        if (athlete.profilePictureUrl.isNotEmpty()) {
            com.bumptech.glide.Glide.with(context)
                .load(athlete.profilePictureUrl)
                .placeholder(R.drawable.profile_placeholder)
                .error(R.drawable.profile_placeholder)
                .circleCrop()
                .into(holder.athleteImage)
        } else {
            holder.athleteImage.setImageResource(R.drawable.profile_placeholder)
        }
        
        holder.activityName.text = "Level ${athlete.level}"
        holder.score.text = "${athlete.overallPct}%"
        
        // Highlight top 3 with special badge colors
        when (athlete.rank) {
            1 -> {
                holder.rankBadge.setBackgroundResource(R.drawable.rank_badge_top)
                holder.score.setTextColor(context.getColor(R.color.orange))
            }
            2, 3 -> {
                holder.rankBadge.setBackgroundResource(R.drawable.rank_badge_top) // Maybe a different one for silver/bronze?
                holder.score.setTextColor(context.getColor(R.color.orange))
            }
            else -> {
                holder.rankBadge.setBackgroundResource(R.drawable.rank_badge)
                holder.score.setTextColor(context.getColor(android.R.color.black))
            }
        }
    }
    
    override fun getItemCount() = athletes.size
}
