package com.example.model

import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sqrt

enum class ModuleId(
  val route: String,
  val numberLabel: String,
  val title: String,
  val subtitle: String,
) {
  HOME("home", "Beranda", "Menu Utama", "Jelajahi semua modul"),
  SAMPUL("sampul", "01", "Halaman Sampul", "Identitas siswa, sekolah & durasi"),
  PENDAHULUAN("pendahuluan", "02", "Pendahuluan", "Tujuan belajar & apersepsi parabola"),
  MATERI("materi", "03", "Uraian Materi", "Peta konsep, ringkasan & contoh"),
  SIMULASI("simulasi", "04", "Pendalaman", "Simulasi grafik parabola dinamis"),
  LATIHAN("latihan", "05", "Latihan Soal", "Kuis interaktif berhadiah skor"),
  HOTS("hots", "06", "Studi Kasus HOTS", "Analisis masalah dunia nyata"),
  REFLEKSI("refleksi", "07", "Refleksi", "Evaluasi pengalaman belajarmu"),
  PENUTUP("penutup", "08", "Penutup", "Referensi, laporan & pengembang"),
}

data class QuadraticParams(
  val a: Float = 1f,
  val b: Float = -2f,
  val c: Float = -3f,
) {
  val isQuadratic: Boolean get() = abs(a) > 0.01f

  val discriminant: Float get() = b * b - 4f * a * c

  val axisOfSymmetry: Float get() = if (isQuadratic) -b / (2f * a) else 0f

  val vertexY: Float get() = if (isQuadratic) -discriminant / (4f * a) else c

  val roots: List<Float>
    get() {
      if (!isQuadratic) {
        return if (abs(b) > 0.01f) listOf(-c / b) else emptyList()
      }
      val d = discriminant
      return when {
        d > 0.001f -> {
          val sqrtD = sqrt(d)
          listOf((-b - sqrtD) / (2f * a), (-b + sqrtD) / (2f * a)).sorted()
        }
        abs(d) <= 0.001f -> listOf(-b / (2f * a))
        else -> emptyList()
      }
    }

  fun evaluate(x: Float): Float = a * x * x + b * x + c

  fun formattedFormula(): String {
    val aStr = formatLeadingCoeff(a, "x²")
    val bStr = formatMiddleCoeff(b, "x")
    val cStr = formatConstant(c, hasPrevious = aStr.isNotEmpty() || bStr.isNotEmpty())
    val body = buildString {
      append(aStr)
      append(bStr)
      append(cStr)
    }.trim()
    return "f(x) = ${body.ifEmpty { "0" }}"
  }

  val directionLabel: String
    get() = when {
      a > 0.01f -> "Terbuka ke Atas (Nilai Minimum)"
      a < -0.01f -> "Terbuka ke Bawah (Nilai Maksimum)"
      else -> "Garis Lurus (a = 0 bukan fungsi kuadrat)"
    }

  val discriminantLabel: String
    get() = when {
      !isQuadratic -> "Linear (a = 0)"
      discriminant > 0.01f -> "D > 0: Memotong sumbu X di 2 titik"
      abs(discriminant) <= 0.01f -> "D = 0: Menyinggung sumbu X di 1 titik"
      a > 0f -> "D < 0 & a > 0: Definit Positif (selalu di atas sumbu X)"
      else -> "D < 0 & a < 0: Definit Negatif (selalu di bawah sumbu X)"
    }

  private fun formatNum(value: Float): String {
    val rounded = (value * 100f).roundToInt() / 100f
    return if (abs(rounded - rounded.roundToInt()) < 0.01f) {
      rounded.roundToInt().toString()
    } else {
      String.format("%.2f", rounded).trimEnd('0').trimEnd('.')
    }
  }

  private fun formatLeadingCoeff(coeff: Float, suffix: String): String {
    if (abs(coeff) < 0.01f) return ""
    return when {
      abs(coeff - 1f) < 0.01f -> suffix
      abs(coeff + 1f) < 0.01f -> "-$suffix"
      else -> "${formatNum(coeff)}$suffix"
    }
  }

  private fun formatMiddleCoeff(coeff: Float, suffix: String): String {
    if (abs(coeff) < 0.01f) return ""
    val sign = if (coeff > 0) " + " else " - "
    val mag = abs(coeff)
    val magStr = if (abs(mag - 1f) < 0.01f) "" else formatNum(mag)
    return "$sign$magStr$suffix"
  }

  private fun formatConstant(coeff: Float, hasPrevious: Boolean): String {
    if (abs(coeff) < 0.01f) return ""
    return if (!hasPrevious) {
      formatNum(coeff)
    } else {
      val sign = if (coeff > 0) " + " else " - "
      "$sign${formatNum(abs(coeff))}"
    }
  }
}

