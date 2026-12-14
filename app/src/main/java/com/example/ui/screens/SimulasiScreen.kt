package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material3.AssistChip
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.LearningRepository
import com.example.model.ModuleId
import com.example.model.QuadraticParams
import com.example.ui.components.DynamicParabolaGraph
import com.example.ui.components.ModuleFooterNav
import com.example.ui.components.ModuleTopBar
import com.example.ui.theme.AmberTertiary
import com.example.ui.theme.CoralAccent
import com.example.ui.theme.IndigoPrimary
import com.example.ui.theme.Mod4End
import com.example.ui.theme.Mod4Start
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TealSecondary
import com.example.viewmodel.LearningUiState
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SimulasiScreen(
  state: LearningUiState,
  onUpdateParams: (Float?, Float?, Float?) -> Unit,
  onSelectPreset: (QuadraticParams) -> Unit,
  onSelectChallenge: (Int) -> Unit,
  onBack: () -> Unit,
  onPrevModule: () -> Unit,
  onNextModule: () -> Unit,
) {
  var simModeTab by remember { mutableIntStateOf(0) } // 0 = Eksplorasi Bebas, 1 = Tantangan Kurva
  val params = state.simParams
  val challenge = LearningRepository.simulationChallenges[state.activeChallengeIndex]

  Scaffold(
    topBar = {
      ModuleTopBar(
        moduleNumber = ModuleId.SIMULASI.numberLabel,
        title = "Pendalaman & Simulasi",
        studyTime = state.formattedStudyTime,
        gradientColors = listOf(Mod4Start, Mod4End),
        onBack = onBack,
      )
    },
  ) { innerPadding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
        .navigationBarsPadding(),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      TabRow(selectedTabIndex = simModeTab) {
        Tab(
          selected = simModeTab == 0,
          onClick = { simModeTab = 0 },
          text = { Text("Lab Grafik Dinamis") },
        )
        Tab(
          selected = simModeTab == 1,
          onClick = { simModeTab = 1 },
          text = { Text("Tantangan Kurva (${state.challengeCompletedCount})") },
        )
      }

      Column(
        modifier = Modifier
          .weight(1f)
          .verticalScroll(rememberScrollState())
          .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Column(
          modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          // Challenge prompt banner when in Challenge mode
          if (simModeTab == 1) {
            Surface(
              shape = RoundedCornerShape(20.dp),
              color = if (state.challengeMatched) {
                SuccessGreen.copy(alpha = 0.14f)
              } else {
                AmberTertiary.copy(alpha = 0.14f)
              },
              border = androidx.compose.foundation.BorderStroke(
                1.5.dp,
                if (state.challengeMatched) SuccessGreen else AmberTertiary,
              ),
            ) {
              Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  LearningRepository.simulationChallenges.forEachIndexed { idx, ch ->
                    FilterChip(
                      selected = state.activeChallengeIndex == idx,
                      onClick = { onSelectChallenge(idx) },
                      label = { Text("Misi ${ch.id}") },
                    )
                  }
                }
                Text(
                  text = challenge.title,
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                )
                Text(
                  text = challenge.instruction,
                  style = MaterialTheme.typography.bodyMedium,
                )
                AnimatedVisibility(visible = state.challengeMatched) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SuccessGreen)
                    Text(
                      text = "Hebat! Kurva cocok sempurna dengan target!",
                      style = MaterialTheme.typography.labelLarge,
                      color = SuccessGreen,
                      fontWeight = FontWeight.Bold,
                    )
                  }
                }
              }
            }
          }

          // Active Formula Banner
          Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(Icons.Rounded.AutoGraph, contentDescription = null, tint = IndigoPrimary)
                Text(
                  text = params.formattedFormula(),
                  style = MaterialTheme.typography.titleLarge,
                  fontFamily = MonoFontFamily,
                  color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
              }
              if (simModeTab == 1 && state.challengeMatched) {
                Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = AmberTertiary)
              }
            }
          }

          // Dynamic Canvas Graph
          DynamicParabolaGraph(
            params = params,
            height = 250.dp,
            xRange = -6f..6f,
            yRange = -6f..6f,
            targetOverlay = if (simModeTab == 1) challenge.target else null,
          )

          // Sliders for a, b, c
          Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            shadowElevation = 2.dp,
          ) {
            Column(
              modifier = Modifier.padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Text(
                text = "Geser Parameter Fungsi Kuadrat",
                style = MaterialTheme.typography.titleMedium,
              )

              CoeffSlider(
                label = "Koefisien a (Bukaan & Arah)",
                value = params.a,
                range = -3f..3f,
                step = 0.25f,
                accent = IndigoPrimary,
                testTag = "slider_a",
                onValueChange = { onUpdateParams(it, null, null) },
              )
              CoeffSlider(
                label = "Koefisien b (Geser Sumbu Simetri)",
                value = params.b,
                range = -6f..6f,
                step = 0.5f,
                accent = TealSecondary,
                testTag = "slider_b",
                onValueChange = { onUpdateParams(null, it, null) },
              )
              CoeffSlider(
                label = "Konstanta c (Potong Sumbu Y)",
                value = params.c,
                range = -6f..6f,
                step = 0.5f,
                accent = CoralAccent,
                testTag = "slider_c",
                onValueChange = { onUpdateParams(null, null, it) },
              )

              if (simModeTab == 0) {
                Text(
                  text = "Preset Menarik:",
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  AssistChip(
                    onClick = { onSelectPreset(QuadraticParams(1f, 0f, 0f)) },
                    label = { Text("y = x²") },
                  )
                  AssistChip(
                    onClick = { onSelectPreset(QuadraticParams(-1f, 0f, 4f)) },
                    label = { Text("y = -x² + 4") },
                  )
                  AssistChip(
                    onClick = { onSelectPreset(QuadraticParams(1f, -4f, 3f)) },
                    label = { Text("x² - 4x + 3") },
                  )
                  AssistChip(
                    onClick = { onSelectPreset(QuadraticParams(1f, 2f, 2f)) },
                    label = { Text("Definit +") },
                  )
                }
              }
            }
          }

          // Live Calculated Analysis Cards
          Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            shadowElevation = 2.dp,
          ) {
            Column(
              modifier = Modifier.padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Text(
                text = "Analisis Grafik Real-Time",
                style = MaterialTheme.typography.titleMedium,
              )
              StatRow("Arah Grafik", params.directionLabel)
              StatRow(
                "Diskriminan (D)",
                "D = ${formatCompact(params.discriminant)} (${params.discriminantLabel})",
              )
              StatRow(
                "Sumbu Simetri",
                if (params.isQuadratic) "x = ${formatCompact(params.axisOfSymmetry)}" else "-",
              )
              StatRow(
                "Titik Puncak",
                if (params.isQuadratic) "(${formatCompact(params.axisOfSymmetry)}, ${formatCompact(params.vertexY)})" else "-",
              )
              StatRow(
                "Titik Potong Sb-Y",
                "(0, ${formatCompact(params.c)})",
              )
              StatRow(
                "Akar (Sb-X)",
                if (params.roots.isEmpty()) {
                  "Tidak ada akar real"
                } else {
                  params.roots.joinToString(" dan ") { "(${formatCompact(it)}, 0)" }
                },
              )
            }
          }

          ModuleFooterNav(
            previousLabel = "Uraian Materi",
            onPrevious = onPrevModule,
            nextLabel = "Latihan Soal",
            onNext = onNextModule,
          )
        }
      }
    }
  }
}

