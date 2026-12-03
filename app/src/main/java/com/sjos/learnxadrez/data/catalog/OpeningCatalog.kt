package com.sjos.learnxadrez.data.catalog

import com.sjos.learnxadrez.domain.chess.ChessEngine
import com.sjos.learnxadrez.domain.model.FlashCard
import com.sjos.learnxadrez.domain.model.Opening
import com.sjos.learnxadrez.domain.model.OpeningDifficulty
import com.sjos.learnxadrez.domain.model.PieceColor
import com.sjos.learnxadrez.domain.model.Square
import com.sjos.learnxadrez.domain.model.TheoryMoveStep

object OpeningCatalog {

  private data class RawMove(
    val label: String,
    val san: String,
    val from: String,
    val to: String,
    val explanation: String,
  )

  private fun buildSteps(moves: List<RawMove>): List<TheoryMoveStep> {
    var state = ChessEngine.parseFen(ChessEngine.STARTING_FEN)
    return moves.mapIndexed { idx, move ->
      val fromSq = Square.fromAlgebraic(move.from)
      val toSq = Square.fromAlgebraic(move.to)
      check(ChessEngine.isPseudoLegalMove(state, fromSq, toSq)) {
        "Invalid move in catalog: ${move.san} (${move.from}->${move.to}) at step ${idx + 1}"
      }
      state = ChessEngine.applyMove(state, fromSq, toSq)
      TheoryMoveStep(
        stepNumber = idx + 1,
        moveNumberLabel = move.label,
        san = move.san,
        from = fromSq,
        to = toSq,
        fenAfter = ChessEngine.toFen(state),
        explanation = move.explanation,
      )
    }
  }

  private fun cardFromLine(
    id: String,
    openingId: String,
    orderIndex: Int,
    steps: List<TheoryMoveStep>,
    targetStepIndex: Int,
    sideToMove: PieceColor,
    prompt: String,
    explanation: String,
    points: Int = 25,
  ): FlashCard {
    val fen =
      if (targetStepIndex == 0) {
        ChessEngine.STARTING_FEN
      } else {
        steps[targetStepIndex - 1].fenAfter
      }
    val prevStep = if (targetStepIndex > 0) steps[targetStepIndex - 1] else null
    val targetStep = steps[targetStepIndex]
    return FlashCard(
      id = id,
      openingId = openingId,
      orderIndex = orderIndex,
      fen = fen,
      sideToMove = sideToMove,
      prompt = prompt,
      expectedFrom = targetStep.from,
      expectedTo = targetStep.to,
      expectedSan = targetStep.san,
      explanation = explanation,
      points = points,
      previousMoveFrom = prevStep?.from,
      previousMoveTo = prevStep?.to,
    )
  }

  val openings: List<Opening> by lazy {
    listOf(
      buildItaliana(),
      buildSiciliana(),
      buildGambitoDaDama(),
      buildEspanhola(),
      buildFrancesa(),
      buildIndiaDoRei(),
    )
  }

  private val openingsById: Map<String, Opening> by lazy { openings.associateBy { it.id } }

  fun getById(id: String): Opening? = openingsById[id]

