package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "kuadrax_prefs")

data class StoredStudentProgress(
  val studentName: String = "",
  val studentClass: String = "X-1",
  val totalStudySeconds: Long = 0L,
  val targetMinutes: Int = 30,
  val completedModules: Set<String> = emptySet(),
  val quizBestScore: Int = 0,
  val quizLastScore: Int = 0,
  val quizAttempts: Int = 0,
  val hotsBestScore: Int = 0,
  val hotsSolvedIds: Set<String> = emptySet(),
  val challengeCompletedCount: Int = 0,
  val reflectionMood: String = "Antusias",
  val reflectionChecklist: Set<String> = emptySet(),
  val reflectionHighlight: String = "",
  val reflectionQuestion: String = "",
  val reflectionSubmitted: Boolean = false,
)

class StudyDataStore(private val context: Context) {

  private object Keys {
    val STUDENT_NAME = stringPreferencesKey("student_name")
    val STUDENT_CLASS = stringPreferencesKey("student_class")
    val STUDY_SECONDS = longPreferencesKey("study_seconds")
    val TARGET_MINUTES = intPreferencesKey("target_minutes")
    val COMPLETED_MODULES = stringSetPreferencesKey("completed_modules")
    val QUIZ_BEST = intPreferencesKey("quiz_best")
    val QUIZ_LAST = intPreferencesKey("quiz_last")
    val QUIZ_ATTEMPTS = intPreferencesKey("quiz_attempts")
    val HOTS_BEST = intPreferencesKey("hots_best")
    val HOTS_SOLVED = stringSetPreferencesKey("hots_solved")
    val CHALLENGE_COUNT = intPreferencesKey("challenge_count")
    val REFLECTION_MOOD = stringPreferencesKey("reflection_mood")
    val REFLECTION_CHECKLIST = stringSetPreferencesKey("reflection_checklist")
    val REFLECTION_HIGHLIGHT = stringPreferencesKey("reflection_highlight")
    val REFLECTION_QUESTION = stringPreferencesKey("reflection_question")
    val REFLECTION_SUBMITTED = booleanPreferencesKey("reflection_submitted")
  }

  val progressFlow: Flow<StoredStudentProgress> = context.dataStore.data.map { prefs ->
    StoredStudentProgress(
      studentName = prefs[Keys.STUDENT_NAME] ?: "",
      studentClass = prefs[Keys.STUDENT_CLASS] ?: "X-1",
      totalStudySeconds = prefs[Keys.STUDY_SECONDS] ?: 0L,
      targetMinutes = prefs[Keys.TARGET_MINUTES] ?: 30,
      completedModules = prefs[Keys.COMPLETED_MODULES] ?: emptySet(),
      quizBestScore = prefs[Keys.QUIZ_BEST] ?: 0,
      quizLastScore = prefs[Keys.QUIZ_LAST] ?: 0,
      quizAttempts = prefs[Keys.QUIZ_ATTEMPTS] ?: 0,
      hotsBestScore = prefs[Keys.HOTS_BEST] ?: 0,
      hotsSolvedIds = prefs[Keys.HOTS_SOLVED] ?: emptySet(),
      challengeCompletedCount = prefs[Keys.CHALLENGE_COUNT] ?: 0,
      reflectionMood = prefs[Keys.REFLECTION_MOOD] ?: "Antusias",
      reflectionChecklist = prefs[Keys.REFLECTION_CHECKLIST] ?: emptySet(),
      reflectionHighlight = prefs[Keys.REFLECTION_HIGHLIGHT] ?: "",
      reflectionQuestion = prefs[Keys.REFLECTION_QUESTION] ?: "",
      reflectionSubmitted = prefs[Keys.REFLECTION_SUBMITTED] ?: false,
    )
  }

  suspend fun saveProfile(name: String, studentClass: String, targetMinutes: Int) {
    context.dataStore.edit { prefs ->
      prefs[Keys.STUDENT_NAME] = name.trim()
      prefs[Keys.STUDENT_CLASS] = studentClass.trim().ifEmpty { "X-1" }
      prefs[Keys.TARGET_MINUTES] = targetMinutes
    }
  }

  suspend fun saveStudySeconds(seconds: Long) {
    context.dataStore.edit { prefs ->
      prefs[Keys.STUDY_SECONDS] = seconds
    }
  }

  suspend fun markModuleCompleted(moduleId: String) {
    context.dataStore.edit { prefs ->
      val current = prefs[Keys.COMPLETED_MODULES] ?: emptySet()
      prefs[Keys.COMPLETED_MODULES] = current + moduleId
    }
  }

  suspend fun saveQuizResult(score: Int) {
    context.dataStore.edit { prefs ->
      val best = prefs[Keys.QUIZ_BEST] ?: 0
      val attempts = prefs[Keys.QUIZ_ATTEMPTS] ?: 0
      prefs[Keys.QUIZ_LAST] = score
      prefs[Keys.QUIZ_BEST] = maxOf(best, score)
      prefs[Keys.QUIZ_ATTEMPTS] = attempts + 1
    }
  }

  suspend fun saveHotsProgress(solvedIds: Set<String>, score: Int) {
    context.dataStore.edit { prefs ->
      val best = prefs[Keys.HOTS_BEST] ?: 0
      prefs[Keys.HOTS_SOLVED] = solvedIds
      prefs[Keys.HOTS_BEST] = maxOf(best, score)
    }
  }

  suspend fun incrementChallengeCount() {
    context.dataStore.edit { prefs ->
      val current = prefs[Keys.CHALLENGE_COUNT] ?: 0
      prefs[Keys.CHALLENGE_COUNT] = current + 1
    }
  }

  suspend fun saveReflection(
    mood: String,
    checklist: Set<String>,
    highlight: String,
    question: String,
  ) {
    context.dataStore.edit { prefs ->
      prefs[Keys.REFLECTION_MOOD] = mood
      prefs[Keys.REFLECTION_CHECKLIST] = checklist
      prefs[Keys.REFLECTION_HIGHLIGHT] = highlight
      prefs[Keys.REFLECTION_QUESTION] = question
      prefs[Keys.REFLECTION_SUBMITTED] = true
    }
  }

  suspend fun resetStudyDuration() {
    context.dataStore.edit { prefs ->
      prefs[Keys.STUDY_SECONDS] = 0L
    }
  }
}
