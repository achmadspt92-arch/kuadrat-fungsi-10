package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Class
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ModuleId
import com.example.ui.components.ModuleFooterNav
import com.example.ui.components.ModuleTopBar
import com.example.ui.theme.AmberTertiary
import com.example.ui.theme.Mod1End
import com.example.ui.theme.Mod1Start
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.TealSecondary
import com.example.viewmodel.LearningUiState
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SampulScreen(
  state: LearningUiState,
  onSaveProfile: (String, String, Int) -> Unit,
  onResetTimer: () -> Unit,
  onBack: () -> Unit,
  onNextModule: () -> Unit,
) {
  var nameInput by remember(state.studentName) { mutableStateOf(state.studentName) }
  var classInput by remember(state.studentClass) { mutableStateOf(state.studentClass) }
  var targetInput by remember(state.targetMinutes) { mutableIntStateOf(state.targetMinutes) }

  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()

  LaunchedEffect(state.studentName, state.studentClass, state.targetMinutes) {
    if (nameInput.isBlank() && state.studentName.isNotBlank()) nameInput = state.studentName
  }

  Scaffold(
    topBar = {
      ModuleTopBar(
        moduleNumber = ModuleId.SAMPUL.numberLabel,
        title = ModuleId.SAMPUL.title,
        studyTime = state.formattedStudyTime,
        gradientColors = listOf(Mod1Start, Mod1End),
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
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        // Cover Hero Banner with SMAN 1 Balai Riam Logo & Required Cover Info
        Surface(
          shape = RoundedCornerShape(28.dp),
          shadowElevation = 6.dp,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Box(
            modifier = Modifier
              .background(
                Brush.verticalGradient(
                  colors = listOf(Mod1Start, Mod1End),
                ),
              )
              .padding(20.dp),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth(),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Box(
                modifier = Modifier
                  .size(104.dp)
                  .clip(CircleShape)
                  .background(Color.White)
                  .padding(6.dp),
                contentAlignment = Alignment.Center,
              ) {
                Image(
                  painter = painterResource(id = R.drawable.img_logo_sman1_balairiam),
                  contentDescription = "Logo Sekolah SMAN 1 Balai Riam",
                  contentScale = ContentScale.Fit,
                  modifier = Modifier.fillMaxSize().clip(CircleShape),
                )
              }

              Spacer(modifier = Modifier.height(10.dp))
              Surface(
                color = AmberTertiary,
                shape = RoundedCornerShape(50),
              ) {
                Text(
                  text = "SMAN 1 BALAI RIAM",
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.Bold,
                  color = Color(0xFF1E1B4B),
                  modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
                )
              }

              Spacer(modifier = Modifier.height(12.dp))
              Text(
                text = "MODUL PEMBELAJARAN INTERAKTIF",
                style = MaterialTheme.typography.labelMedium,
                color = Color.White.copy(alpha = 0.85f),
                letterSpacing = androidx.compose.ui.unit.TextUnit(1.2f, androidx.compose.ui.unit.TextUnitType.Sp),
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = "FUNGSI KUADRAT",
                style = MaterialTheme.typography.displaySmall,
                color = Color.White,
                textAlign = TextAlign.Center,
              )

              Spacer(modifier = Modifier.height(16.dp))

              // 4 Required Metadata Tiles: Mata Pelajaran, Materi, Kelas, Jenjang
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                CoverMetaTile("Mata Pelajaran", "Matematika", Modifier.weight(1f))
                CoverMetaTile("Materi", "Fungsi Kuadrat", Modifier.weight(1f))
              }
              Spacer(modifier = Modifier.height(8.dp))
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                CoverMetaTile("Kelas", "X (Sepuluh)", Modifier.weight(1f))
                CoverMetaTile("Jenjang", "SMA", Modifier.weight(1f))
              }
            }
          }
        }

        // Student Identity Form & Teacher Study Duration Control
        Surface(
          shape = RoundedCornerShape(24.dp),
          color = MaterialTheme.colorScheme.surface,
          tonalElevation = 2.dp,
          shadowElevation = 3.dp,
          modifier = Modifier.fillMaxWidth(),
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
                imageVector = Icons.Rounded.School,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
              )
              Text(
                text = "Identitas Siswa & Kontrol Durasi Belajar",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }

            Text(
              text = "Lengkapi nama dan kelasmu agar guru dapat memantau aktivitas serta durasi belajarmu secara langsung.",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            OutlinedTextField(
              value = nameInput,
              onValueChange = { nameInput = it },
              label = { Text("Nama Lengkap Siswa") },
              placeholder = { Text("Contoh: Siti Rahmawati") },
              leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
              singleLine = true,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("student_name_input"),
              shape = RoundedCornerShape(14.dp),
            )

            OutlinedTextField(
              value = classInput,
              onValueChange = { classInput = it },
              label = { Text("Kelas") },
              placeholder = { Text("Contoh: X-1") },
              leadingIcon = { Icon(Icons.Rounded.Class, contentDescription = null) },
              singleLine = true,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("student_class_input"),
              shape = RoundedCornerShape(14.dp),
            )

            Text(
              text = "Pilih cepat kelas:",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              listOf("X-1", "X-2", "X-3", "X-4", "X-5").forEach { cls ->
                FilterChip(
                  selected = classInput == cls,
                  onClick = { classInput = cls },
                  label = { Text(cls) },
                  leadingIcon = if (classInput == cls) {
                    { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                  } else null,
                )
              }
            }

            Text(
              text = "Target Durasi Belajar (Kontrol Guru):",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              listOf(15, 30, 45, 60).forEach { mins ->
                FilterChip(
                  selected = targetInput == mins,
                  onClick = { targetInput = mins },
                  label = { Text("$mins Menit") },
                )
              }
            }

            // Live Duration Display Box
            Surface(
              shape = RoundedCornerShape(16.dp),
              color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(modifier = Modifier.padding(14.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.Timer,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.primary,
                    )
                    Column {
                      Text(
                        text = "Durasi Belajar Aktif",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                      Text(
                        text = "${state.formattedStudyTime} / $targetInput:00",
                        style = MaterialTheme.typography.titleLarge,
                        fontFamily = MonoFontFamily,
                        color = MaterialTheme.colorScheme.primary,
                      )
                    }
                  }
                  OutlinedButton(
                    onClick = onResetTimer,
                    modifier = Modifier.testTag("reset_timer_button"),
                  ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Reset")
                  }
                }
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                  progress = { state.targetProgress },
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50)),
                  color = TealSecondary,
                )
              }
            }

            Button(
              onClick = {
                onSaveProfile(nameInput, classInput, targetInput)
                scope.launch {
                  snackbarHostState.showSnackbar("Identitas & target durasi belajar disimpan!")
                }
              },
              modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("save_profile_button"),
              shape = RoundedCornerShape(16.dp),
            ) {
              Icon(Icons.Rounded.Save, contentDescription = null)
              Spacer(modifier = Modifier.width(8.dp))
              Text("Simpan Identitas Siswa")
            }
          }
        }

        ModuleFooterNav(
          previousLabel = "Beranda",
          onPrevious = onBack,
          nextLabel = "Pendahuluan",
          onNext = {
            onSaveProfile(nameInput, classInput, targetInput)
            onNextModule()
          },
        )
      }
    }
  }
}

@Composable
private fun CoverMetaTile(label: String, value: String, modifier: Modifier = Modifier) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(16.dp),
    color = Color.White.copy(alpha = 0.16f),
  ) {
    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = Color.White.copy(alpha = 0.80f),
      )
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = value,
        style = MaterialTheme.typography.titleMedium,
        color = Color.White,
        fontWeight = FontWeight.Bold,
      )
    }
  }
}