  private fun buildItaliana(): Opening {
    val mainLine =
      buildSteps(
        listOf(
          RawMove("1.", "e4", "e2", "e4", "Ocupa o centro imediatamente e abre caminho para a Dama e o Bispo de casas claras."),
          RawMove("1...", "e5", "e7", "e5", "As Pretas respondem simetricamente, lutando pelo controle das casas centrais."),
          RawMove("2.", "Cf3", "g1", "f3", "Desenvolve o Cavalo atacando o peão de e5 e preparando o roque pequeno."),
          RawMove("2...", "Cc6", "b8", "c6", "Defende o peão de e5 enquanto desenvolve uma peça em direção ao centro."),
          RawMove("3.", "Bc4", "f1", "c4", "Lance marca da Abertura Italiana! O Bispo aponta diretamente para f7, o ponto mais frágil das Pretas."),
          RawMove("3...", "Bc5", "f8", "c5", "As Pretas também desenvolvem o Bispo para uma diagonal ativa visando f2."),
          RawMove("4.", "c3", "c2", "c3", "Prepara o avanço d4 com apoio de peão para dominar todo o centro."),
          RawMove("4...", "Cf6", "g8", "f6", "Contra-ataca o peão de e4 e prepara o roque das Pretas."),
          RawMove("5.", "d4", "d2", "d4", "Golpeia o centro no momento ideal, ganhando tempo sobre o Bispo em c5."),
          RawMove("5...", "exd4", "e5", "d4", "As Pretas precisam capturar no centro para não perderem espaço."),
          RawMove("6.", "cxd4", "c3", "d4", "As Brancas retomam formando uma forte dupla central de peões em d4 e e4."),
          RawMove("6...", "Bb4+", "c5", "b4", "As Pretas dão xeque para ganhar tempo e completar o desenvolvimento."),
        )
      )

    val mateLine =
      buildSteps(
        listOf(
          RawMove("1.", "e4", "e2", "e4", "Início clássico controlando o centro."),
          RawMove("1...", "e5", "e7", "e5", "Resposta simétrica das Pretas."),
          RawMove("2.", "Cf3", "g1", "f3", "Desenvolvimento natural atacando e5."),
          RawMove("2...", "Cc6", "b8", "c6", "Defende o peão central."),
          RawMove("3.", "Bc4", "f1", "c4", "Bispo italiano mirando na casa f7."),
          RawMove("3...", "d6", "d7", "d6", "Defesa passiva que restringe o próprio Bispo de f8."),
          RawMove("4.", "Cc3", "b1", "c3", "Mais uma peça centralizada e pronta para o ataque."),
          RawMove("4...", "Bg4", "c8", "g4", "Cravada comum no Cavalo de f3, mas que pode sair caro!"),
          RawMove("5.", "h3", "h2", "h3", "Questiona o Bispo adversário."),
          RawMove("5...", "Bh5", "g4", "h5", "Erro clássico! Mantém a cravada acreditando estar seguro."),
          RawMove("6.", "Cxe5!", "f3", "e5", "Sacrifício brilhante de Dama (Mate de Légal): ignora a cravada visando f7!"),
          RawMove("6...", "Bxd1", "h5", "d1", "As Pretas aceitam a Dama, caindo na armadilha."),
          RawMove("7.", "Bxf7+", "c4", "f7", "Xeque decisivo em f7! O Rei só tem uma fuga."),
          RawMove("7...", "Re7", "e8", "e7", "Único lance legal do Rei preto."),
          RawMove("8.", "Cd5#", "c3", "d5", "Xeque-mate! Os dois Cavalos e o Bispo fecham todas as casas de fuga."),
        )
      )

    return Opening(
      id = "italiana",
      order = 1,
      name = "Abertura Italiana",
      ecoCode = "C50",
      subtitle = "Clássica, direta e ideal para aprender desenvolvimento rápido.",
      difficulty = OpeningDifficulty.INICIANTE,
      playerColor = PieceColor.WHITE,
      theoreticalSummary =
        "A Abertura Italiana (1. e4 e5 2. Cf3 Cc6 3. Bc4) é uma das aberturas mais antigas e instrutivas do xadrez. Ela ensina os três pilares fundamentais: controlar o centro, desenvolver peças menores rapidamente e proteger o Rei com o roque.",
      mainGoal =
        "Dominar o centro com d4 e pressionar o ponto vulnerável f7 com o Bispo de c4 e o Cavalo de f3.",
      checkmatePathSummary =
        "Quando o adversário joga de forma passiva ou crava seu Cavalo prematuramente (Mate de Légal), o sacrifício em e5 seguido de Bxf7+ e Cd5# leva diretamente ao xeque-mate em apenas 8 lances.",
      startingFen = ChessEngine.STARTING_FEN,
      mainLineSteps = mainLine,
      checkmateLineSteps = mateLine,
      flashCards =
        listOf(
          cardFromLine(
            id = "ita_1",
            openingId = "italiana",
            orderIndex = 1,
            steps = mainLine,
            targetStepIndex = 0,
            sideToMove = PieceColor.WHITE,
            prompt = "Primeiro lance da Abertura Italiana: ocupe o centro e libere o Bispo e a Dama.",
            explanation = "1. e4 controla d5 e f5 imediatamente e abre duas diagonais essenciais.",
            points = 20,
          ),
          cardFromLine(
            id = "ita_2",
            openingId = "italiana",
            orderIndex = 2,
            steps = mainLine,
            targetStepIndex = 4,
            sideToMove = PieceColor.WHITE,
            prompt = "As Pretas jogaram 2...Cc6. Qual é o lance que caracteriza a Abertura Italiana?",
            explanation = "3. Bc4 coloca o Bispo na diagonal mais perigosa, mirando em f7.",
            points = 25,
          ),
          cardFromLine(
            id = "ita_3",
            openingId = "italiana",
            orderIndex = 3,
            steps = mainLine,
            targetStepIndex = 6,
            sideToMove = PieceColor.WHITE,
            prompt = "Após 3...Bc5, como as Brancas preparam o avanço do peão para d4?",
            explanation = "4. c3 dá suporte ao avanço d4 para capturar o centro com dois peões.",
            points = 25,
          ),
          cardFromLine(
            id = "ita_4",
            openingId = "italiana",
            orderIndex = 4,
            steps = mateLine,
            targetStepIndex = 14,
            sideToMove = PieceColor.WHITE,
            prompt = "Mate de Légal! Após 7. Bxf7+ Re7, execute o lance de Cavalo que dá xeque-mate!",
            explanation = "8. Cd5# é xeque-mate puro: o Bispo de f7 e os Cavalos em e5 e d5 cobrem todas as fugas.",
            points = 35,
          ),
        ),
    )
  }

