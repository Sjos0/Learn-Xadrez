package com.sjos.learnxadrez.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import com.sjos.learnxadrez.domain.model.ChessPiece
import com.sjos.learnxadrez.domain.model.PieceColor
import com.sjos.learnxadrez.domain.model.PieceType
import com.sjos.learnxadrez.ui.theme.BlackPieceDetail
import com.sjos.learnxadrez.ui.theme.BlackPieceFill
import com.sjos.learnxadrez.ui.theme.BlackPieceStroke
import com.sjos.learnxadrez.ui.theme.WhitePieceDetail
import com.sjos.learnxadrez.ui.theme.WhitePieceFill
import com.sjos.learnxadrez.ui.theme.WhitePieceStroke

private val QUEEN_PEARL_COORDS = floatArrayOf(
  0.18f, 0.28f,
  0.39f, 0.20f,
  0.61f, 0.20f,
  0.82f, 0.28f,
)

class ChessPieceDrawCache {
  private class ScaledSpec(val s: Float) {
    val strokeWidth: Float = (s * 0.045f).coerceAtLeast(1.8f)
    val strokeStyle = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
    val shadowTopLeft = Offset(s * 0.18f, s * 0.80f)
    val shadowSize = Size(s * 0.64f, s * 0.11f)

    val pawnBody = Path().apply {
      moveTo(s * 0.25f, s * 0.84f)
      lineTo(s * 0.75f, s * 0.84f)
      lineTo(s * 0.70f, s * 0.73f)
      quadraticTo(s * 0.58f, s * 0.58f, s * 0.57f, s * 0.45f)
      lineTo(s * 0.63f, s * 0.42f)
      lineTo(s * 0.37f, s * 0.42f)
      lineTo(s * 0.43f, s * 0.45f)
      quadraticTo(s * 0.42f, s * 0.58f, s * 0.30f, s * 0.73f)
      close()
    }
    val pawnHeadCenter = Offset(s * 0.50f, s * 0.30f)
    val pawnHeadRadius = s * 0.14f
    val pawnCollarStart = Offset(s * 0.35f, s * 0.74f)
    val pawnCollarEnd = Offset(s * 0.65f, s * 0.74f)

    val rookBody = Path().apply {
      moveTo(s * 0.22f, s * 0.84f)
      lineTo(s * 0.78f, s * 0.84f)
      lineTo(s * 0.73f, s * 0.72f)
      lineTo(s * 0.67f, s * 0.72f)
      lineTo(s * 0.65f, s * 0.38f)
      lineTo(s * 0.73f, s * 0.32f)
      lineTo(s * 0.73f, s * 0.19f)
      lineTo(s * 0.63f, s * 0.19f)
      lineTo(s * 0.63f, s * 0.26f)
      lineTo(s * 0.55f, s * 0.26f)
      lineTo(s * 0.55f, s * 0.19f)
      lineTo(s * 0.45f, s * 0.19f)
      lineTo(s * 0.45f, s * 0.26f)
      lineTo(s * 0.37f, s * 0.26f)
      lineTo(s * 0.37f, s * 0.19f)
      lineTo(s * 0.27f, s * 0.19f)
      lineTo(s * 0.27f, s * 0.32f)
      lineTo(s * 0.35f, s * 0.38f)
      lineTo(s * 0.33f, s * 0.72f)
      lineTo(s * 0.27f, s * 0.72f)
      close()
    }
    val rookTopLineStart = Offset(s * 0.35f, s * 0.38f)
    val rookTopLineEnd = Offset(s * 0.65f, s * 0.38f)
    val rookBaseLineStart = Offset(s * 0.32f, s * 0.72f)
    val rookBaseLineEnd = Offset(s * 0.68f, s * 0.72f)

    val knightBody = Path().apply {
      moveTo(s * 0.23f, s * 0.84f)
      lineTo(s * 0.77f, s * 0.84f)
      lineTo(s * 0.73f, s * 0.72f)
      cubicTo(s * 0.77f, s * 0.44f, s * 0.70f, s * 0.24f, s * 0.50f, s * 0.17f)
      lineTo(s * 0.46f, s * 0.12f)
      lineTo(s * 0.40f, s * 0.21f)
      lineTo(s * 0.24f, s * 0.40f)
      lineTo(s * 0.27f, s * 0.49f)
      lineTo(s * 0.42f, s * 0.46f)
      lineTo(s * 0.49f, s * 0.42f)
      cubicTo(s * 0.44f, s * 0.56f, s * 0.34f, s * 0.61f, s * 0.29f, s * 0.72f)
      close()
    }
    val knightEyeCenter = Offset(s * 0.41f, s * 0.31f)
    val knightEyeRadius = s * 0.032f
    val knightManeStart = Offset(s * 0.56f, s * 0.25f)
    val knightManeEnd = Offset(s * 0.65f, s * 0.55f)

