package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.LearningRepository
import com.example.model.ModuleId
import com.example.ui.components.DynamicParabolaGraph
import com.example.ui.components.ModuleFooterNav
import com.example.ui.components.ModuleTopBar
import com.example.ui.theme.AmberTertiary
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.Mod6End
import com.example.ui.theme.Mod6Start
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.SuccessGreen
import com.example.viewmodel.LearningUiState

@Composable
fun HotsScreen(
  state: LearningUiState,
  onSelectCase: (Int) -> Unit,
  onRevealHint: (String) -> Unit,
  onAnswerCase: (String, Int) -> Unit,
  onBack: () -> Unit,
  onPrevModule: () -> Unit,
  onNextModule: () -> Unit,
) {
  val cases = LearningRepository.hotsCases
  val currentCase = cases[state.hotsSelectedCaseIndex]
  val selectedAnswer = state.hotsAnswers[currentCase.id]
  val hintShown = currentCase.id in state.hotsRevealedHints
  val isSolved = currentCase.id in state.hotsSolvedIds

  Scaffold(
    topBar = {
      ModuleTopBar(
        moduleNumber = ModuleId.HOTS.numberLabel,
        title = ModuleId.HOTS.title,
        studyTime = state.formattedStudyTime,
        gradientColors = listOf(Mod6Start, Mod6End),
        onBack = onBack,
      )
    },
  ) { innerPadding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
        .navigationBarsPadding()
        .verticalScroll(rememberScrollState())
        .padding(16.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Column(
        modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        // Case Selector & HOTS Score Banner
        Surface(
          shape = RoundedCornerShape(20.dp),
          color = MaterialTheme.colorScheme.surface,
          tonalElevation = 2.dp,
          shadowElevation = 2.dp,
        ) {
          Column(modifier = Modifier.padding(14.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(Icons.Rounded.Psychology, contentDescription = null, tint = Mod6Start)
                Text(
                  text = "Tantangan HOTS (${state.hotsSolvedIds.size}/${cases.size})",
                  style = MaterialTheme.typography.titleMedium,
                )
              }
              Surface(
                shape = RoundedCornerShape(50),
                color = AmberTertiary.copy(alpha = 0.18f),
              ) {
                Text(
                  text = "Skor HOTS: ${state.hotsBestScore}",
                  style = MaterialTheme.typography.labelLarge,
                  fontFamily = MonoFontFamily,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
              }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              cases.forEachIndexed { idx, item ->
                FilterChip(
                  selected = state.hotsSelectedCaseIndex == idx,
                  onClick = { onSelectCase(idx) },
                  label = { Text("Kasus ${idx + 1}") },
                  leadingIcon = if (item.id in state.hotsSolvedIds) {
                    { Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(16.dp)) }
                  } else null,
                  modifier = Modifier.weight(1f),
                )
              }
            }
          }
        }

        // Case Detail Card
        Surface(
          shape = RoundedCornerShape(24.dp),
          color = MaterialTheme.colorScheme.surface,
          tonalElevation = 2.dp,
          shadowElevation = 3.dp,
        ) {
          Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Surface(
              shape = RoundedCornerShape(50),
              color = Mod6Start.copy(alpha = 0.14f),
            ) {
              Text(
                text = currentCase.badge,
                style = MaterialTheme.typography.labelMedium,
                color = Mod6Start,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              )
            }

            Text(
              text = currentCase.title,
              style = MaterialTheme.typography.headlineSmall,
            )

            Text(
              text = currentCase.contextStory,
              style = MaterialTheme.typography.bodyLarge,
              color = MaterialTheme.colorScheme.onSurface,
            )

            DynamicParabolaGraph(
              params = currentCase.graphParams,
              height = 200.dp,
              xRange = currentCase.xRange,
              yRange = currentCase.yRange,
              xAxisLabel = currentCase.xAxisTitle,
              yAxisLabel = currentCase.yAxisTitle,
            )

            Surface(
              shape = RoundedCornerShape(16.dp),
              color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
            ) {
              Text(
                text = "Pertanyaan HOTS: ${currentCase.question}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(14.dp),
              )
            }

            if (!hintShown) {
              OutlinedButton(
                onClick = { onRevealHint(currentCase.id) },
                modifier = Modifier.fillMaxWidth().testTag("hots_hint_button"),
              ) {
                Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = AmberTertiary)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Minta Petunjuk Maskot Kuadra")
              }
            } else {
              Surface(
                shape = RoundedCornerShape(14.dp),
                color = AmberTertiary.copy(alpha = 0.14f),
              ) {
                Text(
                  text = "Petunjuk: ${currentCase.hint}",
                  style = MaterialTheme.typography.bodyMedium,
                  modifier = Modifier.padding(12.dp),
                )
              }
            }

            currentCase.options.forEachIndexed { idx, opt ->
              val isSelected = selectedAnswer == idx
              val isCorrect = idx == currentCase.correctIndex
              val showOutcome = selectedAnswer != null

              val bg = when {
                !showOutcome -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                isCorrect -> SuccessGreen.copy(alpha = 0.15f)
                isSelected && !isCorrect -> ErrorRed.copy(alpha = 0.15f)
                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f)
              }
              val border = when {
                !showOutcome -> MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                isCorrect -> SuccessGreen
                isSelected && !isCorrect -> ErrorRed
                else -> Color.Transparent
              }

              Surface(
                shape = RoundedCornerShape(14.dp),
                color = bg,
                border = BorderStroke(1.5.dp, border),
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("hots_option_$idx")
                  .clickable { onAnswerCase(currentCase.id, idx) },
              ) {
                Text(
                  text = "${('A' + idx)}. $opt",
                  style = MaterialTheme.typography.bodyMedium,
                  fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                  modifier = Modifier.padding(14.dp),
                )
              }
            }

            AnimatedVisibility(visible = selectedAnswer != null) {
              Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (isSolved || selectedAnswer == currentCase.correctIndex) {
                  SuccessGreen.copy(alpha = 0.12f)
                } else {
                  ErrorRed.copy(alpha = 0.10f)
                },
              ) {
                Column(
                  modifier = Modifier.padding(14.dp),
                  verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Text(
                    text = if (selectedAnswer == currentCase.correctIndex) {
                      "Analisis Tepat! Langkah Penalaran HOTS:"
                    } else {
                      "Coba perhatikan analisis berikut:"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = if (selectedAnswer == currentCase.correctIndex) SuccessGreen else ErrorRed,
                  )
                  currentCase.reasoningSteps.forEachIndexed { sIdx, step ->
                    Text(
                      text = "${sIdx + 1}. $step",
                      style = MaterialTheme.typography.bodyMedium,
                    )
                  }
                }
              }
            }
          }
        }

        ModuleFooterNav(
          previousLabel = "Latihan Soal",
          onPrevious = onPrevModule,
          nextLabel = "Refleksi",
          onNext = onNextModule,
        )
      }
    }
  }
}
