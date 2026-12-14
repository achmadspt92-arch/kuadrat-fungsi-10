package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.StoredStudentProgress
import com.example.data.StudyDataStore
import com.example.model.LearningRepository
import com.example.model.ModuleId
import com.example.model.QuadraticParams
import kotlin.math.abs
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LearningUiState(
  val studentName: String = "",
  val studentClass: String = "X-1",
  val totalStudySeconds: Long = 0L,
  val targetMinutes: Int = 30,
  val isTimerRunning: Boolean = true,
  val completedModules: Set<String> = emptySet(),

  // Simulation Lab state
  val simParams: QuadraticParams = QuadraticParams(1f, -2f, -3f),
  val activeChallengeIndex: Int = 0,
  val challengeMatched: Boolean = false,
  val challengeCompletedCount: Int = 0,

  // Quiz state
  val quizIndex: Int = 0,
  val quizSelectedOption: Int? = null,
  val quizScore: Int = 0,
  val quizStreak: Int = 0,
  val quizFinished: Boolean = false,
  val quizBestScore: Int = 0,
  val quizLastScore: Int = 0,
  val quizAttempts: Int = 0,

  // HOTS state
  val hotsSelectedCaseIndex: Int = 0,
  val hotsAnswers: Map<String, Int> = emptyMap(),
  val hotsRevealedHints: Set<String> = emptySet(),
  val hotsSolvedIds: Set<String> = emptySet(),
  val hotsBestScore: Int = 0,

  // Reflection state
  val reflectionMood: String = "Antusias",
  val reflectionChecklist: Set<String> = emptySet(),
  val reflectionHighlight: String = "",
  val reflectionQuestion: String = "",
  val reflectionSubmitted: Boolean = false,

  // Mascot tip index
  val mascotTipIndex: Int = 0,
) {
  val formattedStudyTime: String
    get() {
      val hrs = totalStudySeconds / 3600
      val mins = (totalStudySeconds % 3600) / 60
      val secs = totalStudySeconds % 60
      return if (hrs > 0) {
        String.format("%02d:%02d:%02d", hrs, mins, secs)
      } else {
        String.format("%02d:%02d", mins, secs)
      }
    }

  val targetProgress: Float
    get() {
      val targetSec = (targetMinutes * 60).coerceAtLeast(60)
      return (totalStudySeconds.toFloat() / targetSec.toFloat()).coerceIn(0f, 1f)
    }

  val displayStudentName: String
    get() = studentName.ifBlank { "Siswa Kelas X" }
}

class LearningViewModel(application: Application) : AndroidViewModel(application) {
  private val dataStore = StudyDataStore(application.applicationContext)

  private val _uiState = MutableStateFlow(LearningUiState())
  val uiState: StateFlow<LearningUiState> = _uiState.asStateFlow()

  private var initializedFromStore = false

  init {
    viewModelScope.launch {
      dataStore.progressFlow.collect { stored ->
        applyStoredProgress(stored)
      }
    }
    startStudyTimer()
  }

  private fun applyStoredProgress(stored: StoredStudentProgress) {
    _uiState.update { current ->
      if (!initializedFromStore) {
        initializedFromStore = true
        current.copy(
          studentName = stored.studentName,
          studentClass = stored.studentClass,
          totalStudySeconds = stored.totalStudySeconds,
          targetMinutes = stored.targetMinutes,
          completedModules = stored.completedModules,
          quizBestScore = stored.quizBestScore,
          quizLastScore = stored.quizLastScore,
          quizAttempts = stored.quizAttempts,
          hotsBestScore = stored.hotsBestScore,
          hotsSolvedIds = stored.hotsSolvedIds,
          challengeCompletedCount = stored.challengeCompletedCount,
          reflectionMood = stored.reflectionMood,
          reflectionChecklist = stored.reflectionChecklist,
          reflectionHighlight = stored.reflectionHighlight,
          reflectionQuestion = stored.reflectionQuestion,
          reflectionSubmitted = stored.reflectionSubmitted,
        )
      } else {
        current.copy(
          studentName = stored.studentName,
          studentClass = stored.studentClass,
          targetMinutes = stored.targetMinutes,
          completedModules = stored.completedModules,
          quizBestScore = stored.quizBestScore,
          quizLastScore = stored.quizLastScore,
          quizAttempts = stored.quizAttempts,
          hotsBestScore = stored.hotsBestScore,
          hotsSolvedIds = stored.hotsSolvedIds,
          challengeCompletedCount = stored.challengeCompletedCount,
          reflectionMood = stored.reflectionMood,
          reflectionChecklist = stored.reflectionChecklist,
          reflectionHighlight = stored.reflectionHighlight,
          reflectionQuestion = stored.reflectionQuestion,
          reflectionSubmitted = stored.reflectionSubmitted,
        )
      }
    }
  }

