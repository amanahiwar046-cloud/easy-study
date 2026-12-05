package com.example.data

import android.net.Uri

enum class EducationBoard(val displayName: String, val badgeLabel: String) {
  MP_BOARD("MP Board", "MPBSE"),
  CBSE("CBSE", "CBSE"),
}

enum class StudyMedium(val displayName: String, val shortLabel: String) {
  HINDI("Hindi Medium", "हिन्दी"),
  ENGLISH("English Medium", "English"),
}

object StudyCatalog {
  val classOptions: List<String> = (1..12).map { "Class $it" }

  val yearOptions: List<String> = (2026 downTo 2015).map { it.toString() } + "All Years"

  val quickSubjects: List<String> =
    listOf(
      "Hindi",
      "English",
      "Maths",
      "Science",
      "Social Science",
      "Physics",
      "Chemistry",
      "Biology",
      "Sanskrit",
      "Computer",
    )

  fun buildQuestionPaperQuery(
    board: EducationBoard,
    medium: StudyMedium,
    className: String,
    subject: String,
    year: String,
  ): String {
    val yearPart =
      if (year == "All Years") "previous year question paper" else "$year question paper"
    return listOf(
        board.displayName,
        medium.displayName,
        className,
        subject.trim(),
        yearPart,
        "PDF",
      )
      .joinToString(" ")
  }

  fun buildGoogleSearchUrl(query: String): String =
    "https://www.google.com/search?q=${Uri.encode(query)}"
}

data class RecentSearchItem(
  val query: String,
  val board: String,
  val medium: String,
  val className: String,
  val subject: String,
  val year: String,
  val timestampMillis: Long,
)

data class SavedFormDefaults(
  val board: EducationBoard = EducationBoard.MP_BOARD,
  val medium: StudyMedium = StudyMedium.HINDI,
  val className: String = "Class 10",
  val year: String = "2026",
)
