package com.example.project

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.exp

data class CampaignOutlook(val probability: Double, val onTrack: Boolean)

class CampaignPredictor(context: Context) {

    private class Tree(
        val left: IntArray, val right: IntArray, val feature: IntArray,
        val threshold: FloatArray, val p1: DoubleArray
    )

    private val features: List<String>
    private val threshold: Double
    private val rfWeight: Double
    private val mean: DoubleArray
    private val scale: DoubleArray
    private val coef: DoubleArray
    private val intercept: Double
    private val trees: List<Tree>

    init {
        val text = context.assets.open("campaign_model.json").bufferedReader().use { it.readText() }
        val json = JSONObject(text)

        val f = json.getJSONArray("features")
        features = List(f.length()) { f.getString(it) }
        threshold = json.getDouble("threshold")
        rfWeight = json.getDouble("rf_weight")

        val lr = json.getJSONObject("lr")
        mean = lr.getJSONArray("mean").toDoubles()
        scale = lr.getJSONArray("scale").toDoubles()
        coef = lr.getJSONArray("coef").toDoubles()
        intercept = lr.getDouble("intercept")

        val t = json.getJSONArray("trees")
        trees = List(t.length()) {
            val o = t.getJSONObject(it)
            Tree(
                o.getJSONArray("left").toInts(), o.getJSONArray("right").toInts(),
                o.getJSONArray("feature").toInts(), o.getJSONArray("threshold").toFloats(),
                o.getJSONArray("p1").toDoubles()
            )
        }
    }

    fun predict(c: Campaign): CampaignOutlook {
        val values = mapOf(
            "percent_raised" to c.percentRaised.coerceIn(0.0, 100.0),
            "donor_count" to c.donorCount.toDouble(),
            "days_left" to c.daysLeft.toDouble(),
            "avg_donation" to c.avgDonation
        )
        val x = DoubleArray(features.size) { values.getValue(features[it]) }

        // Logistic regression
        var z = intercept
        for (i in x.indices) z += coef[i] * (x[i] - mean[i]) / scale[i]
        val lrProb = 1.0 / (1.0 + exp(-z))

        // Random forest: average of each tree's leaf probability
        var rfSum = 0.0
        for (tree in trees) {
            var node = 0
            while (tree.left[node] != -1) {
                node = if (x[tree.feature[node]].toFloat() <= tree.threshold[node])
                    tree.left[node] else tree.right[node]
            }
            rfSum += tree.p1[node]
        }
        val rfProb = rfSum / trees.size

        // Blend, same as Colab
        val p = (rfWeight * rfProb + (1 - rfWeight) * lrProb).coerceIn(0.0, 1.0)
        return CampaignOutlook(p, p >= threshold)
    }
}

private fun JSONArray.toDoubles() = DoubleArray(length()) { getDouble(it) }
private fun JSONArray.toInts() = IntArray(length()) { getInt(it) }
private fun JSONArray.toFloats() = FloatArray(length()) { getDouble(it).toFloat() }