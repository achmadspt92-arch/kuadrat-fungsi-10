package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.SportsBasketball
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.ModuleId
import com.example.model.QuadraticParams
import com.example.ui.components.DynamicParabolaGraph
import com.example.ui.components.ModuleFooterNav
import com.example.ui.components.ModuleTopBar
import com.example.ui.components.SectionHeaderBadge
import com.example.ui.theme.Mod2End
import com.example.ui.theme.Mod2Start
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TealSecondary
import com.example.viewmodel.LearningUiState

private data class ApersepsiExample(
  val title: String,
  val description: String,
  val params: QuadraticParams,
)

private val apersepsiExamples = listOf(
  ApersepsiExample(
    title = "Lemparan Bola Basket",
    description = "Saat kamu menembak bola basket ke ring, lintasan bola tidak lurus, melainkan melengkung ke atas mencapai titik tertinggi lalu turun masuk ring. Bentuk lengkungan inilah parabola dengan a < 0!",
    params = QuadraticParams(-0.5f, 2f, 2f),
  ),
  ApersepsiExample(
    title = "Kabel Jembatan Gantung",
    description = "Kabel utama pada jembatan gantung membentang simetris membentuk cekungan terbuka ke atas (a > 0). Titik terendah kabel tepat berada di sumbu simetri jembatan.",
    params = QuadraticParams(0.35f, 0f, -2f),
  ),
  ApersepsiExample(
    title = "Pancuran Air Taman",
    description = "Air mancur menyembur dari tanah (y = 0), melengkung indah ke udara, dan jatuh kembali ke kolam. Akar-akar kuadrat menunjukkan titik awal dan titik jatuhnya air!",
    params = QuadraticParams(-0.75f, 0f, 3f),
  ),
)

@Composable
fun PendahuluanScreen(
  state: LearningUiState,
  onBack: () -> Unit,
  onPrevModule: () -> Unit,
  onNextModule: () -> Unit,
) {
  var selectedApersepsi by remember { mutableIntStateOf(0) }

  val learningGoals = listOf(
    "Mengidentifikasi karakteristik fungsi kuadrat f(x) = ax² + bx + c dan peran koefisien a, b, c.",
    "Menentukan sumbu simetri, titik puncak (maksimum/minimum), titik potong sumbu X dan Y, serta diskriminan.",
    "Menggambar dan menganalisis sketsa grafik parabola secara dinamis.",
    "Menyelesaikan masalah kontekstual (HOTS) menggunakan model fungsi kuadrat.",
  )

  Scaffold(
    topBar = {
      ModuleTopBar(
        moduleNumber = ModuleId.PENDAHULUAN.numberLabel,
        title = ModuleId.PENDAHULUAN.title,
        studyTime = state.formattedStudyTime,
        gradientColors = listOf(Mod2Start, Mod2End),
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
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        // Tujuan Pembelajaran Card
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
              Icon(
                imageVector = Icons.Rounded.Flag,
                contentDescription = null,
                tint = TealSecondary,
              )
              SectionHeaderBadge(
                text = "Tujuan Pembelajaran",
                accentColor = TealSecondary,
              )
            }

            Text(
              text = "Setelah mempelajari modul ini, siswa kelas X SMA diharapkan mampu:",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            learningGoals.forEachIndexed { idx, goal ->
              Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
              ) {
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                  verticalAlignment = Alignment.Top,
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = SuccessGreen,
                    modifier = Modifier.size(20.dp),
                  )
                  Text(
                    text = "${idx + 1}. $goal",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                }
              }
            }
          }
        }

        // Apersepsi Interaktif Card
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
              Icon(
                imageVector = Icons.Rounded.Lightbulb,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.tertiary,
              )
              SectionHeaderBadge(
                text = "Apersepsi: Parabola di Sekitar Kita",
                accentColor = MaterialTheme.colorScheme.tertiary,
              )
            }

            Text(
              text = "Ketuk salah satu fenomena nyata di bawah ini untuk melihat bentuk kurva kuadratnya secara langsung!",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              val icons = listOf(
                Icons.Rounded.SportsBasketball,
                Icons.Rounded.Waves,
                Icons.Rounded.WaterDrop,
              )
              val labels = listOf("Basket", "Jembatan", "Air Mancur")
              labels.forEachIndexed { idx, label ->
                FilterChip(
                  selected = selectedApersepsi == idx,
                  onClick = { selectedApersepsi = idx },
                  label = { Text(label) },
                  leadingIcon = {
                    Icon(icons[idx], contentDescription = null, modifier = Modifier.size(16.dp))
                  },
                  modifier = Modifier.weight(1f),
                )
              }
            }

            AnimatedContent(
              targetState = apersepsiExamples[selectedApersepsi],
              label = "apersepsi_anim",
            ) { current ->
              Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                  shape = RoundedCornerShape(16.dp),
                  color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                ) {
                  Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                      text = current.title,
                      style = MaterialTheme.typography.titleMedium,
                      color = MaterialTheme.colorScheme.primary,
                      fontWeight = FontWeight.Bold,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                      text = current.description,
                      style = MaterialTheme.typography.bodyMedium,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                  }
                }

                DynamicParabolaGraph(
                  params = current.params,
                  height = 200.dp,
                  xRange = -4f..4f,
                  yRange = -3f..4f,
                )
              }
            }
          }
        }

        ModuleFooterNav(
          previousLabel = "Sampul",
          onPrevious = onPrevModule,
          nextLabel = "Uraian Materi",
          onNext = onNextModule,
        )
      }
    }
  }
}