  private fun buildSiciliana(): Opening {
    val mainLine =
      buildSteps(
        listOf(
          RawMove("1.", "e4", "e2", "e4", "As Brancas abrem com o peão do Rei."),
          RawMove("1...", "c5", "c7", "c5", "A Defesa Siciliana! Luta pela casa d4 de forma assimétrica sem bloquear o centro."),
          RawMove("2.", "Cf3", "g1", "f3", "Prepara o avanço d4 com o Cavalo apoiando a casa central."),
          RawMove("2...", "d6", "d7", "d6", "Controla a casa e5 para impedir avanços incômodos das Brancas."),
          RawMove("3.", "d4", "d2", "d4", "As Brancas abrem o centro na Siciliana Aberta."),
          RawMove("3...", "cxd4", "c5", "d4", "Troca estratégica: as Pretas trocam um peão lateral por um peão central branco."),
          RawMove("4.", "Cxd4", "f3", "d4", "O Cavalo centraliza após a troca, mas abre a coluna c para as Pretas."),
          RawMove("4...", "Cf6", "g8", "f6", "Desenvolve o Cavalo atacando imediatamente o peão de e4."),
          RawMove("5.", "Cc3", "b1", "c3", "Defende e4 e desenvolve outra peça branca."),
          RawMove("5...", "a6", "a7", "a6", "Lance fino (Variante Najdorf): impede saltos de peças brancas em b5 e prepara expansão na ala da dama."),
        )
      )

    val attackLine =
      buildSteps(
        listOf(
          RawMove("1.", "e4", "e2", "e4", "Abertura do peão do Rei."),
          RawMove("1...", "c5", "c7", "c5", "Defesa Siciliana: foco em contra-jogo dinâmico."),
          RawMove("2.", "Cf3", "g1", "f3", "Desenvolvimento padrão."),
          RawMove("2...", "Cc6", "b8", "c6", "Desenvolve o Cavalo controlando d4 e e5."),
          RawMove("3.", "Bc4", "f1", "c4", "As Brancas visam f7, mas deixam o centro vulnerável."),
          RawMove("3...", "e6", "e7", "e6", "Bloqueia a diagonal do Bispo de c4 e prepara d5."),
          RawMove("4.", "d4", "d2", "d4", "Abre a posição central."),
          RawMove("4...", "cxd4", "c5", "d4", "Troca o peão lateral pelo peão central."),
          RawMove("5.", "Cxd4", "f3", "d4", "Retoma com o Cavalo."),
          RawMove("5...", "Bc5", "f8", "c5", "Pressiona o Cavalo em d4 e mira na casa f2."),
          RawMove("6.", "Be3", "c1", "e3", "Defende o Cavalo, mas enfraquece b2."),
          RawMove("6...", "Db6", "d8", "b6", "Bateria dupla! Ataca d4 e b2 simultaneamente com forte pressão tática."),
        )
      )

    return Opening(
      id = "siciliana",
      order = 2,
      name = "Defesa Siciliana",
      ecoCode = "B90",
      subtitle = "A resposta mais combativa contra 1. e4 para jogar pela vitória.",
      difficulty = OpeningDifficulty.INICIANTE,
      playerColor = PieceColor.BLACK,
      theoreticalSummary =
        "A Defesa Siciliana (1. e4 c5) evita a simetria e cria uma luta desequilibrada desde o primeiro lance. As Pretas ganham a coluna c semiaberta para suas Torres e têm maioria de peões no centro após trocar em d4.",
      mainGoal =
        "Trocar o peão de c5 pelo de d4, ativar a Torre na coluna c e gerar contra-ataque na ala da dama.",
      checkmatePathSummary =
        "Pressionando d4 e a diagonal a7-g1 com Bispo em c5 e Dama em b6, as Pretas forçam erros defensivos e abrem linhas diretas contra o Rei branco no meio-jogo.",
      startingFen = ChessEngine.STARTING_FEN,
      mainLineSteps = mainLine,
      checkmateLineSteps = attackLine,
      flashCards =
        listOf(
          cardFromLine(
            id = "sic_1",
            openingId = "siciliana",
            orderIndex = 1,
            steps = mainLine,
            targetStepIndex = 1,
            sideToMove = PieceColor.BLACK,
            prompt = "As Brancas jogaram 1. e4. Qual lance inicia a Defesa Siciliana?",
            explanation = "1...c5 combate o centro de forma assimétrica e prepara a abertura da coluna c.",
            points = 20,
          ),
          cardFromLine(
            id = "sic_2",
            openingId = "siciliana",
            orderIndex = 2,
            steps = mainLine,
            targetStepIndex = 5,
            sideToMove = PieceColor.BLACK,
            prompt = "As Brancas abriram o centro com 3. d4. Qual é o lance temático das Pretas?",
            explanation = "3...cxd4 troca um peão de ala por um peão central e cria desequilíbrio favorável.",
            points = 25,
          ),
          cardFromLine(
            id = "sic_3",
            openingId = "siciliana",
            orderIndex = 3,
            steps = mainLine,
            targetStepIndex = 7,
            sideToMove = PieceColor.BLACK,
            prompt = "Após 4. Cxd4, desenvolva uma peça atacando o peão branco de e4.",
            explanation = "4...Cf6 desenvolve com ganho de tempo ao pressionar e4.",
            points = 25,
          ),
          cardFromLine(
            id = "sic_4",
            openingId = "siciliana",
            orderIndex = 4,
            steps = attackLine,
            targetStepIndex = 11,
            sideToMove = PieceColor.BLACK,
            prompt = "Aproveite a posição de Bc5 e Be3 para criar ataque duplo contra d4 e b2!",
            explanation = "6...Db6 forma uma bateria poderosa na diagonal e pressiona d4 e b2 ao mesmo tempo.",
            points = 30,
          ),
        ),
    )
  }

