package com.example.project

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.progressindicator.LinearProgressIndicator

data class Branch(val name: String, val raised: Int, val goal: Int)

data class SchoolSlide(
    val name: String,
    val percentRaised: Int,
    val branches: List<Branch>
)

class SchoolSlideAdapter(private val slides: List<SchoolSlide>) :
    RecyclerView.Adapter<SchoolSlideAdapter.VH>() {

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val name: TextView = v.findViewById(R.id.tvSchoolName)
        val raised: TextView = v.findViewById(R.id.tvRaised)
        val progress: LinearProgressIndicator = v.findViewById(R.id.progress)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_school_slide, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val s = slides[position]
        holder.name.text = s.name
        holder.progress.progress = s.percentRaised
        holder.raised.text = "${s.percentRaised}% raised"
    }

    override fun getItemCount() = slides.size
}