data class ConceptNode(
  val id: String,
  val title: String,
  val formula: String,
  val summary: String,
  val children: List<String> = emptyList(),
)

data class WorkedExample(
  val id: String,
  val title: String,
  val problem: String,
  val steps: List<String>,
  val finalAnswer: String,
  val graphParams: QuadraticParams? = null,
)

data class QuizQuestion(
  val id: Int,
  val category: String,
  val question: String,
  val options: List<String>,
  val correctIndex: Int,
  val explanation: String,
  val graphParams: QuadraticParams? = null,
)

data class HotsCase(
  val id: String,
  val badge: String,
  val title: String,
  val contextStory: String,
  val question: String,
  val hint: String,
  val options: List<String>,
  val correctIndex: Int,
  val reasoningSteps: List<String>,
  val graphParams: QuadraticParams,
  val xAxisTitle: String,
  val yAxisTitle: String,
  val xRange: ClosedFloatingPointRange<Float>,
  val yRange: ClosedFloatingPointRange<Float>,
)

data class SimulationChallenge(
  val id: Int,
  val title: String,
  val instruction: String,
  val target: QuadraticParams,
)

object LearningRepository {

  val mascotTips = listOf(
    "Halo! Ketuk aku kalau butuh semangat belajar Fungsi Kuadrat!",
    "Ingat ya: jika a > 0 parabola tersenyum (terbuka ke atas)!",
    "Jika a < 0 parabola cemberut (terbuka ke bawah)!",
    "Sumbu simetri selalu berada tepat di tengah: x = -b / (2a).",
    "Diskriminan D = b² - 4ac menentukan banyak titik potong sumbu X!",
    "Titik potong sumbu Y selalu berada di koordinat (0, c). Mudah kan?",
  )

  val conceptNodes = listOf(
    ConceptNode(
      id = "bentuk_umum",
      title = "1. Bentuk Umum",
      formula = "f(x) = ax² + bx + c, a ≠ 0",
      summary = "Fungsi polinomial berderajat dua. Koefisien a menentukan arah bukaan dan kelengkungan parabola.",
      children = listOf("Koefisien a", "Koefisien b", "Konstanta c"),
    ),
    ConceptNode(
      id = "unsur_grafik",
      title = "2. Unsur Utama Grafik",
      formula = "xp = -b/(2a) , yp = -D/(4a)",
      summary = "Setiap parabola simetris terhadap garis x = xp dan memiliki titik puncak (xp, yp) sebagai titik balik maksimum atau minimum.",
      children = listOf("Sumbu Simetri", "Titik Puncak", "Titik Potong Sumbu X & Y"),
    ),
    ConceptNode(
      id = "diskriminan",
      title = "3. Peran Diskriminan",
      formula = "D = b² - 4ac",
      summary = "D > 0 memotong sumbu X di 2 titik; D = 0 menyinggung sumbu X di 1 titik; D < 0 tidak memotong sumbu X (definit).",
      children = listOf("D > 0 (2 Akar)", "D = 0 (1 Akar)", "D < 0 (Definit)"),
    ),
    ConceptNode(
      id = "menyusun",
      title = "4. Menyusun Fungsi Kuadrat",
      formula = "f(x) = a(x - xp)² + yp",
      summary = "Persamaan kuadrat dapat dibentuk dari grafik jika diketahui titik puncak + 1 titik lain, atau 2 titik potong sumbu X + 1 titik lain.",
      children = listOf("Dari Titik Puncak", "Dari Akar x1, x2", "Dari 3 Titik"),
    ),
  )

