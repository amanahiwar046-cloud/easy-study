package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.ManageSearch
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.EducationBoard
import com.example.data.RecentSearchItem
import com.example.data.StudyCatalog
import com.example.data.StudyMedium
import com.example.ui.theme.LocalBrandColors

@Composable
fun EasyStudyHomeScreen(
  uiState: EasyStudyUiState,
  onBoardSelected: (EducationBoard) -> Unit,
  onMediumSelected: (StudyMedium) -> Unit,
  onClassSelected: (String) -> Unit,
  onSubjectChanged: (String) -> Unit,
  onQuickSubjectSelected: (String) -> Unit,
  onYearSelected: (String) -> Unit,
  onSearchSubmit: () -> Unit,
  onRecentClick: (RecentSearchItem) -> Unit,
  onRecentFillClick: (RecentSearchItem) -> Unit,
  onRecentRemove: (String) -> Unit,
  onClearHistory: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val scrollState = rememberScrollState()
  val subjectFocusRequester = remember { FocusRequester() }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    contentWindowInsets = WindowInsets(0, 0, 0, 0),
  ) { innerPadding ->
    Column(
      modifier =
        Modifier.fillMaxSize()
          .padding(innerPadding)
          .verticalScroll(scrollState)
          .navigationBarsPadding(),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      HeroHeader()

      BoxWithConstraints(
        modifier =
          Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 18.dp),
        contentAlignment = Alignment.TopCenter,
      ) {
        val isWide = maxWidth >= 720.dp

        if (isWide) {
          Row(
            modifier = Modifier.widthIn(max = 1040.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(18.dp),
            verticalAlignment = Alignment.Top,
          ) {
            SearchFormCard(
              uiState = uiState,
              subjectFocusRequester = subjectFocusRequester,
              onBoardSelected = onBoardSelected,
              onMediumSelected = onMediumSelected,
              onClassSelected = onClassSelected,
              onSubjectChanged = onSubjectChanged,
              onQuickSubjectSelected = onQuickSubjectSelected,
              onYearSelected = onYearSelected,
              onSearchSubmit = onSearchSubmit,
              modifier = Modifier.weight(1.15f),
            )
            Column(
              modifier = Modifier.weight(0.85f),
              verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
              RecentSearchesCard(
                recentSearches = uiState.recentSearches,
                onRecentClick = onRecentClick,
                onRecentFillClick = onRecentFillClick,
                onRecentRemove = onRecentRemove,
                onClearHistory = onClearHistory,
              )
              AppFeaturesCard()
            }
          }
        } else {
          Column(
            modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
          ) {
            SearchFormCard(
              uiState = uiState,
              subjectFocusRequester = subjectFocusRequester,
              onBoardSelected = onBoardSelected,
              onMediumSelected = onMediumSelected,
              onClassSelected = onClassSelected,
              onSubjectChanged = onSubjectChanged,
              onQuickSubjectSelected = onQuickSubjectSelected,
              onYearSelected = onYearSelected,
              onSearchSubmit = onSearchSubmit,
            )
            RecentSearchesCard(
              recentSearches = uiState.recentSearches,
              onRecentClick = onRecentClick,
              onRecentFillClick = onRecentFillClick,
              onRecentRemove = onRecentRemove,
              onClearHistory = onClearHistory,
            )
            AppFeaturesCard()
          }
        }
      }

      Text(
        text = stringResource(R.string.footer_tagline),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = Modifier.padding(top = 4.dp, bottom = 24.dp, start = 16.dp, end = 16.dp),
      )
    }
  }
}

