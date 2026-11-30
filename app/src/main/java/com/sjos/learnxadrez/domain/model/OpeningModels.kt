package com.sjos.learnxadrez.domain.model

enum class OpeningDifficulty(val label: String, val orderWeight: Int) {
  INICIANTE("Iniciante", 1),
  INTERMEDIARIO("Intermediário", 2),
  AVANCADO("Avançado", 3),
}

enum class UserRank(
  val title: String,
  val minPoints: Int,
  val maxPointsExclusive: Int?,
  val badgeDescription: String,
) {
  INICIANTE(
    title = "Iniciante",
    minPoints = 0,
    maxPointsExclusive = 200,
    badgeDescription = "Dando os primeiros passos no controle do centro e desenvolvimento.",
  ),
  INTERMEDIARIO(
    title = "Intermediário",
    minPoints = 200,
    maxPointsExclusive = 450,
    badgeDescription = "Reconhece padrões táticos e conduz linhas principais com segurança.",
  ),
  AVANCADO(
    title = "Avançado",
    minPoints = 450,
    maxPointsExclusive = null,
    badgeDescription = "Domina múltiplas aberturas e executa ataques até o xeque-mate.",
  ),
}

data class TheoryMoveStep(
  val stepNumber: Int,
  val moveNumberLabel: String,
  val san: String,
  val from: Square,
  val to: Square,
  val fenAfter: String,
  val explanation: String,
)

data class FlashCard(
  val id: String,
  val openingId: String,
  val orderIndex: Int,
  val fen: String,
  val sideToMove: PieceColor,
  val prompt: String,
  val expectedFrom: Square,
  val expectedTo: Square,
  val expectedSan: String,
  val explanation: String,
  val points: Int,
  val previousMoveFrom: Square? = null,
  val previousMoveTo: Square? = null,
)

data class Opening(
  val id: String,
  val order: Int,
  val name: String,
  val ecoCode: String,
  val subtitle: String,
  val difficulty: OpeningDifficulty,
  val playerColor: PieceColor,
  val theoreticalSummary: String,
  val mainGoal: String,
  val checkmatePathSummary: String,
  val startingFen: String,
  val mainLineSteps: List<TheoryMoveStep>,
  val checkmateLineSteps: List<TheoryMoveStep>,
  val flashCards: List<FlashCard>,
)

data class OpeningProgress(
  val openingId: String,
  val theoryCompleted: Boolean = false,
  val solvedCardIds: Set<String> = emptySet(),
  val totalAttempts: Int = 0,
  val totalCorrect: Int = 0,
  val lastStudiedAt: Long = 0L,
)

data class OpeningWithProgress(
  val opening: Opening,
  val progress: OpeningProgress,
  val masteryPercent: Int,
  val isMastered: Boolean,
)

data class UserStats(
  val totalPoints: Int,
  val rank: UserRank,
  val nextRank: UserRank?,
  val pointsToNextRank: Int,
  val rankProgressFraction: Float,
  val masteredOpeningsCount: Int,
  val totalOpeningsCount: Int,
  val totalAttempts: Int,
  val totalCorrect: Int,
  val hasCompletedOnboarding: Boolean,
  val lastStudiedOpeningId: String?,
) {
  val accuracyPercent: Int
    get() = if (totalAttempts == 0) 0 else ((totalCorrect * 100f) / totalAttempts).toInt()
}