  val workedExamples = listOf(
    WorkedExample(
      id = "ex1",
      title = "Contoh 1: Menentukan Titik Puncak & Sumbu Simetri",
      problem = "Tentukan sumbu simetri dan titik puncak dari fungsi f(x) = x² - 4x + 3!",
      steps = listOf(
        "Identifikasi koefisien: a = 1, b = -4, c = 3.",
        "Hitung sumbu simetri: xp = -b / (2a) = -(-4) / (2 × 1) = 4 / 2 = 2.",
        "Substitusi xp = 2 ke f(x): yp = f(2) = (2)² - 4(2) + 3 = 4 - 8 + 3 = -1.",
        "Karena a = 1 > 0, parabola terbuka ke atas sehingga (2, -1) adalah titik balik minimum.",
      ),
      finalAnswer = "Sumbu simetri x = 2 dan titik puncak minimum (2, -1).",
      graphParams = QuadraticParams(1f, -4f, 3f),
    ),
    WorkedExample(
      id = "ex2",
      title = "Contoh 2: Analisis Diskriminan & Titik Potong Sumbu",
      problem = "Selidiki titik potong sumbu X dan sumbu Y dari fungsi f(x) = -x² + 2x + 3!",
      steps = listOf(
        "Koefisien: a = -1, b = 2, c = 3. Karena a < 0, parabola terbuka ke bawah.",
        "Titik potong sumbu Y saat x = 0: f(0) = 3 → titik (0, 3).",
        "Cek diskriminan: D = b² - 4ac = 2² - 4(-1)(3) = 4 + 12 = 16 > 0 (ada 2 akar real).",
        "Faktorkan -x² + 2x + 3 = 0 → -(x - 3)(x + 1) = 0 → x = 3 atau x = -1.",
      ),
      finalAnswer = "Memotong sumbu X di (-1, 0) & (3, 0), serta sumbu Y di (0, 3).",
      graphParams = QuadraticParams(-1f, 2f, 3f),
    ),
    WorkedExample(
      id = "ex3",
      title = "Contoh 3: Menyusun Fungsi dari Titik Puncak",
      problem = "Sebuah parabola memiliki titik puncak (1, -4) dan melalui titik (3, 0). Tentukan persamaannya!",
      steps = listOf(
        "Gunakan bentuk puncak: f(x) = a(x - xp)² + yp dengan xp = 1 dan yp = -4.",
        "Persamaan sementara: f(x) = a(x - 1)² - 4.",
        "Substitusi titik (3, 0): 0 = a(3 - 1)² - 4 → 4 = 4a → a = 1.",
        "Jabarkan: f(x) = 1(x - 1)² - 4 = x² - 2x + 1 - 4 = x² - 2x - 3.",
      ),
      finalAnswer = "Fungsi kuadratnya adalah f(x) = x² - 2x - 3.",
      graphParams = QuadraticParams(1f, -2f, -3f),
    ),
  )

  val simulationChallenges = listOf(
    SimulationChallenge(
      id = 1,
      title = "Tantangan 1: Lembah Simetris",
      instruction = "Atur slider a, b, c agar kurva biru tepat berimpit dengan kurva target putus-putus: f(x) = x² - 4x + 3",
      target = QuadraticParams(1f, -4f, 3f),
    ),
    SimulationChallenge(
      id = 2,
      title = "Tantangan 2: Kubah Maksimum",
      instruction = "Buat parabola terbuka ke bawah dengan titik puncak di (0, 4): f(x) = -x² + 4",
      target = QuadraticParams(-1f, 0f, 4f),
    ),
    SimulationChallenge(
      id = 3,
      title = "Tantangan 3: Sentuh Sumbu X",
      instruction = "Sesuaikan a, b, c agar parabola menyinggung sumbu X tepat di x = -1: f(x) = x² + 2x + 1",
      target = QuadraticParams(1f, 2f, 1f),
    ),
  )

