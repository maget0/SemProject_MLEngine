package com.example.project

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.chip.ChipGroup
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator

class HomeActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_home)

        val aiButton = findViewById<Button>(R.id.AIButton)
        aiButton?.setOnClickListener {
            startActivity(Intent(this, AgentActivity::class.java))
        }

        val schools = listOf(
            SchoolSlide("Amani School Food Contribution", 72, listOf(
                Branch("Nairobi Branch", 850000, 1000000),
                Branch("Mombasa Branch", 400000, 600000))),
            SchoolSlide("Baraka School Desks Drive", 45, listOf(
                Branch("Kisumu Branch", 300000, 700000))),
            SchoolSlide("Tumaini School Library Fund", 90, listOf(
                Branch("Nakuru Branch", 900000, 1000000))),
            SchoolSlide("Upendo School Water Project", 30, listOf(
                Branch("Eldoret Branch", 150000, 500000)))
        )

        val pager = findViewById<ViewPager2>(R.id.pager)
        val dots = findViewById<TabLayout>(R.id.dots)
        val chipGroup = findViewById<ChipGroup>(R.id.chipGroup)
        val chipIds = listOf(R.id.chip, R.id.chip1, R.id.chip2, R.id.chip3)

        pager.adapter = SchoolSlideAdapter(schools)
        TabLayoutMediator(dots, pager) { _, _ -> }.attach()

        // tap a chip -> jump to that school
        chipGroup.setOnCheckedStateChangeListener { _, ids ->
            val index = chipIds.indexOf(ids.firstOrNull())
            if (index >= 0) pager.currentItem = index
        }

        // swipe the card -> highlight the matching chip
        pager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                if (position in chipIds.indices) {
                    chipGroup.check(chipIds[position])
                }
            }
        })

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.home)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }
}