  private fun startStudyTimer() {
    viewModelScope.launch {
      var unsavedTicks = 0
      while (true) {
        delay(1000L)
        if (_uiState.value.isTimerRunning) {
          val nextSeconds = _uiState.value.totalStudySeconds + 1L
          _uiState.update { it.copy(totalStudySeconds = nextSeconds) }
          unsavedTicks++
          if (unsavedTicks >= 10) {
            unsavedTicks = 0
            dataStore.saveStudySeconds(nextSeconds)
          }
        }
      }
    }
  }

  fun toggleTimer() {
    val nextRunning = !_uiState.value.isTimerRunning
    _uiState.update { it.copy(isTimerRunning = nextRunning) }
    viewModelScope.launch {
      dataStore.saveStudySeconds(_uiState.value.totalStudySeconds)
    }
  }

  fun resetTimer() {
    _uiState.update { it.copy(totalStudySeconds = 0L) }
    viewModelScope.launch {
      dataStore.resetStudyDuration()
    }
  }

  fun saveStudentProfile(name: String, studentClass: String, targetMinutes: Int) {
    viewModelScope.launch {
      dataStore.saveProfile(name, studentClass, targetMinutes)
      dataStore.markModuleCompleted(ModuleId.SAMPUL.route)
    }
  }

  fun markModuleVisited(moduleId: ModuleId) {
    if (moduleId == ModuleId.HOME) return
    viewModelScope.launch {
      dataStore.markModuleCompleted(moduleId.route)
    }
  }

  fun nextMascotTip() {
    _uiState.update {
      it.copy(mascotTipIndex = (it.mascotTipIndex + 1) % LearningRepository.mascotTips.size)
    }
  }

  // Simulation Lab controls
  fun updateSimParams(a: Float? = null, b: Float? = null, c: Float? = null) {
    val current = _uiState.value.simParams
    val updated = QuadraticParams(
      a = a ?: current.a,
      b = b ?: current.b,
      c = c ?: current.c,
    )
    val challenge = LearningRepository.simulationChallenges[_uiState.value.activeChallengeIndex]
    val matched = isCloseParams(updated, challenge.target)
    val wasMatched = _uiState.value.challengeMatched
    _uiState.update {
      it.copy(simParams = updated, challengeMatched = matched)
    }
    if (matched && !wasMatched) {
      viewModelScope.launch {
        dataStore.incrementChallengeCount()
        dataStore.markModuleCompleted(ModuleId.SIMULASI.route)
      }
    }
  }

  fun selectPreset(params: QuadraticParams) {
    updateSimParams(params.a, params.b, params.c)
  }

  fun selectChallenge(index: Int) {
    val safeIndex = index.coerceIn(0, LearningRepository.simulationChallenges.lastIndex)
    val challenge = LearningRepository.simulationChallenges[safeIndex]
    val matched = isCloseParams(_uiState.value.simParams, challenge.target)
    _uiState.update {
      it.copy(activeChallengeIndex = safeIndex, challengeMatched = matched)
    }
  }

  private fun isCloseParams(p1: QuadraticParams, p2: QuadraticParams): Boolean {
    return abs(p1.a - p2.a) <= 0.15f &&
      abs(p1.b - p2.b) <= 0.25f &&
      abs(p1.c - p2.c) <= 0.25f
  }

  // Quiz actions
  fun selectQuizOption(optionIndex: Int) {
    val state = _uiState.value
    if (state.quizSelectedOption != null || state.quizFinished) return
    val question = LearningRepository.quizQuestions[state.quizIndex]
    val isCorrect = optionIndex == question.correctIndex
    val newStreak = if (isCorrect) state.quizStreak + 1 else 0
    val newScore = if (isCorrect) state.quizScore + 10 else state.quizScore
    _uiState.update {
      it.copy(
        quizSelectedOption = optionIndex,
        quizScore = newScore,
        quizStreak = newStreak,
      )
    }
  }

  fun nextQuizQuestion() {
    val state = _uiState.value
    if (state.quizIndex < LearningRepository.quizQuestions.lastIndex) {
      _uiState.update {
        it.copy(
          quizIndex = state.quizIndex + 1,
          quizSelectedOption = null,
        )
      }
    } else {
      val finalScore = state.quizScore
      _uiState.update { it.copy(quizFinished = true) }
      viewModelScope.launch {
        dataStore.saveQuizResult(finalScore)
        dataStore.markModuleCompleted(ModuleId.LATIHAN.route)
      }
    }
  }

  fun restartQuiz() {
    _uiState.update {
      it.copy(
        quizIndex = 0,
        quizSelectedOption = null,
        quizScore = 0,
        quizStreak = 0,
        quizFinished = false,
      )
    }
  }

  // HOTS actions
  fun selectHotsCase(index: Int) {
    _uiState.update {
      it.copy(hotsSelectedCaseIndex = index.coerceIn(0, LearningRepository.hotsCases.lastIndex))
    }
  }

