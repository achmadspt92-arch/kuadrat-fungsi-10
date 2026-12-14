package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.model.ModuleId
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.HotsScreen
import com.example.ui.screens.LatihanScreen
import com.example.ui.screens.MateriScreen
import com.example.ui.screens.PendahuluanScreen
import com.example.ui.screens.PenutupScreen
import com.example.ui.screens.RefleksiScreen
import com.example.ui.screens.SampulScreen
import com.example.ui.screens.SimulasiScreen
import com.example.ui.theme.KuadraXTheme
import com.example.viewmodel.LearningViewModel

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      KuadraXTheme {
        KuadraXApp()
      }
    }
  }
}

@Composable
fun KuadraXApp(viewModel: LearningViewModel = viewModel()) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val navController = rememberNavController()

  fun navigateTo(module: ModuleId) {
    viewModel.markModuleVisited(module)
    navController.navigate(module.route) {
      launchSingleTop = true
    }
  }

  fun goHome() {
    navController.popBackStack(ModuleId.HOME.route, inclusive = false)
  }

  NavHost(
    navController = navController,
    startDestination = ModuleId.HOME.route,
  ) {
    composable(ModuleId.HOME.route) {
      HomeScreen(
        state = state,
        onNavigateModule = { navigateTo(it) },
        onMascotTap = viewModel::nextMascotTip,
        onToggleTimer = viewModel::toggleTimer,
      )
    }

    composable(ModuleId.SAMPUL.route) {
      SampulScreen(
        state = state,
        onSaveProfile = viewModel::saveStudentProfile,
        onResetTimer = viewModel::resetTimer,
        onBack = { goHome() },
        onNextModule = { navigateTo(ModuleId.PENDAHULUAN) },
      )
    }

    composable(ModuleId.PENDAHULUAN.route) {
      PendahuluanScreen(
        state = state,
        onBack = { goHome() },
        onPrevModule = { navigateTo(ModuleId.SAMPUL) },
        onNextModule = { navigateTo(ModuleId.MATERI) },
      )
    }

    composable(ModuleId.MATERI.route) {
      MateriScreen(
        state = state,
        onBack = { goHome() },
        onPrevModule = { navigateTo(ModuleId.PENDAHULUAN) },
        onNextModule = { navigateTo(ModuleId.SIMULASI) },
      )
    }

    composable(ModuleId.SIMULASI.route) {
      SimulasiScreen(
        state = state,
        onUpdateParams = viewModel::updateSimParams,
        onSelectPreset = viewModel::selectPreset,
        onSelectChallenge = viewModel::selectChallenge,
        onBack = { goHome() },
        onPrevModule = { navigateTo(ModuleId.MATERI) },
        onNextModule = { navigateTo(ModuleId.LATIHAN) },
      )
    }

    composable(ModuleId.LATIHAN.route) {
      LatihanScreen(
        state = state,
        onSelectOption = viewModel::selectQuizOption,
        onNextQuestion = viewModel::nextQuizQuestion,
        onRestartQuiz = viewModel::restartQuiz,
        onBack = { goHome() },
        onPrevModule = { navigateTo(ModuleId.SIMULASI) },
        onNextModule = { navigateTo(ModuleId.HOTS) },
      )
    }

    composable(ModuleId.HOTS.route) {
      HotsScreen(
        state = state,
        onSelectCase = viewModel::selectHotsCase,
        onRevealHint = viewModel::revealHotsHint,
        onAnswerCase = viewModel::answerHotsCase,
        onBack = { goHome() },
        onPrevModule = { navigateTo(ModuleId.LATIHAN) },
        onNextModule = { navigateTo(ModuleId.REFLEKSI) },
      )
    }

    composable(ModuleId.REFLEKSI.route) {
      RefleksiScreen(
        state = state,
        onUpdateDraft = viewModel::updateReflectionDraft,
        onSubmitReflection = viewModel::submitReflection,
        onBack = { goHome() },
        onPrevModule = { navigateTo(ModuleId.HOTS) },
        onNextModule = { navigateTo(ModuleId.PENUTUP) },
      )
    }

    composable(ModuleId.PENUTUP.route) {
      PenutupScreen(
        state = state,
        onBuildHtmlReport = viewModel::buildTeacherReportHtml,
        onBuildPlainReport = viewModel::buildTeacherReportPlainText,
        onBack = { goHome() },
        onPrevModule = { navigateTo(ModuleId.REFLEKSI) },
        onGoHome = { goHome() },
      )
    }
  }
}