  val quizQuestions = listOf(
    QuizQuestion(
      id = 1,
      category = "Bentuk Umum & Arah",
      question = "Diketahui f(x) = -2x² + 4x + 5. Pernyataan yang benar tentang grafiknya adalah...",
      options = listOf(
        "Terbuka ke atas dan memiliki nilai minimum",
        "Terbuka ke bawah dan memiliki nilai maksimum",
        "Terbuka ke bawah dan memotong sumbu Y di (0, -2)",
        "Berbentuk garis lurus melalui titik asal",
      ),
      correctIndex = 1,
      explanation = "Karena a = -2 < 0, grafik terbuka ke bawah sehingga memiliki titik balik maksimum.",
    ),
    QuizQuestion(
      id = 2,
      category = "Sumbu Simetri",
      question = "Persamaan sumbu simetri dari fungsi kuadrat f(x) = 2x² - 8x + 5 adalah...",
      options = listOf("x = -2", "x = 2", "x = 4", "x = -4"),
      correctIndex = 1,
      explanation = "Sumbu simetri x = -b / (2a) = -(-8) / (2 × 2) = 8 / 4 = 2.",
    ),
    QuizQuestion(
      id = 3,
      category = "Titik Puncak",
      question = "Koordinat titik puncak grafik f(x) = x² - 6x + 5 adalah...",
      options = listOf("(3, -4)", "(-3, 4)", "(3, 5)", "(6, -4)"),
      correctIndex = 0,
      explanation = "xp = -(-6)/(2·1) = 3. Lalu yp = 3² - 6(3) + 5 = 9 - 18 + 5 = -4. Jadi puncaknya (3, -4).",
      graphParams = QuadraticParams(1f, -6f, 5f),
    ),
    QuizQuestion(
      id = 4,
      category = "Diskriminan",
      question = "Nilai diskriminan dari f(x) = x² - 4x + 4 dan sifat grafiknya adalah...",
      options = listOf(
        "D = 16, memotong sumbu X di 2 titik",
        "D = 0, menyinggung sumbu X di 1 titik",
        "D = -16, tidak memotong sumbu X",
        "D = 8, memotong sumbu Y di (0, 8)",
      ),
      correctIndex = 1,
      explanation = "D = (-4)² - 4(1)(4) = 16 - 16 = 0. Karena D = 0, kurva menyinggung sumbu X di satu titik (2, 0).",
      graphParams = QuadraticParams(1f, -4f, 4f),
    ),
    QuizQuestion(
      id = 5,
      category = "Titik Potong Sumbu Y",
      question = "Titik potong grafik fungsi f(x) = 3x² - 5x - 6 terhadap sumbu Y adalah...",
      options = listOf("(0, 3)", "(0, -5)", "(0, -6)", "(-6, 0)"),
      correctIndex = 2,
      explanation = "Sumbu Y dipotong saat x = 0, sehingga f(0) = 3(0)² - 5(0) - 6 = -6. Koordinatnya (0, -6).",
    ),
    QuizQuestion(
      id = 6,
      category = "Akar-akar Kuadrat",
      question = "Titik potong grafik f(x) = x² - x - 6 terhadap sumbu X adalah...",
      options = listOf(
        "(-2, 0) dan (3, 0)",
        "(2, 0) dan (-3, 0)",
        "(-1, 0) dan (6, 0)",
        "(1, 0) dan (-6, 0)",
      ),
      correctIndex = 0,
      explanation = "x² - x - 6 = 0 difaktorkan menjadi (x - 3)(x + 2) = 0, sehingga x = 3 atau x = -2.",
      graphParams = QuadraticParams(1f, -1f, -6f),
    ),
    QuizQuestion(
      id = 7,
      category = "Definit Positif",
      question = "Fungsi kuadrat f(x) = x² + 2x + 5 selalu bernilai positif untuk semua x real karena...",
      options = listOf(
        "a > 0 dan D > 0",
        "a > 0 dan D < 0",
        "a < 0 dan D < 0",
        "b > 0 dan c > 0",
      ),
      correctIndex = 1,
      explanation = "a = 1 > 0 (terbuka ke atas) dan D = 2² - 4(1)(5) = -16 < 0 (tidak menyentuh sumbu X), disebut definit positif.",
      graphParams = QuadraticParams(1f, 2f, 5f),
    ),
    QuizQuestion(
      id = 8,
      category = "Menyusun Fungsi",
      question = "Fungsi kuadrat dengan titik puncak (2, 1) yang melalui titik (0, 5) adalah...",
      options = listOf(
        "f(x) = x² - 4x + 5",
        "f(x) = x² + 4x + 5",
        "f(x) = 2x² - 8x + 5",
        "f(x) = -x² + 4x + 5",
      ),
      correctIndex = 0,
      explanation = "f(x) = a(x - 2)² + 1. Melalui (0,5): 5 = a(-2)² + 1 → 4a = 4 → a = 1. Jadi f(x) = (x - 2)² + 1 = x² - 4x + 5.",
    ),
    QuizQuestion(
      id = 9,
      category = "Nilai Ekstrem",
      question = "Nilai maksimum dari fungsi f(x) = -x² + 6x - 2 adalah...",
      options = listOf("3", "7", "9", "-2"),
      correctIndex = 1,
      explanation = "xp = -6 / (2(-1)) = 3. Nilai maksimum f(3) = -(3)² + 6(3) - 2 = -9 + 18 - 2 = 7.",
    ),
    QuizQuestion(
      id = 10,
      category = "Pergeseran Grafik",
      question = "Jika grafik f(x) = x² digeser ke kanan 2 satuan dan ke bawah 3 satuan, persamaannya menjadi...",
      options = listOf(
        "f(x) = (x + 2)² - 3",
        "f(x) = (x - 2)² - 3",
        "f(x) = (x - 2)² + 3",
        "f(x) = (x + 2)² + 3",
      ),
      correctIndex = 1,
      explanation = "Pergeseran titik puncak dari (0, 0) menjadi (2, -3) menghasilkan f(x) = (x - 2)² - 3.",
    ),
  )