  private fun buildGambitoDaDama(): Opening {
    val mainLine =
      buildSteps(
        listOf(
          RawMove("1.", "d4", "d2", "d4", "Controla e5 e c5, abrindo espaço para o Bispo de casas escuras."),
          RawMove("1...", "d5", "d7", "d5", "As Pretas ocupam o centro impedindo e4."),
          RawMove("2.", "c4", "c2", "c4", "O Gambito da Dama! Oferece o peão lateral para desviar o peão central de d5."),
          RawMove("2...", "e6", "e7", "e6", "Gambito da Dama Recusado: mantém o centro sólido em d5."),
          RawMove("3.", "Cc3", "b1", "c3", "Aumenta a pressão sobre d5 e controla e4."),
          RawMove("3...", "Cf6", "g8", "f6", "Desenvolve o Cavalo protegendo d5 e preparando o roque."),
          RawMove("4.", "Bg5", "c1", "g5", "Crava o Cavalo de f6 e pressiona indiretamente a defesa de d5."),
          RawMove("4...", "Be7", "f8", "e7", "Desfaz a cravada com tranquilidade e prepara o roque."),
          RawMove("5.", "e3", "e2", "e3", "Consolida o centro e libera o Bispo de f1 para entrar no jogo."),
          RawMove("5...", "O-O", "e8", "g8", "As Pretas colocam o Rei em segurança."),
          RawMove("6.", "Cf3", "g1", "f3", "Completa o desenvolvimento da ala do rei com excelente controle central."),
        )
      )

    val trapLine =
      buildSteps(
        listOf(
          RawMove("1.", "d4", "d2", "d4", "Abertura do peão da Dama."),
          RawMove("1...", "d5", "d7", "d5", "Resposta sólida."),
          RawMove("2.", "c4", "c2", "c4", "Gambito da Dama."),
          RawMove("2...", "dxc4", "d5", "c4", "As Pretas aceitam o gambito."),
          RawMove("3.", "e3", "e2", "e3", "Prepara a retomada imediata com o Bispo de f1."),
          RawMove("3...", "b5", "b7", "b5", "Erro ganancioso! Tentar segurar o peão de c4 abre brechas fatais."),
          RawMove("4.", "a4", "a2", "a4", "Ataca a base da cadeia de peões na ala da dama."),
          RawMove("4...", "c6", "c7", "c6", "Tenta sustentar b5 com outro peão."),
          RawMove("5.", "axb5", "a4", "b5", "Abre a coluna a e expõe a diagonal h1-a8."),
          RawMove("5...", "cxb5", "c6", "b5", "As Pretas retomam sem notar o golpe tático na grande diagonal."),
          RawMove("6.", "Df3!", "d1", "f3", "Golpe decisivo! Ataca a Torre indefesa em a8, conquistando vantagem vencedora."),
        )
      )

    return Opening(
      id = "gambito_dama",
      order = 3,
      name = "Gambito da Dama",
      ecoCode = "D37",
      subtitle = "Domínio posicional clássico com pressão imediata no centro.",
      difficulty = OpeningDifficulty.INTERMEDIARIO,
      playerColor = PieceColor.WHITE,
      theoreticalSummary =
        "O Gambito da Dama (1. d4 d5 2. c4) não é um sacrifício real: se as Pretas capturarem em c4, as Brancas recuperam o peão facilmente. É uma das armas mais sólidas e respeitadas em todos os níveis.",
      mainGoal =
        "Pressionar d5, desenvolver as peças com harmonia e punir qualquer tentativa das Pretas de segurar o peão de c4.",
      checkmatePathSummary =
        "Se as Pretas defenderem c4 de forma gananciosa com ...b5 e ...c6, a ruptura a4 seguida de Df3 ganha material decisivo e abre caminho para o ataque final.",
      startingFen = ChessEngine.STARTING_FEN,
      mainLineSteps = mainLine,
      checkmateLineSteps = trapLine,
      flashCards =
        listOf(
          cardFromLine(
            id = "qd_1",
            openingId = "gambito_dama",
            orderIndex = 1,
            steps = mainLine,
            targetStepIndex = 2,
            sideToMove = PieceColor.WHITE,
            prompt = "Após 1. d4 d5, qual lance define o Gambito da Dama?",
            explanation = "2. c4 desafia imediatamente o peão central de d5.",
            points = 25,
          ),
          cardFromLine(
            id = "qd_2",
            openingId = "gambito_dama",
            orderIndex = 2,
            steps = mainLine,
            targetStepIndex = 6,
            sideToMove = PieceColor.WHITE,
            prompt = "As Pretas jogaram 3...Cf6. Como aumentar a pressão sobre o centro com cravada?",
            explanation = "4. Bg5 crava o Cavalo de f6 e enfraquece o controle sobre d5.",
            points = 25,
          ),
          cardFromLine(
            id = "qd_3",
            openingId = "gambito_dama",
            orderIndex = 3,
            steps = trapLine,
            targetStepIndex = 6,
            sideToMove = PieceColor.WHITE,
            prompt = "As Pretas tentaram segurar o peão com 3...b5. Como destruir a estrutura delas?",
            explanation = "4. a4 ataca a base dos peões na ala da dama para abrir linhas.",
            points = 30,
          ),
          cardFromLine(
            id = "qd_4",
            openingId = "gambito_dama",
            orderIndex = 4,
            steps = trapLine,
            targetStepIndex = 10,
            sideToMove = PieceColor.WHITE,
            prompt = "Após 5...cxb5, encontre o golpe de Dama que ganha a Torre em a8!",
            explanation = "6. Df3! explora a diagonal aberta e captura a Torre ou peça menor das Pretas.",
            points = 30,
          ),
        ),
    )
  }

