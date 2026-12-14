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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.LearningRepository
import com.example.model.ModuleId
import com.example.ui.components.DynamicParabolaGraph
import com.example.ui.components.ModuleFooterNav
import com.example.ui.components.ModuleTopBar
import com.example.ui.theme.AmberTertiary
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.Mod5End
import com.example.ui.theme.Mod5Start
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.SuccessGreen
import com.example.viewmodel.LearningUiState

@Composable
fun LatihanScreen(
  state: LearningUiState,
  onSelectOption: (Int) -> Unit,
  onNextQuestion: () -> Unit,
  onRestartQuiz: () -> Unit,
  onBack: () -> Unit,
  onPrevModule: () -> Unit,
  onNextModule: () -> Unit,
) {
  val questions = LearningRepository.quizQuestions

  Scaffold(
    topBar = {
      ModuleTopBar(
        moduleNumber = ModuleId.LATIHAN.numberLabel,
        title = ModuleId.LATIHAN.title,
        studyTime = state.formattedStudyTime,
        gradientColors = listOf(Mod5Start, Mod5End),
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
        if (state.quizFinished) {
          QuizSummaryCard(
            score = state.quizScore,
            bestScore = state.quizBestScore,
            studentName = state.displayStudentName,
            onRestart = onRestartQuiz,
          )
        } else {
          val q = questions[state.quizIndex]
          val progress = (state.quizIndex + 1).toFloat() / questions.size.toFloat()

          // Live Score & Streak Bar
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
                Text(
                  text = "Soal ${state.quizIndex + 1} dari ${questions.size}",
                  style = MaterialTheme.typography.titleMedium,
                )
                Row(
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  if (state.quizStreak > 0) {
                    Surface(
                      shape = RoundedCornerShape(50),
                      color = AmberTertiary.copy(alpha = 0.18f),
                    ) {
                      Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                      ) {
                        Icon(
                          Icons.Rounded.LocalFireDepartment,
                          contentDescription = null,
                          tint = AmberTertiary,
                          modifier = Modifier.size(16.dp),
                        )
                        Text(
                          text = "${state.quizStreak}x",
                          style = MaterialTheme.typography.labelSmall,
                          fontFamily = MonoFontFamily,
                          fontWeight = FontWeight.Bold,
                        )
                      }
                    }
                  }
                  Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer,
                  ) {
                    Text(
                      text = "Skor: ${state.quizScore}",
                      style = MaterialTheme.typography.labelLarge,
                      fontFamily = MonoFontFamily,
                      color = MaterialTheme.colorScheme.onPrimaryContainer,
                      modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    )
                  }
                }
              }
              Spacer(modifier = Modifier.height(8.dp))
              LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                  .fillMaxWidth()
                  .height(8.dp)
                  .clip(RoundedCornerShape(50)),
                color = Mod5Start,
              )
            }
          }

          // Question Card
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
                color = Mod5Start.copy(alpha = 0.14f),
              ) {
                Text(
                  text = q.category,
                  style = MaterialTheme.typography.labelMedium,
                  color = Mod5Start,
                  fontWeight = FontWeight.Bold,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
              }

              Text(
                text = q.question,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )

              q.graphParams?.let { params ->
                DynamicParabolaGraph(
                  params = params,
                  height = 175.dp,
                  xRange = -4f..6f,
                  yRange = -7f..6f,
                  showLegend = false,
                )
              }

              q.options.forEachIndexed { optIdx, optionText ->
                val answered = state.quizSelectedOption != null
                val isSelected = state.quizSelectedOption == optIdx
                val isCorrectOption = optIdx == q.correctIndex

                val bgColor = when {
                  !answered -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                  isCorrectOption -> SuccessGreen.copy(alpha = 0.16f)
                  isSelected && !isCorrectOption -> ErrorRed.copy(alpha = 0.16f)
                  else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f)
                }
                val borderColor = when {
                  !answered -> MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                  isCorrectOption -> SuccessGreen
                  isSelected && !isCorrectOption -> ErrorRed
                  else -> Color.Transparent
                }

                Surface(
                  shape = RoundedCornerShape(16.dp),
                  color = bgColor,
                  border = BorderStroke(1.5.dp, borderColor),
                  modifier = Modifier
                    .fillMaxWidth()
                    .testTag("quiz_option_$optIdx")
                    .clickable(enabled = !answered) { onSelectOption(optIdx) },
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                  ) {
                    val letter = ('A' + optIdx).toString()
                    Text(
                      text = "$letter.",
                      style = MaterialTheme.typography.titleMedium,
                      fontFamily = MonoFontFamily,
                      color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                      text = optionText,
                      style = MaterialTheme.typography.bodyMedium,
                      modifier = Modifier.weight(1f),
                    )
                    if (answered && isCorrectOption) {
                      Icon(Icons.Rounded.CheckCircle, contentDescription = "Benar", tint = SuccessGreen)
                    } else if (answered && isSelected && !isCorrectOption) {
                      Icon(Icons.Rounded.Cancel, contentDescription = "Salah", tint = ErrorRed)
                    }
                  }
                }
              }

              AnimatedVisibility(visible = state.quizSelectedOption != null) {
                val isRight = state.quizSelectedOption == q.correctIndex
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                  Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (isRight) SuccessGreen.copy(alpha = 0.12f) else ErrorRed.copy(alpha = 0.10f),
                  ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                      Text(
                        text = if (isRight) "Benar! +10 Poin" else "Belum Tepat!",
                        style = MaterialTheme.typography.titleMedium,
                        color = if (isRight) SuccessGreen else ErrorRed,
                      )
                      Spacer(modifier = Modifier.height(4.dp))
                      Text(
                        text = "Pembahasan: ${q.explanation}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                      )
                    }
                  }

                  Button(
                    onClick = onNextQuestion,
                    modifier = Modifier
                      .fillMaxWidth()
                      .height(50.dp)
                      .testTag("quiz_next_button"),
                    shape = RoundedCornerShape(16.dp),
                  ) {
                    Text(
                      text = if (state.quizIndex < questions.lastIndex) "Soal Berikutnya" else "Lihat Skor Akhir",
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
                  }
                }
              }
            }
          }
        }

        ModuleFooterNav(
          previousLabel = "Simulasi",
          onPrevious = onPrevModule,
          nextLabel = "Studi Kasus HOTS",
          onNext = onNextModule,
        )
      }
    }
  }
}