@Composable
private fun CoeffSlider(
  label: String,
  value: Float,
  range: ClosedFloatingPointRange<Float>,
  step: Float,
  accent: Color,
  testTag: String,
  onValueChange: (Float) -> Unit,
) {
  Column {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = FontWeight.SemiBold,
      )
      Text(
        text = formatCompact(value),
        style = MaterialTheme.typography.labelLarge,
        fontFamily = MonoFontFamily,
        color = accent,
        fontWeight = FontWeight.Bold,
      )
    }
    Slider(
      value = value,
      onValueChange = { raw ->
        val snapped = (raw / step).roundToInt() * step
        onValueChange(snapped.coerceIn(range.start, range.endInclusive))
      },
      valueRange = range,
      modifier = Modifier.testTag(testTag),
      colors = SliderDefaults.colors(
        thumbColor = accent,
        activeTrackColor = accent,
      ),
    )
  }
}

@Composable
private fun StatRow(label: String, value: String) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.Top,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.weight(0.42f),
    )
    Text(
      text = value,
      style = MaterialTheme.typography.bodyMedium,
      fontWeight = FontWeight.Bold,
      color = MaterialTheme.colorScheme.onSurface,
      modifier = Modifier.weight(0.58f),
    )
  }
}

private fun formatCompact(v: Float): String {
  val rounded = (v * 100f).roundToInt() / 100f
  return if (kotlin.math.abs(rounded - rounded.roundToInt()) < 0.01f) {
    rounded.roundToInt().toString()
  } else {
    String.format("%.2f", rounded).trimEnd('0').trimEnd('.')
  }
}
