package com.example.project

import android.content.res.ColorStateList
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.chip.Chip
import com.google.android.material.progressindicator.LinearProgressIndicator
import kotlin.math.roundToInt

/** outlook is null when the goal is already met (no prediction needed). */
data class DonationRow(val donation: Donation, val campaign: Campaign, val outlook: CampaignOutlook?)

class DonationHistoryAdapter(private val rows: List<DonationRow>) :
    RecyclerView.Adapter<DonationHistoryAdapter.VH>() {

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val campaign: TextView = v.findViewById(R.id.tvCampaign)
        val donation: TextView = v.findViewById(R.id.tvDonation)
        val progress: LinearProgressIndicator = v.findViewById(R.id.progressBar)
        val progressText: TextView = v.findViewById(R.id.tvProgress)
        val status: Chip = v.findViewById(R.id.chipStatus)
        val aiLabel: TextView = v.findViewById(R.id.tvAiLabel)
        val probability: TextView = v.findViewById(R.id.tvProbability)
        val outlook: TextView = v.findViewById(R.id.tvOutlook)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(LayoutInflater.from(parent.context).inflate(R.layout.item_donation_prediction, parent, false))

    override fun getItemCount() = rows.size

    override fun onBindViewHolder(h: VH, position: Int) {
        val row = rows[position]
        val c = row.campaign
        val pct = c.percentRaised.toInt().coerceIn(0, 100)

        h.campaign.text = c.name
        h.donation.text = "You donated KSh ${"%,d".format(row.donation.amount)} • ${row.donation.date}"
        h.progress.progress = pct
        h.progressText.text = "KSh ${"%,d".format(c.raised)} of ${"%,d".format(c.goal)} • $pct%"

        val o = row.outlook
        if (o == null) {
            // Goal met: no AI prediction needed
            style(h.status, "Goal met", "#E8F5E9", "#2E7D32")
            h.progress.setIndicatorColor(Color.parseColor("#2E7D32"))
            h.aiLabel.visibility = View.GONE
            h.probability.visibility = View.GONE
            h.outlook.visibility = View.GONE
        } else {
            style(h.status, "In progress", "#FFF8E1", "#B26A00")
            h.aiLabel.visibility = View.VISIBLE
            h.probability.visibility = View.VISIBLE
            h.outlook.visibility = View.VISIBLE

            h.probability.text = "${(o.probability * 100).roundToInt()}%"
            val color = if (o.onTrack) "#2E7D32" else "#C62828"
            h.outlook.text = if (o.onTrack) "On track" else "At risk"
            h.outlook.setTextColor(Color.parseColor(color))
            h.progress.setIndicatorColor(Color.parseColor(color))
        }
    }

    private fun style(chip: Chip, text: String, bg: String, fg: String) {
        chip.text = text
        chip.chipBackgroundColor = ColorStateList.valueOf(Color.parseColor(bg))
        chip.setTextColor(Color.parseColor(fg))
    }
}