@Composable
private fun HeroHeader() {
  val brandColors = LocalBrandColors.current
  val gradient =
    Brush.linearGradient(colors = listOf(brandColors.heroStart, brandColors.heroEnd))

  Box(
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
        .background(gradient)
        .drawBehind {
          drawCircle(
            color = Color.White.copy(alpha = 0.07f),
            radius = size.width * 0.42f,
            center = Offset(size.width * 0.88f, size.height * 0.12f),
          )
          drawCircle(
            color = Color.White.copy(alpha = 0.05f),
            radius = size.width * 0.30f,
            center = Offset(size.width * 0.10f, size.height * 0.85f),
          )
        }
        .statusBarsPadding()
        .padding(horizontal = 20.dp, vertical = 22.dp),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier = Modifier.widthIn(max = 600.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Surface(
        modifier = Modifier.size(96.dp),
        shape = RoundedCornerShape(22.dp),
        color = Color.White,
        shadowElevation = 8.dp,
      ) {
        Image(
          painter = painterResource(id = R.drawable.easy_study_logo),
          contentDescription = stringResource(R.string.logo_content_description),
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize().padding(4.dp).clip(RoundedCornerShape(18.dp)),
        )
      }

      Spacer(modifier = Modifier.height(14.dp))

      Text(
        text = stringResource(R.string.app_name),
        style = MaterialTheme.typography.headlineMedium,
        color = Color.White,
        textAlign = TextAlign.Center,
      )

      Spacer(modifier = Modifier.height(4.dp))

      Text(
        text = stringResource(R.string.hero_subtitle),
        style = MaterialTheme.typography.bodyMedium,
        color = Color.White.copy(alpha = 0.90f),
        textAlign = TextAlign.Center,
      )
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SearchFormCard(
  uiState: EasyStudyUiState,
  subjectFocusRequester: FocusRequester,
  onBoardSelected: (EducationBoard) -> Unit,
  onMediumSelected: (StudyMedium) -> Unit,
  onClassSelected: (String) -> Unit,
  onSubjectChanged: (String) -> Unit,
  onQuickSubjectSelected: (String) -> Unit,
  onYearSelected: (String) -> Unit,
  onSearchSubmit: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val brandColors = LocalBrandColors.current
  val focusManager = LocalFocusManager.current
  val keyboardController = LocalSoftwareKeyboardController.current
  val classListState = rememberLazyListState()
  var yearMenuExpanded by remember { mutableStateOf(false) }

  LaunchedEffect(uiState.selectedClass) {
    val index = StudyCatalog.classOptions.indexOf(uiState.selectedClass)
    if (index >= 0) {
      classListState.animateScrollToItem(index = (index - 1).coerceAtLeast(0))
    }
  }

  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.medium,
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 1.dp,
    shadowElevation = 3.dp,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(modifier = Modifier.padding(18.dp)) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = MaterialTheme.colorScheme.primaryContainer,
        ) {
          Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.padding(8.dp).size(20.dp),
          )
        }
        Text(
          text = stringResource(R.string.section_question_paper_search),
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }

      Spacer(modifier = Modifier.height(16.dp))

      // Board selector
      FieldLabel(text = stringResource(R.string.label_board))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        EducationBoard.entries.forEach { board ->
          val selected = uiState.selectedBoard == board
          SelectableOptionTile(
            label = board.displayName,
            icon = Icons.Rounded.School,
            selected = selected,
            onClick = { onBoardSelected(board) },
            modifier = Modifier.weight(1f).testTag("board_option_${board.name}"),
          )
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      // Medium selector
      FieldLabel(text = stringResource(R.string.label_medium))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        StudyMedium.entries.forEach { medium ->
          val selected = uiState.selectedMedium == medium
          SelectableOptionTile(
            label = medium.displayName,
            icon = Icons.Rounded.Translate,
            selected = selected,
            onClick = { onMediumSelected(medium) },
            modifier = Modifier.weight(1f).testTag("medium_option_${medium.name}"),
          )
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      // Class selector
      FieldLabel(text = stringResource(R.string.label_class))
      LazyRow(
        state = classListState,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(vertical = 2.dp),
      ) {
        items(StudyCatalog.classOptions) { classItem ->
          val selected = uiState.selectedClass == classItem
          FilterChip(
            selected = selected,
            onClick = { onClassSelected(classItem) },
            label = {
              Text(
                text = classItem,
                style = MaterialTheme.typography.labelMedium,
              )
            },
            leadingIcon =
              if (selected) {
                {
                  Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                  )
                }
              } else {
                null
              },
            shape = RoundedCornerShape(10.dp),
            colors =
              FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
              ),
            modifier = Modifier.minimumInteractiveComponentSize().testTag("class_chip_$classItem"),
          )
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      // Subject input + quick picks
      FieldLabel(text = stringResource(R.string.label_subject))
      OutlinedTextField(
        value = uiState.subjectInput,
        onValueChange = onSubjectChanged,
        modifier =
          Modifier.fillMaxWidth()
            .focusRequester(subjectFocusRequester)
            .testTag("subject_input"),
        singleLine = true,
        isError = uiState.isSubjectError,
        placeholder = {
          Text(
            text = stringResource(R.string.placeholder_subject),
            style = MaterialTheme.typography.bodyLarge,
          )
        },
        leadingIcon = {
          Icon(
            imageVector = Icons.Rounded.MenuBook,
            contentDescription = null,
          )
        },
        trailingIcon = {
          if (uiState.subjectInput.isNotEmpty()) {
            IconButton(
              onClick = { onSubjectChanged("") },
              modifier = Modifier.testTag("clear_subject_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = stringResource(R.string.clear_subject_cd),
              )
            }
          }
        },
        supportingText =
          if (uiState.isSubjectError) {
            { Text(text = stringResource(R.string.error_subject_required)) }
          } else {
            null
          },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions =
          KeyboardActions(
            onSearch = {
              keyboardController?.hide()
              focusManager.clearFocus()
              onSearchSubmit()
            }
          ),
        shape = RoundedCornerShape(12.dp),
        colors =
          OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
          ),
      )

      Spacer(modifier = Modifier.height(8.dp))

      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Text(
          text = stringResource(R.string.label_quick_subjects),
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          items(StudyCatalog.quickSubjects) { subject ->
            val isCurrent = uiState.subjectInput.trim().equals(subject, ignoreCase = true)
            SuggestionChip(
              onClick = { onQuickSubjectSelected(subject) },
              label = { Text(text = subject, style = MaterialTheme.typography.labelSmall) },
              shape = RoundedCornerShape(8.dp),
              colors =
                SuggestionChipDefaults.suggestionChipColors(
                  containerColor =
                    if (isCurrent) {
                      MaterialTheme.colorScheme.primaryContainer
                    } else {
                      MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                    },
                  labelColor =
                    if (isCurrent) {
                      MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                      MaterialTheme.colorScheme.onSurface
                    },
                ),
              border = null,
              modifier = Modifier.testTag("quick_subject_$subject"),
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      // Year selector dropdown
      FieldLabel(text = stringResource(R.string.label_year))
      ExposedDropdownMenuBox(
        expanded = yearMenuExpanded,
        onExpandedChange = { yearMenuExpanded = !yearMenuExpanded },
      ) {
        OutlinedTextField(
          value = uiState.selectedYear,
          onValueChange = {},
          readOnly = true,
          modifier =
            Modifier.fillMaxWidth()
              .menuAnchor(MenuAnchorType.PrimaryNotEditable)
              .testTag("year_selector"),
          leadingIcon = {
            Icon(
              imageVector = Icons.Rounded.CalendarToday,
              contentDescription = null,
            )
          },
          trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = yearMenuExpanded) },
          shape = RoundedCornerShape(12.dp),
          colors =
            OutlinedTextFieldDefaults.colors(
              focusedBorderColor = MaterialTheme.colorScheme.primary,
              unfocusedBorderColor = MaterialTheme.colorScheme.outline,
            ),
        )
        ExposedDropdownMenu(
          expanded = yearMenuExpanded,
          onDismissRequest = { yearMenuExpanded = false },
        ) {
          StudyCatalog.yearOptions.forEach { yearOption ->
            DropdownMenuItem(
              text = {
                Text(
                  text = yearOption,
                  fontWeight =
                    if (yearOption == uiState.selectedYear) FontWeight.Bold else FontWeight.Normal,
                )
              },
              onClick = {
                onYearSelected(yearOption)
                yearMenuExpanded = false
              },
              trailingIcon =
                if (yearOption == uiState.selectedYear) {
                  {
                    Icon(
                      imageVector = Icons.Rounded.Check,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.primary,
                    )
                  }
                } else {
                  null
                },
            )
          }
        }
      }

      // Live Query Preview
      AnimatedVisibility(
        visible = uiState.previewQuery != null,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically(),
      ) {
        Surface(
          modifier = Modifier.fillMaxWidth().padding(top = 14.dp),
          shape = RoundedCornerShape(10.dp),
          color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
        ) {
          Text(
            text = uiState.previewQuery.orEmpty(),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
          )
        }
      }

      Spacer(modifier = Modifier.height(18.dp))

      // Primary Search Action
      Button(
        onClick = {
          keyboardController?.hide()
          focusManager.clearFocus()
          if (uiState.subjectInput.trim().isEmpty()) {
            subjectFocusRequester.requestFocus()
          }
          onSearchSubmit()
        },
        modifier = Modifier.fillMaxWidth().height(54.dp).testTag("search_paper_button"),
        shape = RoundedCornerShape(12.dp),
        colors =
          ButtonDefaults.buttonColors(
            containerColor = brandColors.actionButton,
            contentColor = Color.White,
          ),
      ) {
        Icon(
          imageVector = Icons.Rounded.Search,
          contentDescription = null,
          modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = stringResource(R.string.button_search_paper),
          style = MaterialTheme.typography.labelLarge,
        )
      }

      Spacer(modifier = Modifier.height(14.dp))

      // Note banner
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.Top,
        ) {
          Icon(
            imageVector = Icons.Outlined.Info,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 2.dp).size(16.dp),
          )
          Text(
            text = stringResource(R.string.search_note),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
  }
}

@Composable
private fun FieldLabel(text: String) {
  Text(
    text = text,
    style = MaterialTheme.typography.titleSmall,
    color = MaterialTheme.colorScheme.onSurface,
    modifier = Modifier.padding(bottom = 8.dp),
  )
}

@Composable
private fun SelectableOptionTile(
  label: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val containerColor =
    if (selected) {
      MaterialTheme.colorScheme.primaryContainer
    } else {
      MaterialTheme.colorScheme.surface
    }
  val contentColor =
    if (selected) {
      MaterialTheme.colorScheme.onPrimaryContainer
    } else {
      MaterialTheme.colorScheme.onSurface
    }
  val borderColor =
    if (selected) {
      MaterialTheme.colorScheme.primary
    } else {
      MaterialTheme.colorScheme.outline
    }

  Surface(
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .clip(RoundedCornerShape(12.dp))
        .clickable(onClick = onClick),
    shape = RoundedCornerShape(12.dp),
    color = containerColor,
    border = BorderStroke(if (selected) 1.5.dp else 1.dp, borderColor),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center,
    ) {
      Icon(
        imageVector = if (selected) Icons.Rounded.Check else icon,
        contentDescription = null,
        tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(18.dp),
      )
      Spacer(modifier = Modifier.width(6.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        color = contentColor,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun RecentSearchesCard(
  recentSearches: List<RecentSearchItem>,
  onRecentClick: (RecentSearchItem) -> Unit,
  onRecentFillClick: (RecentSearchItem) -> Unit,
  onRecentRemove: (String) -> Unit,
  onClearHistory: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.medium,
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 1.dp,
    shadowElevation = 2.dp,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(modifier = Modifier.padding(18.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.secondaryContainer,
          ) {
            Icon(
              imageVector = Icons.Rounded.History,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSecondaryContainer,
              modifier = Modifier.padding(7.dp).size(18.dp),
            )
          }
          Text(
            text = stringResource(R.string.section_recent_search),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }

        if (recentSearches.isNotEmpty()) {
          TextButton(
            onClick = onClearHistory,
            modifier = Modifier.testTag("clear_recent_button"),
          ) {
            Text(text = stringResource(R.string.recent_search_clear))
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      if (recentSearches.isEmpty()) {
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
              .padding(horizontal = 14.dp, vertical = 14.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.ManageSearch,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            text = stringResource(R.string.recent_search_empty),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      } else {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          recentSearches.forEachIndexed { index, item ->
            RecentSearchRow(
              item = item,
              onClick = { onRecentClick(item) },
              onFillClick = { onRecentFillClick(item) },
              onRemoveClick = { onRecentRemove(item.query) },
              modifier = Modifier.testTag("recent_search_item_$index"),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun RecentSearchRow(
  item: RecentSearchItem,
  onClick: () -> Unit,
  onFillClick: () -> Unit,
  onRemoveClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable(onClick = onClick),
    shape = RoundedCornerShape(12.dp),
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Row(
      modifier = Modifier.padding(start = 12.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        if (item.board.isNotBlank() && item.className.isNotBlank()) {
          Text(
            text = "${item.board} • ${item.className} • ${item.year}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
          )
          Spacer(modifier = Modifier.height(2.dp))
        }
        Text(
          text = item.query,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }

      IconButton(
        onClick = onFillClick,
        modifier = Modifier.minimumInteractiveComponentSize(),
      ) {
        Icon(
          imageVector = Icons.Rounded.EditNote,
          contentDescription = stringResource(R.string.recent_search_fill_cd),
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      IconButton(
        onClick = onRemoveClick,
        modifier = Modifier.minimumInteractiveComponentSize(),
      ) {
        Icon(
          imageVector = Icons.Rounded.Close,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(18.dp),
        )
      }

      Icon(
        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(end = 6.dp).size(18.dp),
      )
    }
  }
}

@Composable
private fun AppFeaturesCard(modifier: Modifier = Modifier) {
  val brandColors = LocalBrandColors.current
  val features =
    listOf(
      stringResource(R.string.feature_boards),
      stringResource(R.string.feature_mediums),
      stringResource(R.string.feature_classes),
      stringResource(R.string.feature_year_search),
    )

  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.medium,
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 1.dp,
    shadowElevation = 2.dp,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(modifier = Modifier.padding(18.dp)) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = MaterialTheme.colorScheme.tertiaryContainer,
        ) {
          Icon(
            imageVector = Icons.Rounded.AutoAwesome,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onTertiaryContainer,
            modifier = Modifier.padding(7.dp).size(18.dp),
          )
        }
        Text(
          text = stringResource(R.string.section_app_features),
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }

      Spacer(modifier = Modifier.height(12.dp))

      features.forEachIndexed { index, feature ->
        Row(
          modifier = Modifier.fillMaxWidth().padding(vertical = 9.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Box(
            modifier =
              Modifier.size(24.dp).clip(CircleShape).background(brandColors.featureCheckBg),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.Check,
              contentDescription = null,
              tint = brandColors.featureCheck,
              modifier = Modifier.size(15.dp),
            )
          }
          Text(
            text = feature,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
        if (index < features.lastIndex) {
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }
      }
    }
  }
}
