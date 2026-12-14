package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.LearningRepository
import com.example.model.ModuleId
import com.example.ui.components.AnimatedMascotHero
import com.example.ui.theme.AmberTertiary
import com.example.ui.theme.IndigoPrimary
import com.example.ui.theme.Mod1End
import com.example.ui.theme.Mod1Start
import com.example.ui.theme.Mod2End
import com.example.ui.theme.Mod2Start
import com.example.ui.theme.Mod3End
import com.example.ui.theme.Mod3Start
import com.example.ui.theme.Mod4End
import com.example.ui.theme.Mod4Start
import com.example.ui.theme.Mod5End
import com.example.ui.theme.Mod5Start
import com.example.ui.theme.Mod6End
import com.example.ui.theme.Mod6Start
import com.example.ui.theme.Mod7End
import com.example.ui.theme.Mod7Start
import com.example.ui.theme.Mod8End
import com.example.ui.theme.Mod8Start
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TealSecondary
import com.example.viewmodel.LearningUiState

private data class HomeMenuItem(
  val module: ModuleId,
  val icon: ImageVector,
  val startColor: Color,
  val endColor: Color,
)

private val homeMenuItems = listOf(
  HomeMenuItem(ModuleId.SAMPUL, Icons.Rounded.Badge, Mod1Start, Mod1End),
  HomeMenuItem(ModuleId.PENDAHULUAN, Icons.Rounded.Explore, Mod2Start, Mod2End),
  HomeMenuItem(ModuleId.MATERI, Icons.Rounded.AccountTree, Mod3Start, Mod3End),
  HomeMenuItem(ModuleId.SIMULASI, Icons.Rounded.AutoGraph, Mod4Start, Mod4End),
  HomeMenuItem(ModuleId.LATIHAN, Icons.Rounded.Quiz, Mod5Start, Mod5End),
  HomeMenuItem(ModuleId.HOTS, Icons.Rounded.Psychology, Mod6Start, Mod6End),
  HomeMenuItem(ModuleId.REFLEKSI, Icons.Rounded.SelfImprovement, Mod7Start, Mod7End),
  HomeMenuItem(ModuleId.PENUTUP, Icons.Rounded.Info, Mod8Start, Mod8End),
)

