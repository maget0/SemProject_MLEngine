package com.example.project

data class Campaign(
    val id: Int,
    val name: String,
    val goal: Int,
    val raised: Int,
    val donorCount: Int,
    val daysLeft: Int
) {
    val percentRaised: Double get() = raised * 100.0 / goal
    val avgDonation: Double get() = if (donorCount > 0) raised.toDouble() / donorCount else 0.0
    val goalMet: Boolean get() = raised >= goal
}

data class Donation(val userId: String, val campaignId: Int, val amount: Int, val date: String)

// Who is logged in (demo only, replace with real auth later)
object Session {
    var userId: String = "user1"
}

object DonationRepository {
    private val campaigns = listOf(
        Campaign(1, "Amani School Food Contribution", 1_600_000, 1_150_000, 48, 25),
        Campaign(2, "Baraka School Desks Drive", 700_000, 315_000, 14, 40),
        Campaign(3, "Tumaini School Library Fund", 1_000_000, 900_000, 60, 20),
        Campaign(4, "Upendo School Water Project", 500_000, 150_000, 9, 12),
        Campaign(5, "Mwangaza School Textbooks", 500_000, 500_000, 35, 0)
    )

    // newest first
    private val donations = listOf(
        Donation("user1", 2, 7500, "15 Nov 2026"),
        Donation("user1", 4, 2500, "03 Nov 2026"),
        Donation("user2", 3, 4000, "01 Nov 2026"),
        Donation("user1", 1, 5000, "12 Oct 2026"),
        Donation("user1", 5, 10000, "20 Aug 2026")
    )

    /** Only this user's donations, paired with the campaign each went to. */
    fun donationsFor(userId: String): List<Pair<Donation, Campaign>> =
        donations.filter { it.userId == userId }
            .mapNotNull { d -> campaigns.find { it.id == d.campaignId }?.let { d to it } }
}