  val hotsCases = listOf(
    HotsCase(
      id = "hots_1",
      badge = "KASUS 1 • OLAHRAGA",
      title = "Tendangan Bebas Melengkung",
      contextStory = "Dalam pertandingan antar kelas di SMAN 1 Balai Riam, Budi menendang bola dari ketinggian 1 meter. Tinggi bola h (meter) setelah t detik dimodelkan oleh h(t) = -t² + 4t + 1 (dalam skala lintasan lambat).",
      question = "Pada detik ke berapa bola mencapai tinggi maksimum, dan berapakah tinggi maksimum bola tersebut?",
      hint = "Cari koordinat titik puncak (tp, hp) dengan tp = -b / (2a) dari a = -1, b = 4, c = 1.",
      options = listOf(
        "Detik ke-2, tinggi maksimum 5 meter",
        "Detik ke-4, tinggi maksimum 5 meter",
        "Detik ke-2, tinggi maksimum 9 meter",
        "Detik ke-1, tinggi maksimum 4 meter",
      ),
      correctIndex = 0,
      reasoningSteps = listOf(
        "Diketahui a = -1, b = 4, c = 1.",
        "Waktu mencapai puncak: tp = -b / (2a) = -4 / (2 × -1) = 2 detik.",
        "Substitusi t = 2: h(2) = -(2)² + 4(2) + 1 = -4 + 8 + 1 = 5 meter.",
        "Jadi bola mencapai puncak 5 meter pada detik ke-2.",
      ),
      graphParams = QuadraticParams(-1f, 4f, 1f),
      xAxisTitle = "Waktu t (detik)",
      yAxisTitle = "Tinggi h (meter)",
      xRange = -1f..5.5f,
      yRange = -1f..6.5f,
    ),
    HotsCase(
      id = "hots_2",
      badge = "KASUS 2 • ARSITEKTUR",
      title = "Terowongan Lengkung Parabola",
      contextStory = "Sebuah gerbang terowongan berbentuk parabola memiliki sumbu simetri di tengah jalan (x = 0). Lebar dasar terowongan adalah 6 meter (dari x = -3 hingga x = 3) dan tinggi puncak lengkungan tepat di tengah adalah 4,5 meter. Persamaannya: y = -0,5x² + 4,5.",
      question = "Sebuah mobil boks logistik memiliki lebar 4 meter (x = -2 sampai x = 2) dan tinggi 3 meter. Apakah mobil boks tersebut dapat melewati tengah terowongan dengan aman?",
      hint = "Cek tinggi lengkungan y saat sisi samping mobil berada di x = 2! Bandingkan nilai y(2) dengan tinggi mobil 3 meter.",
      options = listOf(
        "Tidak bisa, tinggi terowongan di x = 2 hanya 2,5 meter (< 3 m)",
        "Bisa, karena puncak terowongan 4,5 meter (> 3 m)",
        "Bisa, tinggi terowongan di x = 2 adalah 3,5 meter (> 3 m)",
        "Tepat menyentuh atap karena tinggi di x = 2 sama dengan 3 meter",
      ),
      correctIndex = 0,
      reasoningSteps = listOf(
        "Karena lebar mobil 4 meter dan berada di tengah, sisi kiri-kanan mobil berada di x = -2 dan x = 2.",
        "Hitung tinggi atap terowongan di x = 2: y = -0,5(2)² + 4,5 = -0,5(4) + 4,5 = -2 + 4,5 = 2,5 meter.",
        "Tinggi mobil boks adalah 3 meter, sedangkan ruang di tepi mobil hanya 2,5 meter.",
        "Kesimpulan HOTS: Mobil boks TIDAK BISA lewat karena tersangkut di bagian atap lengkung!",
      ),
      graphParams = QuadraticParams(-0.5f, 0f, 4.5f),
      xAxisTitle = "Lebar Jalan x (m)",
      yAxisTitle = "Tinggi y (m)",
      xRange = -4f..4f,
      yRange = -0.5f..5.5f,
    ),
    HotsCase(
      id = "hots_3",
      badge = "KASUS 3 • KEWIRAUSAHAAN",
      title = "Optimalisasi Lahan Kebun Sekolah",
      contextStory = "Kelompok P5 SMAN 1 Balai Riam ingin memagari kebun hidroponik persegi panjang di sisi tembok sekolah (hanya 3 sisi yang perlu kawat pagar: 2 lebar x dan 1 panjang). Total panjang kawat tersedia adalah 8 meter (skala puluhan meter), sehingga luas kebun L(x) = x(8 - 2x) = -2x² + 8x.",
      question = "Berapakah ukuran lebar x agar luas kebun menjadi maksimum, dan berapa luas maksimumnya (dalam skala model)?",
      hint = "Cari titik puncak dari L(x) = -2x² + 8x dengan a = -2, b = 8, c = 0.",
      options = listOf(
        "Lebar x = 2, Luas maksimum = 8 satuan luas",
        "Lebar x = 4, Luas maksimum = 16 satuan luas",
        "Lebar x = 1, Luas maksimum = 6 satuan luas",
        "Lebar x = 3, Luas maksimum = 6 satuan luas",
      ),
      correctIndex = 0,
      reasoningSteps = listOf(
        "Dari L(x) = -2x² + 8x, kita punya a = -2, b = 8, c = 0.",
        "Sumbu simetri: xp = -8 / (2 × -2) = -8 / -4 = 2.",
        "Luas maksimum: L(2) = -2(2)² + 8(2) = -8 + 16 = 8 satuan luas.",
        "Jika panjang pagar total 80 m (10× skala), lebar optimal 20 m, panjang 40 m, luas 800 m²!",
      ),
      graphParams = QuadraticParams(-2f, 8f, 0f),
      xAxisTitle = "Lebar x",
      yAxisTitle = "Luas L(x)",
      xRange = -0.5f..4.5f,
      yRange = -1f..9.5f,
    ),
  )
}