  fun revealHotsHint(caseId: String) {
    _uiState.update {
      it.copy(hotsRevealedHints = it.hotsRevealedHints + caseId)
    }
  }

  fun answerHotsCase(caseId: String, optionIndex: Int) {
    val caseItem = LearningRepository.hotsCases.find { it.id == caseId } ?: return
    val updatedAnswers = _uiState.value.hotsAnswers + (caseId to optionIndex)
    val isCorrect = optionIndex == caseItem.correctIndex
    val updatedSolved = if (isCorrect) _uiState.value.hotsSolvedIds + caseId else _uiState.value.hotsSolvedIds
    val score = ((updatedSolved.size.toFloat() / LearningRepository.hotsCases.size) * 100).toInt()
    _uiState.update {
      it.copy(
        hotsAnswers = updatedAnswers,
        hotsSolvedIds = updatedSolved,
      )
    }
    viewModelScope.launch {
      dataStore.saveHotsProgress(updatedSolved, score)
      if (updatedSolved.size == LearningRepository.hotsCases.size) {
        dataStore.markModuleCompleted(ModuleId.HOTS.route)
      }
    }
  }

  // Reflection actions
  fun updateReflectionDraft(
    mood: String? = null,
    toggleChecklistItem: String? = null,
    highlight: String? = null,
    question: String? = null,
  ) {
    _uiState.update { state ->
      val nextChecklist = if (toggleChecklistItem != null) {
        if (toggleChecklistItem in state.reflectionChecklist) {
          state.reflectionChecklist - toggleChecklistItem
        } else {
          state.reflectionChecklist + toggleChecklistItem
        }
      } else {
        state.reflectionChecklist
      }
      state.copy(
        reflectionMood = mood ?: state.reflectionMood,
        reflectionChecklist = nextChecklist,
        reflectionHighlight = highlight ?: state.reflectionHighlight,
        reflectionQuestion = question ?: state.reflectionQuestion,
      )
    }
  }

  fun submitReflection() {
    val state = _uiState.value
    viewModelScope.launch {
      dataStore.saveReflection(
        mood = state.reflectionMood,
        checklist = state.reflectionChecklist,
        highlight = state.reflectionHighlight,
        question = state.reflectionQuestion,
      )
      dataStore.markModuleCompleted(ModuleId.REFLEKSI.route)
    }
  }

  fun buildTeacherReportHtml(): String {
    val s = _uiState.value
    return """
      <!DOCTYPE html>
      <html lang="id">
      <head><meta charset="UTF-8"><title>Laporan Belajar KuadraX - SMAN 1 Balai Riam</title></head>
      <body style="font-family:sans-serif;padding:24px;color:#1e293b;">
        <h2>Laporan Kemajuan Belajar - SMAN 1 Balai Riam</h2>
        <p><strong>Mata Pelajaran:</strong> Matematika (Kelas X SMA) | <strong>Materi:</strong> Fungsi Kuadrat</p>
        <hr/>
        <ul>
          <li><strong>Nama Siswa:</strong> ${s.displayStudentName}</li>
          <li><strong>Kelas:</strong> ${s.studentClass}</li>
          <li><strong>Durasi Belajar:</strong> ${s.formattedStudyTime} (Target: ${s.targetMinutes} menit)</li>
          <li><strong>Modul Selesai:</strong> ${s.completedModules.size} / 8</li>
          <li><strong>Skor Terbaik Latihan Soal:</strong> ${s.quizBestScore} / 100</li>
          <li><strong>Skor Terbaik Studi Kasus HOTS:</strong> ${s.hotsBestScore} / 100</li>
          <li><strong>Perasaan Belajar (Refleksi):</strong> ${s.reflectionMood}</li>
          <li><strong>Catatan Refleksi:</strong> ${s.reflectionHighlight.ifBlank { "-" }}</li>
        </ul>
      </body>
      </html>
    """.trimIndent()
  }

  fun buildTeacherReportPlainText(): String {
    val s = _uiState.value
    return buildString {
      appendLine("LAPORAN BELAJAR FUNGSI KUADRAT - SMAN 1 BALAI RIAM")
      appendLine("Nama Siswa : ${s.displayStudentName}")
      appendLine("Kelas      : ${s.studentClass}")
      appendLine("Durasi     : ${s.formattedStudyTime} (Target ${s.targetMinutes} menit)")
      appendLine("Progres    : ${s.completedModules.size}/8 modul")
      appendLine("Skor Kuis  : ${s.quizBestScore}/100")
      appendLine("Skor HOTS  : ${s.hotsBestScore}/100")
      appendLine("Refleksi   : ${s.reflectionMood} - ${s.reflectionHighlight.ifBlank { "Belum ada catatan" }}")
    }
  }

  override fun onCleared() {
    super.onCleared()
    // Best-effort snapshot already saved periodically
  }
}