    val bishopBody = Path().apply {
      moveTo(s * 0.24f, s * 0.84f)
      lineTo(s * 0.76f, s * 0.84f)
      lineTo(s * 0.70f, s * 0.72f)
      cubicTo(s * 0.68f, s * 0.52f, s * 0.67f, s * 0.34f, s * 0.50f, s * 0.22f)
      cubicTo(s * 0.33f, s * 0.34f, s * 0.32f, s * 0.52f, s * 0.30f, s * 0.72f)
      close()
    }
    val bishopFinialCenter = Offset(s * 0.50f, s * 0.16f)
    val bishopFinialRadius = s * 0.06f
    val bishopSlashStart = Offset(s * 0.44f, s * 0.47f)
    val bishopSlashEnd = Offset(s * 0.58f, s * 0.34f)
    val bishopBaseLineStart = Offset(s * 0.35f, s * 0.70f)
    val bishopBaseLineEnd = Offset(s * 0.65f, s * 0.70f)

    val queenBody = Path().apply {
      moveTo(s * 0.22f, s * 0.84f)
      lineTo(s * 0.78f, s * 0.84f)
      lineTo(s * 0.73f, s * 0.69f)
      lineTo(s * 0.82f, s * 0.31f)
      lineTo(s * 0.65f, s * 0.49f)
      lineTo(s * 0.61f, s * 0.23f)
      lineTo(s * 0.50f, s * 0.46f)
      lineTo(s * 0.39f, s * 0.23f)
      lineTo(s * 0.35f, s * 0.49f)
      lineTo(s * 0.18f, s * 0.31f)
      lineTo(s * 0.27f, s * 0.69f)
      close()
    }
    val queenPearlOffsets = Array(4) { idx ->
      Offset(s * QUEEN_PEARL_COORDS[idx * 2], s * QUEEN_PEARL_COORDS[idx * 2 + 1])
    }
    val queenPearlRadius = s * 0.045f
    val queenBeltTopLeft = Offset(s * 0.28f, s * 0.68f)
    val queenBeltSize = Size(s * 0.44f, s * 0.055f)
    val queenBeltCorner = CornerRadius(s * 0.03f, s * 0.03f)

    val kingCrossVStart = Offset(s * 0.50f, s * 0.11f)
    val kingCrossVEnd = Offset(s * 0.50f, s * 0.27f)
    val kingCrossHStart = Offset(s * 0.42f, s * 0.17f)
    val kingCrossHEnd = Offset(s * 0.58f, s * 0.17f)
    val kingBody = Path().apply {
      moveTo(s * 0.23f, s * 0.84f)
      lineTo(s * 0.77f, s * 0.84f)
      lineTo(s * 0.72f, s * 0.68f)
      cubicTo(s * 0.83f, s * 0.45f, s * 0.74f, s * 0.29f, s * 0.56f, s * 0.34f)
      lineTo(s * 0.50f, s * 0.26f)
      lineTo(s * 0.44f, s * 0.34f)
      cubicTo(s * 0.26f, s * 0.29f, s * 0.17f, s * 0.45f, s * 0.28f, s * 0.68f)
      close()
    }
    val kingCenterLineStart = Offset(s * 0.50f, s * 0.34f)
    val kingCenterLineEnd = Offset(s * 0.50f, s * 0.66f)
    val kingBaseLineStart = Offset(s * 0.30f, s * 0.69f)
    val kingBaseLineEnd = Offset(s * 0.70f, s * 0.69f)
  }

  private var primarySpec: ScaledSpec? = null
  private var secondarySpec: ScaledSpec? = null

  private fun specFor(squareSize: Float): ScaledSpec {
    val first = primarySpec
    if (first != null && first.s == squareSize) return first
    val second = secondarySpec
    if (second != null && second.s == squareSize) {
      // Promote hit to MRU slot
      secondarySpec = first
      primarySpec = second
      return second
    }
    val created = ScaledSpec(squareSize)
    secondarySpec = first
    primarySpec = created
    return created
  }

