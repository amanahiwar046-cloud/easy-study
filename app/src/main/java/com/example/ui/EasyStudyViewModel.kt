package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.EducationBoard
import com.example.data.RecentSearchItem
import com.example.data.RecentSearchRepository
import com.example.data.StudyCatalog
import com.example.data.StudyMedium
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EasyStudyUiState(
  val selectedBoard: EducationBoard = EducationBoard.MP_BOARD,
  val selectedMedium: StudyMedium = StudyMedium.HINDI,
  val selectedClass: String = "Class 10",
  val subjectInput: String = "",
  val selectedYear: String = "2026",
  val isSubjectError: Boolean = false,
  val recentSearches: List<RecentSearchItem> = emptyList(),
) {
  val previewQuery: String?
    get() =
      subjectInput.trim().takeIf { it.isNotEmpty() }?.let { trimmed ->
        StudyCatalog.buildQuestionPaperQuery(
          board = selectedBoard,
          medium = selectedMedium,
          className = selectedClass,
          subject = trimmed,
          year = selectedYear,
        )
      }
}

class EasyStudyViewModel(application: Application) : AndroidViewModel(application) {
  private val repository = RecentSearchRepository(application.applicationContext)

  private val formState = MutableStateFlow(EasyStudyUiState())

  val uiState: StateFlow<EasyStudyUiState> =
    combine(formState, repository.recentSearchesFlow) { form, recents ->
        form.copy(recentSearches = recents)
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = EasyStudyUiState(),
      )

  init {
    viewModelScope.launch {
      val defaults = repository.savedDefaultsFlow.first()
      formState.update { state ->
        state.copy(
          selectedBoard = defaults.board,
          selectedMedium = defaults.medium,
          selectedClass = defaults.className,
          selectedYear = defaults.year,
        )
      }
    }
  }

  fun onBoardSelected(board: EducationBoard) {
    formState.update { it.copy(selectedBoard = board) }
    persistSelection()
  }

  fun onMediumSelected(medium: StudyMedium) {
    formState.update { it.copy(selectedMedium = medium) }
    persistSelection()
  }

  fun onClassSelected(className: String) {
    formState.update { it.copy(selectedClass = className) }
    persistSelection()
  }

  fun onYearSelected(year: String) {
    formState.update { it.copy(selectedYear = year) }
    persistSelection()
  }

  fun onSubjectChanged(subject: String) {
    formState.update { it.copy(subjectInput = subject, isSubjectError = false) }
  }

  fun onQuickSubjectSelected(subject: String) {
    formState.update { it.copy(subjectInput = subject, isSubjectError = false) }
  }

  fun submitSearch(): String? {
    val current = formState.value
    val trimmedSubject = current.subjectInput.trim()
    if (trimmedSubject.isEmpty()) {
      formState.update { it.copy(isSubjectError = true) }
      return null
    }
    val query =
      StudyCatalog.buildQuestionPaperQuery(
        board = current.selectedBoard,
        medium = current.selectedMedium,
        className = current.selectedClass,
        subject = trimmedSubject,
        year = current.selectedYear,
      )
    val item =
      RecentSearchItem(
        query = query,
        board = current.selectedBoard.displayName,
        medium = current.selectedMedium.displayName,
        className = current.selectedClass,
        subject = trimmedSubject,
        year = current.selectedYear,
        timestampMillis = System.currentTimeMillis(),
      )
    viewModelScope.launch { repository.saveSearch(item) }
    return query
  }

  fun loadRecentIntoForm(item: RecentSearchItem) {
    val board =
      EducationBoard.entries.firstOrNull { it.displayName == item.board }
        ?: EducationBoard.MP_BOARD
    val medium =
      StudyMedium.entries.firstOrNull { it.displayName == item.medium } ?: StudyMedium.HINDI
    val className = item.className.takeIf { it in StudyCatalog.classOptions } ?: "Class 10"
    val year = item.year.takeIf { it in StudyCatalog.yearOptions } ?: "2026"
    formState.update {
      it.copy(
        selectedBoard = board,
        selectedMedium = medium,
        selectedClass = className,
        subjectInput = item.subject,
        selectedYear = year,
        isSubjectError = false,
      )
    }
    persistSelection()
  }

  fun removeRecentSearch(query: String) {
    viewModelScope.launch { repository.removeSearch(query) }
  }

  fun clearHistory() {
    viewModelScope.launch { repository.clearHistory() }
  }

  private fun persistSelection() {
    val current = formState.value
    viewModelScope.launch {
      repository.saveFormSelection(
        board = current.selectedBoard,
        medium = current.selectedMedium,
        className = current.selectedClass,
        year = current.selectedYear,
      )
    }
  }

  companion object {
    fun factory(application: Application): ViewModelProvider.Factory =
      object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
          return EasyStudyViewModel(application) as T
        }
      }
  }
}