@Composable
fun HomeScreen(
  state: LearningUiState,
  onNavigateModule: (ModuleId) -> Unit,
  onMascotTap: () -> Unit,
  onToggleTimer: () -> Unit,
) {
  var showTeacherDialog by remember { mutableStateOf(false) }
  var animateIn by remember { mutableStateOf(false) }
  LaunchedEffect(Unit) { animateIn = true }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background),
  ) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .statusBarsPadding()
        .navigationBarsPadding(),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      item {
        Column(modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth()) {
          // Header strip with School Badge & Teacher Monitor button
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Box(
                modifier = Modifier
                  .size(46.dp)
                  .clip(RoundedCornerShape(14.dp))
                  .background(Color.White)
                  .padding(4.dp),
                contentAlignment = Alignment.Center,
              ) {
                Image(
                  painter = painterResource(id = R.drawable.img_logo_sman1_balairiam),
                  contentDescription = "Logo SMAN 1 Balai Riam",
                  contentScale = ContentScale.Fit,
                  modifier = Modifier.fillMaxSize(),
                )
              }
              Column {
                Text(
                  text = "KuadraX • Kelas X SMA",
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.primary,
                )
                Text(
                  text = "SMAN 1 Balai Riam • Fungsi Kuadrat",
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }

            Surface(
              onClick = { showTeacherDialog = true },
              shape = RoundedCornerShape(50),
              color = MaterialTheme.colorScheme.primaryContainer,
              modifier = Modifier.testTag("teacher_control_button"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.School,
                  contentDescription = "Kontrol Guru",
                  tint = MaterialTheme.colorScheme.onPrimaryContainer,
                  modifier = Modifier.size(18.dp),
                )
                Text(
                  text = "Kontrol Guru",
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(14.dp))

          // Animated Mascot Greeting Hero
          AnimatedMascotHero(
            studentName = state.displayStudentName,
            tipText = LearningRepository.mascotTips[state.mascotTipIndex],
            onMascotTap = onMascotTap,
          )

          Spacer(modifier = Modifier.height(12.dp))

          // Live Student Status & Study Duration Strip
          Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.padding(14.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Box(
                    modifier = Modifier
                      .size(36.dp)
                      .clip(CircleShape)
                      .background(IndigoPrimary.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center,
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.Timer,
                      contentDescription = null,
                      tint = IndigoPrimary,
                      modifier = Modifier.size(20.dp),
                    )
                  }
                  Column {
                    Text(
                      text = "${state.displayStudentName} (${state.studentClass})",
                      style = MaterialTheme.typography.labelLarge,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                      text = "Durasi: ${state.formattedStudyTime} / ${state.targetMinutes} mnt",
                      style = MaterialTheme.typography.labelSmall,
                      fontFamily = MonoFontFamily,
                      color = TealSecondary,
                    )
                  }
                }

                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Surface(
                    shape = RoundedCornerShape(50),
                    color = AmberTertiary.copy(alpha = 0.16f),
                  ) {
                    Row(
                      modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                      Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = AmberTertiary,
                        modifier = Modifier.size(16.dp),
                      )
                      Text(
                        text = "${state.quizBestScore}",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                      )
                    }
                  }
                  IconButton(
                    onClick = onToggleTimer,
                    modifier = Modifier
                      .size(40.dp)
                      .testTag("toggle_timer_button"),
                  ) {
                    Icon(
                      imageVector = if (state.isTimerRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                      contentDescription = if (state.isTimerRunning) "Jeda timer" else "Lanjut timer",
                      tint = MaterialTheme.colorScheme.primary,
                    )
                  }
                }
              }

              Spacer(modifier = Modifier.height(8.dp))
              LinearProgressIndicator(
                progress = { state.targetProgress },
                modifier = Modifier
                  .fillMaxWidth()
                  .height(7.dp)
                  .clip(RoundedCornerShape(50)),
                color = TealSecondary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
              )
              Spacer(modifier = Modifier.height(6.dp))
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Text(
                  text = "Progres Modul: ${state.completedModules.size}/8 selesai",
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                  text = if (state.studentName.isBlank()) "Isi nama di Sampul →" else "Siap Belajar!",
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.clickable { onNavigateModule(ModuleId.SAMPUL) },
                )
              }
            }
          }
        }
      }

      item {
        Column(modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth()) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.MenuBook,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
            )
            Text(
              text = "Menu Pembelajaran Penuh Warna",
              style = MaterialTheme.typography.headlineSmall,
              color = MaterialTheme.colorScheme.onBackground,
            )
          }
          Spacer(modifier = Modifier.height(10.dp))

          // 2-column vibrant gradient grid of the 8 modules
          homeMenuItems.chunked(2).forEachIndexed { rowIdx, pair ->
            AnimatedVisibility(
              visible = animateIn,
              enter = fadeIn(tween(240 + rowIdx * 70)) +
                slideInVertically(tween(240 + rowIdx * 70)) { it / 4 },
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                pair.forEach { item ->
                  ColorfulModuleCard(
                    item = item,
                    completed = item.module.route in state.completedModules,
                    onClick = { onNavigateModule(item.module) },
                    modifier = Modifier.weight(1f),
                  )
                }
              }
            }
          }
        }
      }
    }
  }

  if (showTeacherDialog) {
    AlertDialog(
      onDismissRequest = { showTeacherDialog = false },
      title = {
        Text(
          text = "Panel Kontrol Belajar Guru",
          style = MaterialTheme.typography.titleLarge,
        )
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = "SMAN 1 Balai Riam • Matematika Kelas X",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
          )
          ControlRow("Nama Siswa", state.displayStudentName)
          ControlRow("Kelas", state.studentClass)
          ControlRow("Durasi Belajar", "${state.formattedStudyTime} (Target ${state.targetMinutes} mnt)")
          ControlRow("Modul Diselesaikan", "${state.completedModules.size} dari 8 modul")
          ControlRow("Skor Terbaik Kuis", "${state.quizBestScore} / 100 (${state.quizAttempts}x coba)")
          ControlRow("Skor Studi Kasus HOTS", "${state.hotsBestScore} / 100 (${state.hotsSolvedIds.size}/3 kasus)")
          ControlRow("Status Refleksi", if (state.reflectionSubmitted) "Sudah diisi (${state.reflectionMood})" else "Belum diisi")
        }
      },
      confirmButton = {
        Button(onClick = { showTeacherDialog = false }) {
          Text("Tutup")
        }
      },
      dismissButton = {
        TextButton(
          onClick = {
            showTeacherDialog = false
            onNavigateModule(ModuleId.SAMPUL)
          },
        ) {
          Text("Ubah Identitas")
        }
      },
    )
  }
}

@Composable
private fun ControlRow(label: String, value: String) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Text(
      text = value,
      style = MaterialTheme.typography.bodyMedium,
      fontWeight = FontWeight.Bold,
      color = MaterialTheme.colorScheme.onSurface,
    )
  }
}

@Composable
private fun ColorfulModuleCard(
  item: HomeMenuItem,
  completed: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    onClick = onClick,
    modifier = modifier
      .height(142.dp)
      .testTag("menu_card_${item.module.route}"),
    shape = RoundedCornerShape(24.dp),
    shadowElevation = 5.dp,
  ) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(
          Brush.linearGradient(
            colors = listOf(item.startColor, item.endColor),
          ),
        )
        .padding(14.dp),
    ) {
      Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Box(
            modifier = Modifier
              .size(40.dp)
              .clip(RoundedCornerShape(14.dp))
              .background(Color.White.copy(alpha = 0.24f)),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = item.icon,
              contentDescription = item.module.title,
              tint = Color.White,
              modifier = Modifier.size(22.dp),
            )
          }

          if (completed) {
            Box(
              modifier = Modifier
                .clip(CircleShape)
                .background(Color.White)
                .padding(2.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = "Modul selesai",
                tint = SuccessGreen,
                modifier = Modifier.size(18.dp),
              )
            }
          } else {
            Surface(
              color = Color.White.copy(alpha = 0.24f),
              shape = RoundedCornerShape(50),
            ) {
              Text(
                text = item.module.numberLabel,
                style = MaterialTheme.typography.labelSmall,
                fontFamily = MonoFontFamily,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
              )
            }
          }
        }

        Column {
          Text(
            text = item.module.title,
            style = MaterialTheme.typography.titleMedium,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = item.module.subtitle,
            style = MaterialTheme.typography.labelMedium,
            color = Color.White.copy(alpha = 0.90f),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    }
  }
}