  private fun buildEspanhola(): Opening {
    val mainLine =
      buildSteps(
        listOf(
          RawMove("1.", "e4", "e2", "e4", "Abre o centro com o peão do Rei."),
          RawMove("1...", "e5", "e7", "e5", "Resposta simétrica das Pretas."),
          RawMove("2.", "Cf3", "g1", "f3", "Ataca o peão em e5 e desenvolve o Cavalo."),
          RawMove("2...", "Cc6", "b8", "c6", "Defende e5 naturalmente."),
          RawMove("3.", "Bb5", "f1", "b5", "A Abertura Espanhola (Ruy López)! Pressiona o defensor do peão de e5."),
          RawMove("3...", "a6", "a7", "a6", "Defesa Morphy: questiona o Bispo branco imediatamente."),
          RawMove("4.", "Ba4", "b5", "a4", "Mantém a pressão na diagonal rumo ao Rei preto."),
          RawMove("4...", "Cf6", "g8", "f6", "Contra-ataca o peão de e4."),
          RawMove("5.", "O-O", "e1", "g1", "Roque rápido! Deixa e4 protegido taticamente pela coluna e."),
          RawMove("5...", "Be7", "f8", "e7", "Prepara o roque das Pretas e bloqueia a coluna e."),
          RawMove("6.", "Te1", "f1", "e1", "Defende e4 solidamente e prepara c3 seguido de d4."),
        )
      )

    val mateLine =
      buildSteps(
        listOf(
          RawMove("1.", "e4", "e2", "e4", "Lance inicial central."),
          RawMove("1...", "e5", "e7", "e5", "Simetria central."),
          RawMove("2.", "Cf3", "g1", "f3", "Desenvolvimento com ataque."),
          RawMove("2...", "Cc6", "b8", "c6", "Defesa de e5."),
          RawMove("3.", "Bb5", "f1", "b5", "Abertura Espanhola."),
          RawMove("3...", "Cf6", "g8", "f6", "Defesa Berlim: ataca e4."),
          RawMove("4.", "O-O", "e1", "g1", "Roque das Brancas."),
          RawMove("4...", "Cg4", "f6", "g4", "Armadilha da Vara de Pescar! O Cavalo isca h3."),
          RawMove("5.", "h3", "h2", "h3", "As Brancas tentam expulsar o Cavalo."),
          RawMove("5...", "h5", "h7", "h5", "Brilhante! Se o Cavalo for capturado, a coluna h se abre!"),
          RawMove("6.", "hxg4", "h3", "g4", "Erro fatal das Brancas aceitando a isca."),
          RawMove("6...", "hxg4", "h5", "g4", "Retoma atacando o Cavalo de f3 e abrindo caminho para a Torre."),
          RawMove("7.", "Ce1", "f3", "e1", "Recua o Cavalo para tentar defender o roque."),
          RawMove("7...", "Dh4", "d8", "h4", "A Dama entra na coluna h ameaçando mate imediato em h2/h1!"),
          RawMove("8.", "f3", "f2", "f3", "Tenta dar espaço de fuga em f2 para o Rei."),
          RawMove("8...", "g3", "g4", "g3", "Fecha a porta! O peão em g3 corta f2 e h2."),
          RawMove("9.", "De2", "d1", "e2", "Qualquer defesa lenta falha diante do ataque direto."),
          RawMove("9...", "Dh2#", "h4", "h2", "Xeque-mate! O peão de g3 apoia a Dama e sela todas as fugas do Rei."),
        )
      )

    return Opening(
      id = "espanhola",
      order = 4,
      name = "Abertura Espanhola",
      ecoCode = "C84",
      subtitle = "Estratégia profunda e pressão duradoura sobre o centro.",
      difficulty = OpeningDifficulty.INTERMEDIARIO,
      playerColor = PieceColor.WHITE,
      theoreticalSummary =
        "Conhecida como Ruy López, a Abertura Espanhola (1. e4 e5 2. Cf3 Cc6 3. Bb5) cria pressão de longo prazo sobre o centro das Pretas antes mesmo do roque.",
      mainGoal =
        "Concluir o roque rapidamente, defender e4 com Te1 e construir um centro forte com c3 e d4.",
      checkmatePathSummary =
        "Na variante tática da Vara de Pescar, o tema de abertura da coluna h mostra como a coordenação Dama + Torre + peão em g3 leva a um xeque-mate imparável em h2.",
      startingFen = ChessEngine.STARTING_FEN,
      mainLineSteps = mainLine,
      checkmateLineSteps = mateLine,
      flashCards =
        listOf(
          cardFromLine(
            id = "esp_1",
            openingId = "espanhola",
            orderIndex = 1,
            steps = mainLine,
            targetStepIndex = 4,
            sideToMove = PieceColor.WHITE,
            prompt = "Após 2...Cc6, qual lance caracteriza a Abertura Espanhola?",
            explanation = "3. Bb5 pressiona o Cavalo de c6 que protege o peão central de e5.",
            points = 25,
          ),
          cardFromLine(
            id = "esp_2",
            openingId = "espanhola",
            orderIndex = 2,
            steps = mainLine,
            targetStepIndex = 6,
            sideToMove = PieceColor.WHITE,
            prompt = "As Pretas jogaram 3...a6. Mantenha a pressão com o Bispo!",
            explanation = "4. Ba4 preserva o Bispo na diagonal ativa sem ceder o par de bispos cedo.",
            points = 25,
          ),
          cardFromLine(
            id = "esp_3",
            openingId = "espanhola",
            orderIndex = 3,
            steps = mainLine,
            targetStepIndex = 8,
            sideToMove = PieceColor.WHITE,
            prompt = "Com 4...Cf6 atacando e4, qual é o lance padrão que protege o Rei?",
            explanation = "5. O-O coloca o Rei em segurança e ativa a Torre para a coluna e.",
            points = 30,
          ),
          cardFromLine(
            id = "esp_4",
            openingId = "espanhola",
            orderIndex = 4,
            steps = mateLine,
            targetStepIndex = 17,
            sideToMove = PieceColor.BLACK,
            prompt = "Finalize a Armadilha da Vara de Pescar! Dê xeque-mate no Rei branco!",
            explanation = "9...Dh2# é xeque-mate graças ao apoio decisivo do peão em g3.",
            points = 35,
          ),
        ),
    )
  }

