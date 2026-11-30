package com.sjos.learnxadrez.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sjos.learnxadrez.domain.chess.ChessEngine
import com.sjos.learnxadrez.domain.model.ArrowStyle
import com.sjos.learnxadrez.domain.model.BoardArrow
import com.sjos.learnxadrez.domain.model.ChessBoardState
import com.sjos.learnxadrez.domain.model.Square
import com.sjos.learnxadrez.ui.theme.AmberGold
import com.sjos.learnxadrez.ui.theme.BoardDarkSquare
import com.sjos.learnxadrez.ui.theme.BoardFrameBlue
import com.sjos.learnxadrez.ui.theme.BoardLastMoveDark
import com.sjos.learnxadrez.ui.theme.BoardLastMoveLight
import com.sjos.learnxadrez.ui.theme.BoardLightSquare
import com.sjos.learnxadrez.ui.theme.BoardSelectedSquare
import com.sjos.learnxadrez.ui.theme.CoralError
import com.sjos.learnxadrez.ui.theme.EmeraldSuccess
import com.sjos.learnxadrez.ui.theme.JetBrainsMonoFamily
import com.sjos.learnxadrez.ui.theme.SkyBlue
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

@Composable
fun InteractiveChessBoard(
  boardState: ChessBoardState,
  isFlipped: Boolean = false,
  isInteractive: Boolean = true,
  arrows: List<BoardArrow> = emptyList(),
  feedbackSquare: Square? = null,
  isFeedbackCorrect: Boolean? = null,
  showLegalMoveDots: Boolean = true,
  onMoveAttempt: (from: Square, to: Square) -> Unit = { _, _ -> },
  modifier: Modifier = Modifier,
) {
  var selectedSquare by remember(boardState) { mutableStateOf<Square?>(null) }
  var draggedSquare by remember(boardState) { mutableStateOf<Square?>(null) }
  var dragPointerOffset by remember { mutableStateOf<Offset?>(null) }

  val latestBoardState by rememberUpdatedState(boardState)
  val latestFlipped by rememberUpdatedState(isFlipped)
  val latestInteractive by rememberUpdatedState(isInteractive)
  val latestOnMove by rememberUpdatedState(onMoveAttempt)

  val activeSquare = draggedSquare ?: selectedSquare
  val legalDots =
    remember(boardState, activeSquare, isInteractive, showLegalMoveDots) {
      if (isInteractive && showLegalMoveDots && activeSquare != null) {
        ChessEngine.legalDestinationSquares(boardState, activeSquare)
      } else {
        emptySet()
      }
    }

  val textMeasurer = rememberTextMeasurer()

  BoxWithConstraints(
    modifier = modifier.widthIn(max = 520.dp),
    contentAlignment = Alignment.Center,
  ) {
    Box(
      modifier =
        Modifier.aspectRatio(1f)
          .shadow(elevation = 14.dp, shape = RoundedCornerShape(18.dp))
          .clip(RoundedCornerShape(18.dp))
          .background(BoardFrameBlue)
          .border(2.dp, SkyBlue.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
          .padding(6.dp)
          .clip(RoundedCornerShape(12.dp))
          .testTag("chess_board")
          .semantics { contentDescription = "Tabuleiro de xadrez interativo" }
          .pointerInput(Unit) {
            awaitEachGesture {
              val down = awaitFirstDown(requireUnconsumed = false)
              if (!latestInteractive) return@awaitEachGesture

              val squareSizePx = size.width / 8f
              val startSquare = offsetToSquare(down.position, squareSizePx, latestFlipped) ?: return@awaitEachGesture
              val downPiece = latestBoardState.pieces[startSquare]
              val canPickPiece =
                downPiece != null && downPiece.color == latestBoardState.sideToMove

              var isDragging = false
              var lastPos = down.position

              while (true) {
                val event = awaitPointerEvent()
                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                lastPos = change.position

                if (!change.pressed) {
                  change.consume()
                  if (isDragging) {
                    val dropSquare = offsetToSquare(lastPos, squareSizePx, latestFlipped)
                    if (dropSquare != null && dropSquare != startSquare) {
                      latestOnMove(startSquare, dropSquare)
                    }
                    draggedSquare = null
                    dragPointerOffset = null
                    selectedSquare = null
                  } else {
                    // Handle Tap-to-Select / Tap-to-Move
                    val currentSelected = selectedSquare
                    if (currentSelected == null) {
                      if (canPickPiece) {
                        selectedSquare = startSquare
                      }
                    } else if (currentSelected == startSquare) {
                      selectedSquare = null
                    } else {
                      if (canPickPiece) {
                        selectedSquare = startSquare
                      } else {
                        latestOnMove(currentSelected, startSquare)
                        selectedSquare = null
                      }
                    }
                  }
                  break
                }

                val distance = hypot(
                  (change.position.x - down.position.x).toDouble(),
                  (change.position.y - down.position.y).toDouble(),
                )
                if (!isDragging && distance > viewConfiguration.touchSlop && canPickPiece) {
                  isDragging = true
                  draggedSquare = startSquare
                  selectedSquare = startSquare
                }

                if (isDragging) {
                  change.consume()
                  dragPointerOffset = change.position
                }
              }
            }
          }
    ) {
      Canvas(modifier = Modifier.fillMaxSize()) {
        val squareSize = size.width / 8f

        // 1. Draw 64 squares + highlights + coordinates
        for (file in 0..7) {
          for (rank in 0..7) {
            val sq = Square(file, rank)
            val isLight = (file + rank) % 2 != 0
            val topLeft = squareToTopLeft(sq, squareSize, isFlipped)

            val isLastMove = sq == boardState.lastMoveFrom || sq == boardState.lastMoveTo
            val baseColor =
              when {
                isLastMove && isLight -> BoardLastMoveLight
                isLastMove && !isLight -> BoardLastMoveDark
                isLight -> BoardLightSquare
                else -> BoardDarkSquare
              }

            drawRect(
              color = baseColor,
              topLeft = topLeft,
              size = Size(squareSize, squareSize),
            )

            if (sq == selectedSquare) {
              drawRect(
                color = BoardSelectedSquare,
                topLeft = topLeft,
                size = Size(squareSize, squareSize),
              )
            }

            if (sq == feedbackSquare && isFeedbackCorrect != null) {
              val feedbackTint =
                if (isFeedbackCorrect) EmeraldSuccess.copy(alpha = 0.45f)
                else CoralError.copy(alpha = 0.45f)
              drawRect(
                color = feedbackTint,
                topLeft = topLeft,
                size = Size(squareSize, squareSize),
              )
            }

            // Rank numbers on left visual column, File letters on bottom visual row
            val visualCol = if (isFlipped) 7 - file else file
            val visualRow = if (isFlipped) rank else 7 - rank
            val coordColor = if (isLight) BoardDarkSquare else BoardLightSquare

            if (visualCol == 0) {
              drawCoordinateLabel(
                textMeasurer = textMeasurer,
                label = ('1' + rank).toString(),
                topLeft = topLeft + Offset(squareSize * 0.07f, squareSize * 0.05f),
                color = coordColor,
                squareSize = squareSize,
              )
            }
            if (visualRow == 7) {
              drawCoordinateLabel(
                textMeasurer = textMeasurer,
                label = ('a' + file).toString(),
                topLeft = topLeft + Offset(squareSize * 0.78f, squareSize * 0.72f),
                color = coordColor,
                squareSize = squareSize,
              )
            }
          }
        }

        // 2. Legal move indicators for selected or dragged piece
        legalDots.forEach { target ->
          val center = squareToCenter(target, squareSize, isFlipped)
          val hasTargetPiece = boardState.pieces.containsKey(target)
          if (hasTargetPiece) {
            drawCircle(
              color = BoardFrameBlue.copy(alpha = 0.35f),
              radius = squareSize * 0.44f,
              center = center,
              style = Stroke(width = squareSize * 0.08f),
            )
          } else {
            drawCircle(
              color = BoardFrameBlue.copy(alpha = 0.28f),
              radius = squareSize * 0.16f,
              center = center,
            )
          }
        }

        // 3. Draw static pieces (excluding currently dragged piece)
        boardState.pieces.forEach { (square, piece) ->
          if (square != draggedSquare) {
            val topLeft = squareToTopLeft(square, squareSize, isFlipped)
            drawChessPiece(piece = piece, topLeft = topLeft, squareSize = squareSize)
          } else {
            // Subtle ghost at origin while dragging
            val topLeft = squareToTopLeft(square, squareSize, isFlipped)
            drawChessPiece(piece = piece, topLeft = topLeft, squareSize = squareSize, alpha = 0.32f)
          }
        }

        // 4. Draw instructional / feedback arrows
        arrows.forEach { arrow ->
          drawBoardArrow(
            arrow = arrow,
            squareSize = squareSize,
            isFlipped = isFlipped,
          )
        }

        // 5. Draw floating dragged piece on top
        val activeDragSq = draggedSquare
        val pointerPos = dragPointerOffset
        if (activeDragSq != null && pointerPos != null) {
          val piece = boardState.pieces[activeDragSq]
          if (piece != null) {
            val liftedSize = squareSize * 1.18f
            val topLeft = Offset(pointerPos.x - liftedSize / 2f, pointerPos.y - liftedSize / 2f)
            drawCircle(
              color = SkyBlue.copy(alpha = 0.25f),
              radius = liftedSize * 0.52f,
              center = pointerPos,
            )
            drawChessPiece(piece = piece, topLeft = topLeft, squareSize = liftedSize)
          }
        }
      }
    }
  }
}

private fun DrawScope.drawCoordinateLabel(
  textMeasurer: TextMeasurer,
  label: String,
  topLeft: Offset,
  color: Color,
  squareSize: Float,
) {
  val fontSizeSp = (squareSize * 0.20f / density).coerceIn(8f, 12f).sp
  val layoutResult =
    textMeasurer.measure(
      text = label,
      style =
        TextStyle(
          fontFamily = JetBrainsMonoFamily,
          fontWeight = FontWeight.Bold,
          fontSize = fontSizeSp,
          color = color.copy(alpha = 0.85f),
        ),
    )
  drawText(textLayoutResult = layoutResult, topLeft = topLeft)
}

private fun DrawScope.drawBoardArrow(
  arrow: BoardArrow,
  squareSize: Float,
  isFlipped: Boolean,
) {
  val start = squareToCenter(arrow.from, squareSize, isFlipped)
  val end = squareToCenter(arrow.to, squareSize, isFlipped)
  val dx = end.x - start.x
  val dy = end.y - start.y
  val length = hypot(dx.toDouble(), dy.toDouble()).toFloat()
  if (length < 1f) return

  val angle = atan2(dy.toDouble(), dx.toDouble()).toFloat()
  val headLength = squareSize * 0.34f
  val shaftEnd =
    Offset(
      end.x - cos(angle) * (headLength * 0.72f),
      end.y - sin(angle) * (headLength * 0.72f),
    )

  val arrowColor =
    when (arrow.style) {
      ArrowStyle.HINT -> AmberGold.copy(alpha = 0.88f)
      ArrowStyle.CORRECT -> EmeraldSuccess.copy(alpha = 0.90f)
      ArrowStyle.CORRECTION -> CoralError.copy(alpha = 0.90f)
    }

  drawLine(
    color = arrowColor,
    start = start,
    end = shaftEnd,
    strokeWidth = squareSize * 0.14f,
    cap = StrokeCap.Round,
  )

  val wingAngle = 0.52f
  val leftWing =
    Offset(
      end.x - headLength * cos(angle - wingAngle),
      end.y - headLength * sin(angle - wingAngle),
    )
  val rightWing =
    Offset(
      end.x - headLength * cos(angle + wingAngle),
      end.y - headLength * sin(angle + wingAngle),
    )

  val headPath =
    Path().apply {
      moveTo(end.x, end.y)
      lineTo(leftWing.x, leftWing.y)
      lineTo(rightWing.x, rightWing.y)
      close()
    }
  drawPath(path = headPath, color = arrowColor)
}

private fun squareToTopLeft(square: Square, squareSize: Float, isFlipped: Boolean): Offset {
  val col = if (isFlipped) 7 - square.file else square.file
  val row = if (isFlipped) square.rank else 7 - square.rank
  return Offset(col * squareSize, row * squareSize)
}

private fun squareToCenter(square: Square, squareSize: Float, isFlipped: Boolean): Offset {
  val topLeft = squareToTopLeft(square, squareSize, isFlipped)
  return Offset(topLeft.x + squareSize / 2f, topLeft.y + squareSize / 2f)
}

private fun offsetToSquare(offset: Offset, squareSize: Float, isFlipped: Boolean): Square? {
  if (squareSize <= 0f) return null
  val col = (offset.x / squareSize).toInt()
  val row = (offset.y / squareSize).toInt()
  if (col !in 0..7 || row !in 0..7) return null
  val file = if (isFlipped) 7 - col else col
  val rank = if (isFlipped) row else 7 - row
  return Square(file, rank)
}
