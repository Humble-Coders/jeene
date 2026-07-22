package com.jeene.app.ui.screens.home.model

/** One card in the "of the Day" pager: either a formula (with a legend) or a quote. */
sealed interface DailyInsight {
    val subject: String
    val date: String

    data class Formula(
        override val subject: String,
        override val date: String,
        val expression: String,
        val legend: List<Pair<String, String>>,
        val topicTitle: String,
        val topicSubtitle: String,
    ) : DailyInsight

    data class Quote(
        override val subject: String,
        override val date: String,
        val text: String,
        val author: String,
    ) : DailyInsight
}

// A small deck the pager cycles through. Content is static for now; a real feed would
// swap this for a repository call keyed by date and exam track.
val dailyInsights: List<DailyInsight> = listOf(
    DailyInsight.Formula(
        subject = "Physics",
        date = "May 7",
        expression = "v = u + at",
        legend = listOf(
            "v" to "Final velocity",
            "u" to "Initial velocity",
            "a" to "Acceleration",
            "t" to "Time",
        ),
        topicTitle = "Kinematics",
        topicSubtitle = "(Motion in a Straight Line)",
    ),
    DailyInsight.Formula(
        subject = "Chemistry",
        date = "May 7",
        expression = "PV = nRT",
        legend = listOf(
            "P" to "Pressure",
            "V" to "Volume",
            "n" to "Moles",
            "T" to "Temperature",
        ),
        topicTitle = "Ideal Gas Law",
        topicSubtitle = "(States of Matter)",
    ),
    DailyInsight.Quote(
        subject = "Motivation",
        date = "May 7",
        text = "Small daily progress adds up to big results.",
        author = "Jeene mentor",
    ),
    DailyInsight.Formula(
        subject = "Biology",
        date = "May 7",
        expression = "A + T,  G + C",
        legend = listOf(
            "A" to "Adenine",
            "T" to "Thymine",
            "G" to "Guanine",
            "C" to "Cytosine",
        ),
        topicTitle = "Base Pairing",
        topicSubtitle = "(Molecular Basis of Inheritance)",
    ),
)