@Composable
private fun QuizSummaryCard(
  score: Int,
  bestScore: Int,
  studentName: String,
  onRestart: () -> Unit,
) {
  val predicate = when {
    score >= 90 -> "Luar Biasa! Master Parabola"
    score >= 70 -> "Bagus! Pemahaman Kuat"
    score >= 50 -> "Cukup Baik, Terus Berlatih"
    else -> "Ayo Ulangi Materi & Simulasi!"
  }

  Surface(
    shape = RoundedCornerShape(26.dp),
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 3.dp,
    shadowElevation = 5.dp,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(24.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Icon(
        imageVector = Icons.Rounded.EmojiEvents,
        contentDescription = null,
        tint = AmberTertiary,
        modifier = Modifier.size(58.dp),
      )
      Text(
        text = "Kuis Selesai, $studentName!",
        style = MaterialTheme.typography.headlineSmall,
        textAlign = TextAlign.Center,
      )
      Text(
        text = "$score / 100",
        style = MaterialTheme.typography.displaySmall,
        fontFamily = MonoFontFamily,
        color = MaterialTheme.colorScheme.primary,
      )
      Surface(
        shape = RoundedCornerShape(50),
        color = SuccessGreen.copy(alpha = 0.16f),
      ) {
        Text(
          text = predicate,
          style = MaterialTheme.typography.labelLarge,
          color = SuccessGreen,
          fontWeight = FontWeight.Bold,
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
        )
      }
      Text(
        text = "Rekor Skor Terbaikmu: $bestScore / 100",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Button(
        onClick = onRestart,
        modifier = Modifier
          .fillMaxWidth()
          .height(50.dp)
          .testTag("restart_quiz_button"),
        shape = RoundedCornerShape(16.dp),
      ) {
        Icon(Icons.Rounded.Refresh, contentDescription = null)
        Spacer(modifier = Modifier.width(8.dp))
        Text("Ulangi Latihan Soal")
      }
    }
  }
}