  internal fun draw(
    scope: DrawScope,
    piece: ChessPiece,
    topLeft: Offset,
    squareSize: Float,
    alpha: Float,
  ) {
    val spec = specFor(squareSize)
    val fill =
      if (alpha >= 0.999f) {
        if (piece.color == PieceColor.WHITE) WhitePieceFill else BlackPieceFill
      } else {
        (if (piece.color == PieceColor.WHITE) WhitePieceFill else BlackPieceFill).copy(alpha = alpha)
      }
    val stroke =
      if (alpha >= 0.999f) {
        if (piece.color == PieceColor.WHITE) WhitePieceStroke else BlackPieceStroke
      } else {
        (if (piece.color == PieceColor.WHITE) WhitePieceStroke else BlackPieceStroke).copy(alpha = alpha)
      }
    val detail =
      if (alpha >= 0.999f) {
        if (piece.color == PieceColor.WHITE) WhitePieceDetail else BlackPieceDetail
      } else {
        (if (piece.color == PieceColor.WHITE) WhitePieceDetail else BlackPieceDetail).copy(alpha = alpha)
      }

    with(scope) {
      translate(left = topLeft.x, top = topLeft.y) {
        drawOval(
          color = Color.Black.copy(alpha = 0.16f * alpha),
          topLeft = spec.shadowTopLeft,
          size = spec.shadowSize,
        )

        val strokeStyle = spec.strokeStyle
        when (piece.type) {
          PieceType.PAWN -> {
            drawPath(spec.pawnBody, color = fill)
            drawPath(spec.pawnBody, color = stroke, style = strokeStyle)
            drawCircle(color = fill, radius = spec.pawnHeadRadius, center = spec.pawnHeadCenter)
            drawCircle(
              color = stroke,
              radius = spec.pawnHeadRadius,
              center = spec.pawnHeadCenter,
              style = strokeStyle,
            )
            drawLine(
              color = detail,
              start = spec.pawnCollarStart,
              end = spec.pawnCollarEnd,
              strokeWidth = spec.strokeWidth * 0.7f,
              cap = StrokeCap.Round,
            )
          }

          PieceType.ROOK -> {
            drawPath(spec.rookBody, color = fill)
            drawPath(spec.rookBody, color = stroke, style = strokeStyle)
            drawLine(
              color = detail,
              start = spec.rookTopLineStart,
              end = spec.rookTopLineEnd,
              strokeWidth = spec.strokeWidth * 0.75f,
              cap = StrokeCap.Round,
            )
            drawLine(
              color = detail,
              start = spec.rookBaseLineStart,
              end = spec.rookBaseLineEnd,
              strokeWidth = spec.strokeWidth * 0.75f,
              cap = StrokeCap.Round,
            )
          }

          PieceType.KNIGHT -> {
            drawPath(spec.knightBody, color = fill)
            drawPath(spec.knightBody, color = stroke, style = strokeStyle)
            drawCircle(
              color = stroke,
              radius = spec.knightEyeRadius,
              center = spec.knightEyeCenter,
            )
            drawLine(
              color = detail,
              start = spec.knightManeStart,
              end = spec.knightManeEnd,
              strokeWidth = spec.strokeWidth * 0.7f,
              cap = StrokeCap.Round,
            )
          }

          PieceType.BISHOP -> {
            drawPath(spec.bishopBody, color = fill)
            drawPath(spec.bishopBody, color = stroke, style = strokeStyle)
            drawCircle(
              color = fill,
              radius = spec.bishopFinialRadius,
              center = spec.bishopFinialCenter,
            )
            drawCircle(
              color = stroke,
              radius = spec.bishopFinialRadius,
              center = spec.bishopFinialCenter,
              style = strokeStyle,
            )
            drawLine(
              color = detail,
              start = spec.bishopSlashStart,
              end = spec.bishopSlashEnd,
              strokeWidth = spec.strokeWidth * 0.85f,
              cap = StrokeCap.Round,
            )
            drawLine(
              color = detail,
              start = spec.bishopBaseLineStart,
              end = spec.bishopBaseLineEnd,
              strokeWidth = spec.strokeWidth * 0.75f,
              cap = StrokeCap.Round,
            )
          }

          PieceType.QUEEN -> {
            drawPath(spec.queenBody, color = fill)
            drawPath(spec.queenBody, color = stroke, style = strokeStyle)
            val pearls = spec.queenPearlOffsets
            for (i in pearls.indices) {
              val center = pearls[i]
              drawCircle(color = fill, radius = spec.queenPearlRadius, center = center)
              drawCircle(
                color = stroke,
                radius = spec.queenPearlRadius,
                center = center,
                style = strokeStyle,
              )
            }
            drawRoundRect(
              color = detail,
              topLeft = spec.queenBeltTopLeft,
              size = spec.queenBeltSize,
              cornerRadius = spec.queenBeltCorner,
            )
          }

          PieceType.KING -> {
            val crossWidth = spec.strokeWidth * 1.15f
            drawLine(
              color = stroke,
              start = spec.kingCrossVStart,
              end = spec.kingCrossVEnd,
              strokeWidth = crossWidth,
              cap = StrokeCap.Round,
            )
            drawLine(
              color = stroke,
              start = spec.kingCrossHStart,
              end = spec.kingCrossHEnd,
              strokeWidth = crossWidth,
              cap = StrokeCap.Round,
            )
            drawPath(spec.kingBody, color = fill)
            drawPath(spec.kingBody, color = stroke, style = strokeStyle)
            drawLine(
              color = detail,
              start = spec.kingCenterLineStart,
              end = spec.kingCenterLineEnd,
              strokeWidth = spec.strokeWidth * 0.75f,
              cap = StrokeCap.Round,
            )
            drawLine(
              color = detail,
              start = spec.kingBaseLineStart,
              end = spec.kingBaseLineEnd,
              strokeWidth = spec.strokeWidth * 0.75f,
              cap = StrokeCap.Round,
            )
          }
        }
      }
    }
  }
}

fun DrawScope.drawChessPiece(
  piece: ChessPiece,
  topLeft: Offset,
  squareSize: Float,
  alpha: Float = 1f,
  cache: ChessPieceDrawCache? = null,
) {
  val activeCache = cache ?: ChessPieceDrawCache()
  activeCache.draw(this, piece, topLeft, squareSize, alpha)
}
