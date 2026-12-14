package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ModuleId
import com.example.ui.components.ModuleFooterNav
import com.example.ui.components.ModuleTopBar
import com.example.ui.theme.Mod8End
import com.example.ui.theme.Mod8Start
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.SuccessGreen
import com.example.viewmodel.LearningUiState
import kotlinx.coroutines.launch

@Composable
fun PenutupScreen(
  state: LearningUiState,
  onBuildHtmlReport: () -> String,
  onBuildPlainReport: () -> String,
  onBack: () -> Unit,
  onPrevModule: () -> Unit,
  onGoHome: () -> Unit,
) {
  val clipboardManager = LocalClipboardManager.current
  val context = LocalContext.current
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()
  var showHtmlPreview by remember { mutableStateOf(false) }

  val references = listOf(
    "Susanto, Dicky, dkk. (2021). Matematika untuk SMA/SMK Kelas X (Kurikulum Merdeka). Jakarta: Pusat Perbukuan Kemendikbudristek.",
    "Kementerian Pendidikan, Kebudayaan, Riset, dan Teknologi. (2022). Capaian Pembelajaran Matematika Fase E (Kelas X SMA).",
    "Modul Ajar Fungsi Kuadrat & Penerapan Masalah Kontekstual Matematika SMA Negeri 1 Balai Riam.",
  )

  Scaffold(
    topBar = {
      ModuleTopBar(
        moduleNumber = ModuleId.PENUTUP.numberLabel,
        title = ModuleId.PENUTUP.title,
        studyTime = state.formattedStudyTime,
        gradientColors = listOf(Mod8Start, Mod8End),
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
        // Rekap Laporan Belajar Siswa untuk Kontrol Guru
        Surface(
          shape = RoundedCornerShape(24.dp),
          color = MaterialTheme.colorScheme.surface,
          tonalElevation = 2.dp,
          shadowElevation = 3.dp,
        ) {
          Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(Icons.Rounded.Verified, contentDescription = null, tint = SuccessGreen)
              Text(
                text = "Rekap Laporan Belajar (Kontrol Guru)",
                style = MaterialTheme.typography.titleLarge,
              )
            }
            ReportRow("Nama Siswa", state.displayStudentName)
            ReportRow("Kelas", state.studentClass)
            ReportRow("Durasi Belajar", "${state.formattedStudyTime} (Target ${state.targetMinutes} mnt)")
            ReportRow("Modul Selesai", "${state.completedModules.size} / 8 modul")
            ReportRow("Skor Terbaik Kuis", "${state.quizBestScore} / 100")
            ReportRow("Skor Kasus HOTS", "${state.hotsBestScore} / 100")
            ReportRow("Refleksi Siswa", if (state.reflectionSubmitted) state.reflectionMood else "Belum diisi")

            Spacer(modifier = Modifier.height(4.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              OutlinedButton(
                onClick = { showHtmlPreview = true },
                modifier = Modifier.weight(1f).testTag("preview_html_button"),
              ) {
                Icon(Icons.Rounded.Code, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Kode HTML")
              }
              Button(
                onClick = {
                  val sendIntent = Intent().apply {
                    action = Intent.ACTION_SEND
                    putExtra(Intent.EXTRA_TEXT, onBuildPlainReport())
                    type = "text/plain"
                  }
                  context.startActivity(Intent.createChooser(sendIntent, "Kirim Laporan Belajar ke Guru"))
                },
                modifier = Modifier.weight(1f).testTag("share_report_button"),
              ) {
                Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Kirim ke Guru")
              }
            }
          }
        }

        // Referensi Belajar
        Surface(
          shape = RoundedCornerShape(24.dp),
          color = MaterialTheme.colorScheme.surface,
          tonalElevation = 2.dp,
          shadowElevation = 2.dp,
        ) {
          Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(Icons.Rounded.MenuBook, contentDescription = null, tint = Mod8Start)
              Text(
                text = "Referensi",
                style = MaterialTheme.typography.titleLarge,
              )
            }
            references.forEachIndexed { idx, ref ->
              Text(
                text = "${idx + 1}. $ref",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        }

        // Identitas Pengembang
        Surface(
          shape = RoundedCornerShape(24.dp),
          color = MaterialTheme.colorScheme.surface,
          tonalElevation = 2.dp,
          shadowElevation = 2.dp,
        ) {
          Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Image(
                painter = painterResource(id = R.drawable.img_logo_sman1_balairiam),
                contentDescription = "Logo SMAN 1 Balai Riam",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                  .size(60.dp)
                  .clip(RoundedCornerShape(14.dp))
                  .background(Color.White)
                  .padding(6.dp),
              )
              Column {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Icon(Icons.Rounded.Person, contentDescription = null, tint = Mod8Start, modifier = Modifier.size(18.dp))
                  Text(
                    text = "Identitas Pengembang",
                    style = MaterialTheme.typography.titleLarge,
                  )
                }
                Text(
                  text = "Tim Pengembang Media Matematika • SMAN 1 Balai Riam",
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.primary,
                )
              }
            }

            ReportRow("Pengembang", "Guru Matematika Kelas X")
            ReportRow("Email Guru", "achmadspt92@guru.sma.belajar.id")
            ReportRow("Instansi", "SMAN 1 Balai Riam")
            ReportRow("Mata Pelajaran", "Matematika (Fase E / Kelas X SMA)")
            ReportRow("Aplikasi", "KuadraX v1.0 • Pembelajaran Fungsi Kuadrat")
          }
        }

        ModuleFooterNav(
          previousLabel = "Refleksi",
          onPrevious = onPrevModule,
          nextLabel = "Menu Utama",
          onNext = onGoHome,
        )
      }
    }
  }

  if (showHtmlPreview) {
    val htmlCode = onBuildHtmlReport()
    AlertDialog(
      onDismissRequest = { showHtmlPreview = false },
      title = { Text("Laporan Belajar (Format HTML)") },
      text = {
        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
          Text(
            text = htmlCode,
            style = MaterialTheme.typography.labelSmall,
            fontFamily = MonoFontFamily,
          )
        }
      },
      confirmButton = {
        Button(
          onClick = {
            clipboardManager.setText(AnnotatedString(htmlCode))
            showHtmlPreview = false
            scope.launch {
              snackbarHostState.showSnackbar("Laporan HTML disalin ke clipboard!")
            }
          },
        ) {
          Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("Salin HTML")
        }
      },
      dismissButton = {
        TextButton(onClick = { showHtmlPreview = false }) {
          Text("Tutup")
        }
      },
    )
  }
}

@Composable
private fun ReportRow(label: String, value: String) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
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
