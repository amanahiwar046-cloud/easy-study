package com.example

import com.example.data.EducationBoard
import com.example.data.StudyCatalog
import com.example.data.StudyMedium
import org.junit.Assert.assertEquals
import org.junit.Test

class StudyCatalogTest {

  @Test
  fun `buildQuestionPaperQuery formats specific year query`() {
    val query =
      StudyCatalog.buildQuestionPaperQuery(
        board = EducationBoard.MP_BOARD,
        medium = StudyMedium.HINDI,
        className = "Class 10",
        subject = "  Maths ",
        year = "2026",
      )
    assertEquals(
      "MP Board Hindi Medium Class 10 Maths 2026 question paper PDF",
      query,
    )
  }

  @Test
  fun `buildQuestionPaperQuery formats all years query`() {
    val query =
      StudyCatalog.buildQuestionPaperQuery(
        board = EducationBoard.CBSE,
        medium = StudyMedium.ENGLISH,
        className = "Class 12",
        subject = "Physics",
        year = "All Years",
      )
    assertEquals(
      "CBSE English Medium Class 12 Physics previous year question paper PDF",
      query,
    )
  }
}
