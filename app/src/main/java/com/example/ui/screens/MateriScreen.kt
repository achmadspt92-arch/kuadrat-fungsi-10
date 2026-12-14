package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.LearningRepository
import com.example.model.ModuleId
import com.example.ui.components.DynamicParabolaGraph
import com.example.ui.components.ModuleFooterNav
import com.example.ui.components.ModuleTopBar
import com.example.ui.theme.Mod3End
import com.example.ui.theme.Mod3Start
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.TealSecondary
import com.example.ui.theme.VioletAccent
import com.example.viewmodel.LearningUiState

@Composable
fun MateriScreen(
  state: LearningUiState,
  onBack: () -> Unit,
  onPrevModule: () -> Unit,
  onNextModule: () -> Unit,
) {
  var activeTab by remember { mutableIntStateOf(0) }
  val tabs = listOf("Peta Konsep", "Ringkasan", "Contoh Soal")

  Scaffold(
    topBar = {
      ModuleTopBar(
        moduleNumber = ModuleId.MATERI.numberLabel,
        title = ModuleId.MATERI.title,
        studyTime = state.formattedStudyTime,
        gradientColors = listOf(Mod3Start, Mod3End),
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
      TabRow(selectedTabIndex = activeTab) {
        tabs.forEachIndexed { index, label ->
          Tab(
            selected = activeTab == index,
            onClick = { activeTab = index },
            text = { Text(label, fontWeight = FontWeight.SemiBold) },
            modifier = Modifier.testTag("materi_tab_$index"),
          )
        }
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
          when (activeTab) {
            0 -> PetaKonsepTab()
            1 -> RingkasanMateriTab()
            else -> ContohSoalTab()
          }

          ModuleFooterNav(
            previousLabel = "Pendahuluan",
            onPrevious = onPrevModule,
            nextLabel = "Simulasi Grafik",
            onNext = onNextModule,
          )
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PetaKonsepTab() {
  var selectedNodeId by remember { mutableStateOf(LearningRepository.conceptNodes.first().id) }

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
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(Icons.Rounded.AccountTree, contentDescription = null, tint = VioletAccent)
        Text(
          text = "Alur Peta Konsep Fungsi Kuadrat",
          style = MaterialTheme.typography.titleLarge,
        )
      }
      Text(
        text = "Ketuk setiap simpul alur di bawah untuk memahami hubungan antar konsep.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      // Root Node
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = VioletAccent,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(
          text = "FUNGSI KUADRAT: f(x) = ax² + bx + c",
          style = MaterialTheme.typography.titleMedium,
          fontFamily = MonoFontFamily,
          color = Color.White,
          modifier = Modifier.padding(14.dp),
        )
      }

      LearningRepository.conceptNodes.forEachIndexed { index, node ->
        val isSelected = selectedNodeId == node.id
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.Top,
        ) {
          // Vertical flow connector indicator
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(top = 12.dp, end = 10.dp),
          ) {
            Box(
              modifier = Modifier
                .size(26.dp)
                .clip(CircleShape)
                .background(if (isSelected) VioletAccent else MaterialTheme.colorScheme.primaryContainer),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = "${index + 1}",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onPrimaryContainer,
              )
            }
            if (index < LearningRepository.conceptNodes.lastIndex) {
              Box(
                modifier = Modifier
                  .width(3.dp)
                  .height(34.dp)
                  .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
              )
            }
          }

          Surface(
            shape = RoundedCornerShape(18.dp),
            color = if (isSelected) {
              VioletAccent.copy(alpha = 0.12f)
            } else {
              MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            },
            border = if (isSelected) {
              androidx.compose.foundation.BorderStroke(1.5.dp, VioletAccent)
            } else null,
            modifier = Modifier
              .weight(1f)
              .clickable { selectedNodeId = node.id },
          ) {
            Column(modifier = Modifier.padding(14.dp)) {
              Text(
                text = node.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Spacer(modifier = Modifier.height(4.dp))
              Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(8.dp),
              ) {
                Text(
                  text = node.formula,
                  style = MaterialTheme.typography.labelMedium,
                  fontFamily = MonoFontFamily,
                  color = VioletAccent,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
              }
              AnimatedVisibility(visible = isSelected) {
                Column {
                  Spacer(modifier = Modifier.height(8.dp))
                  Text(
                    text = node.summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  Spacer(modifier = Modifier.height(8.dp))
                  FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    node.children.forEach { child ->
                      AssistChip(onClick = {}, label = { Text(child) })
                    }
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun RingkasanMateriTab() {
  val topics = listOf(
    Triple(
      "A. Peran Koefisien a, b, dan c",
      "f(x) = ax² + bx + c",
      "• Koefisien a: jika a > 0 parabola terbuka ke atas (punya nilai minimum); jika a < 0 parabola terbuka ke bawah (punya nilai maksimum). Semakin besar |a|, kurva semakin sempit/runcing.\n• Koefisien b: bersama a menentukan letak sumbu simetri xp = -b/(2a). Jika a dan b bertanda sama, puncak berada di kiri sumbu Y.\n• Konstanta c: titik potong grafik dengan sumbu Y di (0, c).",
    ),
    Triple(
      "B. Sumbu Simetri & Titik Puncak",
      "xp = -b / (2a)  |  yp = f(xp)",
      "• Sumbu simetri membagi parabola menjadi dua bagian kiri dan kanan yang sama persis.\n• Titik puncak (titik ekstrem/balik) memiliki koordinat (xp, yp) dengan yp = -D / (4a) atau cukup substitusi xp ke dalam f(x).",
    ),
    Triple(
      "C. Analisis Diskriminan (D)",
      "D = b² - 4ac",
      "• D > 0: grafik memotong sumbu X di dua titik berbeda.\n• D = 0: grafik menyinggung sumbu X tepat di satu titik.\n• D < 0: grafik tidak memotong sumbu X.\n  - Jika a > 0 & D < 0 → Definit Positif (kurva selalu di atas sumbu X).\n  - Jika a < 0 & D < 0 → Definit Negatif (kurva selalu di bawah sumbu X).",
    ),
    Triple(
      "D. Menyusun Persamaan Fungsi Kuadrat",
      "3 Rumus Praktis",
      "1) Diketahui titik puncak (xp, yp) & 1 titik lain:\n   f(x) = a(x - xp)² + yp\n2) Diketahui titik potong sumbu X (x₁, 0) & (x₂, 0) + 1 titik lain:\n   f(x) = a(x - x₁)(x - x₂)\n3) Diketahui 3 titik sembarang:\n   Substitusi ketiga titik ke f(x) = ax² + bx + c (SPLTV).",
    ),
  )

  var expandedIndex by remember { mutableIntStateOf(0) }

  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    topics.forEachIndexed { idx, (title, formula, body) ->
      val expanded = expandedIndex == idx
      Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        shadowElevation = 2.dp,
        modifier = Modifier
          .fillMaxWidth()
          .clickable { expandedIndex = if (expanded) -1 else idx },
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              modifier = Modifier.weight(1f),
            ) {
              Icon(Icons.Rounded.AutoStories, contentDescription = null, tint = TealSecondary)
              Text(text = title, style = MaterialTheme.typography.titleMedium)
            }
            Icon(
              imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
              contentDescription = "Buka ringkasan",
            )
          }
          Spacer(modifier = Modifier.height(6.dp))
          Surface(
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
            shape = RoundedCornerShape(10.dp),
          ) {
            Text(
              text = formula,
              style = MaterialTheme.typography.labelMedium,
              fontFamily = MonoFontFamily,
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            )
          }

          AnimatedVisibility(visible = expanded) {
            Column {
              Spacer(modifier = Modifier.height(10.dp))
              Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ContohSoalTab() {
  var revealedStepsCount by remember { mutableStateOf(mapOf("ex1" to 4, "ex2" to 1, "ex3" to 1)) }

  Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
    LearningRepository.workedExamples.forEach { example ->
      val shownCount = revealedStepsCount[example.id] ?: 1
      Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        shadowElevation = 3.dp,
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(Icons.Rounded.Calculate, contentDescription = null, tint = VioletAccent)
            Text(text = example.title, style = MaterialTheme.typography.titleMedium)
          }

          Surface(
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = example.problem,
              style = MaterialTheme.typography.bodyLarge,
              fontWeight = FontWeight.SemiBold,
              modifier = Modifier.padding(12.dp),
            )
          }

          example.graphParams?.let { params ->
            DynamicParabolaGraph(
              params = params,
              height = 180.dp,
              xRange = -5f..5f,
              yRange = -5f..5f,
              showLegend = false,
            )
          }

          example.steps.take(shownCount).forEachIndexed { sIdx, step ->
            Row(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.Top,
            ) {
              Surface(
                shape = CircleShape,
                color = TealSecondary.copy(alpha = 0.16f),
                modifier = Modifier.size(24.dp),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Text(
                    text = "${sIdx + 1}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TealSecondary,
                    fontWeight = FontWeight.Bold,
                  )
                }
              }
              Text(
                text = step,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f),
              )
            }
          }

          if (shownCount < example.steps.size) {
            OutlinedButton(
              onClick = {
                revealedStepsCount = revealedStepsCount + (example.id to (shownCount + 1))
              },
              modifier = Modifier.fillMaxWidth(),
            ) {
              Icon(Icons.Rounded.Visibility, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Tampilkan Langkah ${shownCount + 1}")
            }
          } else {
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = TealSecondary.copy(alpha = 0.14f),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text(
                text = "Kesimpulan: ${example.finalAnswer}",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = TealSecondary,
                modifier = Modifier.padding(12.dp),
              )
            }
          }
        }
      }
    }
  }
}
