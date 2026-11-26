package com.example.project

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class AgentActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_agent)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.agent)) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        val summaryCard = findViewById<View>(R.id.summaryCard)
        val listTitle = findViewById<View>(R.id.tvListTitle)
        val recycler = findViewById<RecyclerView>(R.id.rvDonations)
        val emptyState = findViewById<View>(R.id.emptyState)

        // Only THIS user's donations
        val history = DonationRepository.donationsFor(Session.userId)

        // Never donated -> no prediction possible
        if (history.isEmpty()) {
            summaryCard.visibility = View.GONE
            listTitle.visibility = View.GONE
            recycler.visibility = View.GONE
            emptyState.visibility = View.VISIBLE
            return
        }

        val predictor = CampaignPredictor(this)
        val rows = history.map { (donation, campaign) ->
            DonationRow(donation, campaign, if (campaign.goalMet) null else predictor.predict(campaign))
        }

        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = DonationHistoryAdapter(rows)

        // Summary card
        val inProgress = rows.filter { it.outlook != null }
        val onTrack = inProgress.count { it.outlook!!.onTrack }
        val atRisk = inProgress.size - onTrack
        val met = rows.size - inProgress.size

        findViewById<TextView>(R.id.tvSummary).text =
            if (inProgress.isEmpty()) "All goals met" else "$onTrack of ${inProgress.size} on track"
        findViewById<TextView>(R.id.tvSummarySub).text =
            "$met goal${if (met == 1) "" else "s"} met • $atRisk at risk"
    }
}