  private fun buildFrancesa(): Opening {
    val mainLine =
      buildSteps(
        listOf(
          RawMove("1.", "e4", "e2", "e4", "As Brancas avançam o peão do Rei."),
          RawMove("1...", "e6", "e7", "e6", "Defesa Francesa! Prepara o avanço sólido ...d5 no próximo lance."),
          RawMove("2.", "d4", "d2", "d4", "As Brancas aproveitam para formar a dupla central."),
          RawMove("2...", "d5", "d7", "d5", "Ataca imediatamente o peão branco de e4."),
          RawMove("3.", "Cc3", "b1", "c3", "Defende e4 desenvolvendo o Cavalo."),
          RawMove("3...", "Bb4", "f8", "b4", "Variante Winawer! Crava o Cavalo defensor de e4."),
          RawMove("4.", "e5", "e4", "e5", "Ganha espaço e fixa o centro das Brancas."),
          RawMove("4...", "c5", "c7", "c5", "Golpe temático obrigatório na Francesa! Ataca a base da cadeia de peões em d4."),
          RawMove("5.", "a3", "a2", "a3", "Força uma decisão do Bispo em b4."),
          RawMove("5...", "Bxc3+", "b4", "c3", "As Pretas dobram os peões brancos da ala da dama."),
          RawMove("6.", "bxc3", "b2", "c3", "Retoma mantendo um centro forte, mas com fraquezas estruturais em c3."),
        )
      )

    val tacticalLine =
      buildSteps(
        listOf(
          RawMove("1.", "e4", "e2", "e4", "Abertura central."),
          RawMove("1...", "e6", "e7", "e6", "Defesa Francesa."),
          RawMove("2.", "d4", "d2", "d4", "Centro clássico."),
          RawMove("2...", "d5", "d7", "d5", "Desafia e4."),
          RawMove("3.", "Cc3", "b1", "c3", "Protege e4."),
          RawMove("3...", "Bb4", "f8", "b4", "Crava o Cavalo."),
          RawMove("4.", "Bd3", "f1", "d3", "Defesa passiva que permite ação rápida no centro."),
          RawMove("4...", "dxe4", "d5", "e4", "Abre o centro para explorar a cravada."),
          RawMove("5.", "Bxe4", "d3", "e4", "Retoma com o Bispo."),
          RawMove("5...", "Cf6", "g8", "f6", "Ataca o Bispo centralizado ganhando tempo."),
          RawMove("6.", "Bg5", "c1", "g5", "Crava o Cavalo de f6."),
          RawMove("6...", "c5", "c7", "c5", "Contra-ataca o centro em d4."),
          RawMove("7.", "Ce2", "g1", "e2", "Desenvolve reforçando c3."),
          RawMove("7...", "cxd4", "c5", "d4", "Abre a diagonal a5-e1."),
          RawMove("8.", "Cxd4", "e2", "d4", "Retoma o peão."),
          RawMove("8...", "Da5", "d8", "a5", "Ataca simultaneamente o Bispo em e4 e o Cavalo cravado em c3!"),
        )
      )

    return Opening(
      id = "francesa",
      order = 5,
      name = "Defesa Francesa",
      ecoCode = "C18",
      subtitle = "Estrutura sólida e contra-ataque implacável na cadeia de peões.",
      difficulty = OpeningDifficulty.AVANCADO,
      playerColor = PieceColor.BLACK,
      theoreticalSummary =
        "Na Defesa Francesa (1. e4 e6 2. d4 d5), as Pretas constroem uma cadeia de peões resistente para depois atacar a base branca em d4 com ...c5.",
      mainGoal =
        "Golpear a base da cadeia de peões brancos com ...c5 e explorar as fraquezas criadas após ...Bxc3+.",
      checkmatePathSummary =
        "Combinando a pressão de ...Bb4, ...c5 e ...Da5 sobre o Rei branco no centro, as Pretas conquistam vantagem material e conduzem o ataque decisivo.",
      startingFen = ChessEngine.STARTING_FEN,
      mainLineSteps = mainLine,
      checkmateLineSteps = tacticalLine,
      flashCards =
        listOf(
          cardFromLine(
            id = "fra_1",
            openingId = "francesa",
            orderIndex = 1,
            steps = mainLine,
            targetStepIndex = 3,
            sideToMove = PieceColor.BLACK,
            prompt = "Após 1. e4 e6 2. d4, qual é o golpe central obrigatório da Defesa Francesa?",
            explanation = "2...d5 ataca o peão de e4 apoiado por e6.",
            points = 25,
          ),
          cardFromLine(
            id = "fra_2",
            openingId = "francesa",
            orderIndex = 2,
            steps = mainLine,
            targetStepIndex = 5,
            sideToMove = PieceColor.BLACK,
            prompt = "As Brancas jogaram 3. Cc3. Como entrar na Variante Winawer cravando o Cavalo?",
            explanation = "3...Bb4 crava o Cavalo de c3 e pressiona e4.",
            points = 30,
          ),
          cardFromLine(
            id = "fra_3",
            openingId = "francesa",
            orderIndex = 3,
            steps = mainLine,
            targetStepIndex = 7,
            sideToMove = PieceColor.BLACK,
            prompt = "Após 4. e5, qual é a ruptura fundamental de peão contra a base d4?",
            explanation = "4...c5 ataca a base da cadeia branca em d4, criando contra-jogo imediato.",
            points = 30,
          ),
          cardFromLine(
            id = "fra_4",
            openingId = "francesa",
            orderIndex = 4,
            steps = tacticalLine,
            targetStepIndex = 15,
            sideToMove = PieceColor.BLACK,
            prompt = "Explore a cravada em c3 e o Bispo exposto em e4 com a Dama!",
            explanation = "8...Da5 cria ataque duplo letal contra c3 e e4.",
            points = 35,
          ),
        ),
    )
  }

