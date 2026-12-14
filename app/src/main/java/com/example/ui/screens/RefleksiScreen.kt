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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.ModuleId
import com.example.ui.components.ModuleFooterNav
import com.example.ui.components.ModuleTopBar
import com.example.ui.theme.Mod7End
import com.example.ui.theme.Mod7Start
import com.example.ui.theme.SuccessGreen
import com.example.viewmodel.LearningUiState
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RefleksiScreen(
  state: LearningUiState,
  onUpdateDraft: (mood: String?, toggleChecklistItem: String?, highlight: String?, question: String?) -> Unit,
  onSubmitReflection: () -> Unit,
  onBack: () -> Unit,
  onPrevModule: () -> Unit,
  onNextModule: () -> Unit,
) {
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()

  val moods = listOf("Sangat Paham", "Antusias", "Cukup Paham", "Masih Bingung")
  val checklistTopics = listOf(
    "Saya memahami arti koefisien a, b, dan c pada grafik parabola",
    "Saya bisa menghitung sumbu simetri dan titik puncak (xp, yp)",
    "Saya dapat menentukan sifat akar dari Diskriminan D = b² - 4ac",
    "Saya mampu menyelesaikan soal HOTS fungsi kuadrat",
  )

  Scaffold(
    topBar = {
      ModuleTopBar(
        moduleNumber = ModuleId.REFLEKSI.numberLabel,
        title = "Refleksi Pembelajaran",
        studyTime = state.formattedStudyTime,
        gradientColors = listOf(Mod7Start, Mod7End),
        onBack = onBack,
      )
    },
    snackbarHost = { SnackbarHost(snackbarHostState) },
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
              Icon(Icons.Rounded.SelfImprovement, contentDescription = null, tint = Mod7Start)
              Text(
                text = "Bagaimana Pengalaman Belajarmu?",
                style = MaterialTheme.typography.titleLarge,
              )
            }
            Text(
              text = "Pilih perasaan dan tingkat pemahamanmu setelah menjelajahi materi, simulasi grafik, kuis, dan kasus HOTS.",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              moods.forEach { mood ->
                FilterChip(
                  selected = state.reflectionMood == mood,
                  onClick = { onUpdateDraft(mood, null, null, null) },
                  label = { Text(mood) },
                )
              }
            }

            Text(
              text = "Centang kompetensi yang sudah kamu kuasai:",
              style = MaterialTheme.typography.titleMedium,
            )

            checklistTopics.forEach { topic ->
              val checked = topic in state.reflectionChecklist
              Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                onClick = { onUpdateDraft(null, topic, null, null) },
              ) {
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Checkbox(
                    checked = checked,
                    onCheckedChange = { onUpdateDraft(null, topic, null, null) },
                  )
                  Text(
                    text = topic,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f),
                  )
                }
              }
            }

            OutlinedTextField(
              value = state.reflectionHighlight,
              onValueChange = { onUpdateDraft(null, null, it, null) },
              label = { Text("Hal paling menarik yang kamu pelajari hari ini") },
              placeholder = { Text("Contoh: Menggeser slider a dan melihat parabola langsung berubah!") },
              minLines = 2,
              maxLines = 4,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("reflection_highlight_input"),
              shape = RoundedCornerShape(14.dp),
            )

            OutlinedTextField(
              value = state.reflectionQuestion,
              onValueChange = { onUpdateDraft(null, null, null, it) },
              label = { Text("Bagian yang masih ingin ditanyakan ke guru") },
              placeholder = { Text("Contoh: Cara menyusun persamaan dari 3 titik sembarang") },
              minLines = 2,
              maxLines = 3,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("reflection_question_input"),
              shape = RoundedCornerShape(14.dp),
            )

            Button(
              onClick = {
                onSubmitReflection()
                scope.launch {
                  snackbarHostState.showSnackbar("Refleksi berhasil disimpan ke ringkasan belajar!")
                }
              },
              modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("save_reflection_button"),
              shape = RoundedCornerShape(16.dp),
            ) {
              Icon(Icons.Rounded.Save, contentDescription = null)
              Spacer(modifier = Modifier.width(8.dp))
              Text("Simpan Refleksi Belajar")
            }

            AnimatedVisibility(visible = state.reflectionSubmitted) {
              Surface(
                shape = RoundedCornerShape(14.dp),
                color = SuccessGreen.copy(alpha = 0.14f),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Row(
                  modifier = Modifier.padding(12.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SuccessGreen)
                  Text(
                    text = "Refleksi tercatat (${state.reflectionMood}, ${state.reflectionChecklist.size}/4 kompetensi dikuasai).",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = SuccessGreen,
                  )
                }
              }
            }
          }
        }

        ModuleFooterNav(
          previousLabel = "Studi Kasus HOTS",
          onPrevious = onPrevModule,
          nextLabel = "Penutup",
          onNext = onNextModule,
        )
      }
    }
  }
}