  private fun buildIndiaDoRei(): Opening {
    val mainLine =
      buildSteps(
        listOf(
          RawMove("1.", "d4", "d2", "d4", "As Brancas iniciam pelo centro da Dama."),
          RawMove("1...", "Cf6", "g8", "f6", "Impede 2. e4 imediato e mantém flexibilidade."),
          RawMove("2.", "c4", "c2", "c4", "Ganha espaço central na ala da dama."),
          RawMove("2...", "g6", "g7", "g6", "Prepara o fianqueto do Bispo em g7."),
          RawMove("3.", "Cc3", "b1", "c3", "Desenvolve controlando d5 e preparando e4."),
          RawMove("3...", "Bg7", "f8", "g7", "O Bispo da Índia do Rei domina a grande diagonal escura."),
          RawMove("4.", "e4", "e2", "e4", "As Brancas constroem um centro amplo."),
          RawMove("4...", "d6", "d7", "d6", "Controla e5 e prepara a ruptura temática."),
          RawMove("5.", "Cf3", "g1", "f3", "Desenvolve e protege d4."),
          RawMove("5...", "O-O", "e8", "g8", "Rei em segurança antes de contra-atacar o centro."),
          RawMove("6.", "Be2", "f1", "e2", "Prepara o roque branco."),
          RawMove("6...", "e5", "e7", "e5", "Golpeia o centro branco para iniciar o plano de ataque na ala do rei!"),
        )
      )

    val attackLine =
      buildSteps(
        listOf(
          RawMove("1.", "d4", "d2", "d4", "Abertura de Dama."),
          RawMove("1...", "Cf6", "g8", "f6", "Desenvolvimento flexível."),
          RawMove("2.", "c4", "c2", "c4", "Expansão em c4."),
          RawMove("2...", "g6", "g7", "g6", "Prepara o fianqueto."),
          RawMove("3.", "Cc3", "b1", "c3", "Desenvolvimento central."),
          RawMove("3...", "Bg7", "f8", "g7", "Bispo fianquetado apontando para d4 e b2."),
          RawMove("4.", "e4", "e2", "e4", "Centro largo branco."),
          RawMove("4...", "d6", "d7", "d6", "Prepara e5 ou c5."),
          RawMove("5.", "Cf3", "g1", "f3", "Desenvolvimento natural."),
          RawMove("5...", "O-O", "e8", "g8", "Roque das Pretas."),
          RawMove("6.", "Bg5", "c1", "g5", "As Brancas cravam o Cavalo."),
          RawMove("6...", "h6", "h7", "h6", "Questiona o Bispo."),
          RawMove("7.", "Bh4", "g5", "h4", "Mantém a cravada."),
          RawMove("7...", "g5", "g6", "g5", "Expande na ala do rei ganhando espaço."),
          RawMove("8.", "Bg3", "h4", "g3", "Recua o Bispo."),
          RawMove("8...", "Ch5", "f6", "h5", "Prepara eliminar o Bispo e liberar ...f5!"),
          RawMove("9.", "Bd3", "f1", "d3", "Desenvolve o outro Bispo."),
          RawMove("9...", "Cxg3", "h5", "g3", "Elimina o Bispo defensor das casas escuras."),
          RawMove("10.", "hxg3", "h2", "g3", "Abre perigosamente a coluna h."),
          RawMove("10...", "g4", "g5", "g4", "Desaloja o Cavalo de f3 e libera a grande diagonal para Bg7!"),
        )
      )

    return Opening(
      id = "india_do_rei",
      order = 6,
      name = "Defesa Índia do Rei",
      ecoCode = "E90",
      subtitle = "Estilo hipermoderno com fianqueto e ataques explosivos ao Rei.",
      difficulty = OpeningDifficulty.AVANCADO,
      playerColor = PieceColor.BLACK,
      theoreticalSummary =
        "A Defesa Índia do Rei permite que as Brancas ocupem o centro com peões para depois atacá-lo com ...e5 e avançar na ala do rei. É uma das defesas favoritas de jogadores agressivos.",
      mainGoal =
        "Fianquetar o Bispo em g7, fazer o roque rápido e golpear o centro com ...e5 antes de lançar um ataque na ala do rei.",
      checkmatePathSummary =
        "Com o centro fechado, as Pretas avançam peões na ala do rei (...f5, ...g5-g4) com apoio da Dama e do Bispo em g7 até romper as defesas e alcançar o xeque-mate.",
      startingFen = ChessEngine.STARTING_FEN,
      mainLineSteps = mainLine,
      checkmateLineSteps = attackLine,
      flashCards =
        listOf(
          cardFromLine(
            id = "kid_1",
            openingId = "india_do_rei",
            orderIndex = 1,
            steps = mainLine,
            targetStepIndex = 3,
            sideToMove = PieceColor.BLACK,
            prompt = "Após 1. d4 Cf6 2. c4, prepare o fianqueto do Bispo na ala do rei.",
            explanation = "2...g6 abre a casa g7 para o poderoso Bispo da Índia do Rei.",
            points = 25,
          ),
          cardFromLine(
            id = "kid_2",
            openingId = "india_do_rei",
            orderIndex = 2,
            steps = mainLine,
            targetStepIndex = 5,
            sideToMove = PieceColor.BLACK,
            prompt = "Complete o fianqueto colocando o Bispo na grande diagonal escura.",
            explanation = "3...Bg7 protege o Rei e exerce pressão constante sobre d4 e o centro.",
            points = 25,
          ),
          cardFromLine(
            id = "kid_3",
            openingId = "india_do_rei",
            orderIndex = 3,
            steps = mainLine,
            targetStepIndex = 11,
            sideToMove = PieceColor.BLACK,
            prompt = "Após o roque e 6. Be2, execute a ruptura central clássica da Índia do Rei!",
            explanation = "6...e5 desafia o centro branco e abre espaço para as peças pretas.",
            points = 30,
          ),
          cardFromLine(
            id = "kid_4",
            openingId = "india_do_rei",
            orderIndex = 4,
            steps = attackLine,
            targetStepIndex = 19,
            sideToMove = PieceColor.BLACK,
            prompt = "Expulse o Cavalo de f3 e libere toda a potência do Bispo de g7!",
            explanation = "10...g4 ataca f3 e abre a grande diagonal h8-a1 para o ataque.",
            points = 35,
          ),
        ),
    )
  }
}
