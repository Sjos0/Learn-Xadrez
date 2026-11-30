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
import com.sjos.learnxadrez.domain.model.ChessPiece
import com.sjos.learnxadrez.domain.model.PieceColor
import com.sjos.learnxadrez.domain.model.PieceType
import com.sjos.learnxadrez.ui.theme.BlackPieceDetail
import com.sjos.learnxadrez.ui.theme.BlackPieceFill
import com.sjos.learnxadrez.ui.theme.BlackPieceStroke
import com.sjos.learnxadrez.ui.theme.WhitePieceDetail
import com.sjos.learnxadrez.ui.theme.WhitePieceFill
import com.sjos.learnxadrez.ui.theme.WhitePieceStroke

fun DrawScope.drawChessPiece(
  piece: ChessPiece,
  topLeft: Offset,
  squareSize: Float,
  alpha: Float = 1f,
) {
  val s = squareSize
  val x0 = topLeft.x
  val y0 = topLeft.y
  val fillColor =
    (if (piece.color == PieceColor.WHITE) WhitePieceFill else BlackPieceFill).copy(alpha = alpha)
  val strokeColor =
    (if (piece.color == PieceColor.WHITE) WhitePieceStroke else BlackPieceStroke).copy(alpha = alpha)
  val detailColor =
    (if (piece.color == PieceColor.WHITE) WhitePieceDetail else BlackPieceDetail).copy(alpha = alpha)

  val strokeWidth = (s * 0.045f).coerceAtLeast(1.8f)
  val strokeStyle = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)

  // Subtle drop shadow under piece base for depth
  drawOval(
    color = Color.Black.copy(alpha = 0.16f * alpha),
    topLeft = Offset(x0 + s * 0.18f, y0 + s * 0.80f),
    size = Size(s * 0.64f, s * 0.11f),
  )

  when (piece.type) {
    PieceType.PAWN -> drawPawn(x0, y0, s, fillColor, strokeColor, detailColor, strokeStyle)
    PieceType.ROOK -> drawRook(x0, y0, s, fillColor, strokeColor, detailColor, strokeStyle)
    PieceType.KNIGHT -> drawKnight(x0, y0, s, fillColor, strokeColor, detailColor, strokeStyle)
    PieceType.BISHOP -> drawBishop(x0, y0, s, fillColor, strokeColor, detailColor, strokeStyle)
    PieceType.QUEEN -> drawQueen(x0, y0, s, fillColor, strokeColor, detailColor, strokeStyle)
    PieceType.KING -> drawKing(x0, y0, s, fillColor, strokeColor, detailColor, strokeStyle)
  }
}

private fun DrawScope.drawPawn(
  x0: Float,
  y0: Float,
  s: Float,
  fill: Color,
  stroke: Color,
  detail: Color,
  strokeStyle: Stroke,
) {
  val body =
    Path().apply {
      moveTo(x0 + s * 0.25f, y0 + s * 0.84f)
      lineTo(x0 + s * 0.75f, y0 + s * 0.84f)
      lineTo(x0 + s * 0.70f, y0 + s * 0.73f)
      quadraticTo(x0 + s * 0.58f, y0 + s * 0.58f, x0 + s * 0.57f, y0 + s * 0.45f)
      lineTo(x0 + s * 0.63f, y0 + s * 0.42f)
      lineTo(x0 + s * 0.37f, y0 + s * 0.42f)
      lineTo(x0 + s * 0.43f, y0 + s * 0.45f)
      quadraticTo(x0 + s * 0.42f, y0 + s * 0.58f, x0 + s * 0.30f, y0 + s * 0.73f)
      close()
    }
  drawPath(body, color = fill)
  drawPath(body, color = stroke, style = strokeStyle)

  // Head
  val headCenter = Offset(x0 + s * 0.50f, y0 + s * 0.30f)
  val headRadius = s * 0.14f
  drawCircle(color = fill, radius = headRadius, center = headCenter)
  drawCircle(color = stroke, radius = headRadius, center = headCenter, style = strokeStyle)

  // Collar accent
  drawLine(
    color = detail,
    start = Offset(x0 + s * 0.35f, y0 + s * 0.74f),
    end = Offset(x0 + s * 0.65f, y0 + s * 0.74f),
    strokeWidth = strokeStyle.width * 0.7f,
    cap = StrokeCap.Round,
  )
}

private fun DrawScope.drawRook(
  x0: Float,
  y0: Float,
  s: Float,
  fill: Color,
  stroke: Color,
  detail: Color,
  strokeStyle: Stroke,
) {
  val path =
    Path().apply {
      moveTo(x0 + s * 0.22f, y0 + s * 0.84f)
      lineTo(x0 + s * 0.78f, y0 + s * 0.84f)
      lineTo(x0 + s * 0.73f, y0 + s * 0.72f)
      lineTo(x0 + s * 0.67f, y0 + s * 0.72f)
      lineTo(x0 + s * 0.65f, y0 + s * 0.38f)
      lineTo(x0 + s * 0.73f, y0 + s * 0.32f)
      lineTo(x0 + s * 0.73f, y0 + s * 0.19f)
      lineTo(x0 + s * 0.63f, y0 + s * 0.19f)
      lineTo(x0 + s * 0.63f, y0 + s * 0.26f)
      lineTo(x0 + s * 0.55f, y0 + s * 0.26f)
      lineTo(x0 + s * 0.55f, y0 + s * 0.19f)
      lineTo(x0 + s * 0.45f, y0 + s * 0.19f)
      lineTo(x0 + s * 0.45f, y0 + s * 0.26f)
      lineTo(x0 + s * 0.37f, y0 + s * 0.26f)
      lineTo(x0 + s * 0.37f, y0 + s * 0.19f)
      lineTo(x0 + s * 0.27f, y0 + s * 0.19f)
      lineTo(x0 + s * 0.27f, y0 + s * 0.32f)
      lineTo(x0 + s * 0.35f, y0 + s * 0.38f)
      lineTo(x0 + s * 0.33f, y0 + s * 0.72f)
      lineTo(x0 + s * 0.27f, y0 + s * 0.72f)
      close()
    }
  drawPath(path, color = fill)
  drawPath(path, color = stroke, style = strokeStyle)

  drawLine(
    color = detail,
    start = Offset(x0 + s * 0.35f, y0 + s * 0.38f),
    end = Offset(x0 + s * 0.65f, y0 + s * 0.38f),
    strokeWidth = strokeStyle.width * 0.75f,
    cap = StrokeCap.Round,
  )
  drawLine(
    color = detail,
    start = Offset(x0 + s * 0.32f, y0 + s * 0.72f),
    end = Offset(x0 + s * 0.68f, y0 + s * 0.72f),
    strokeWidth = strokeStyle.width * 0.75f,
    cap = StrokeCap.Round,
  )
}

private fun DrawScope.drawKnight(
  x0: Float,
  y0: Float,
  s: Float,
  fill: Color,
  stroke: Color,
  detail: Color,
  strokeStyle: Stroke,
) {
  val path =
    Path().apply {
      moveTo(x0 + s * 0.23f, y0 + s * 0.84f)
      lineTo(x0 + s * 0.77f, y0 + s * 0.84f)
      lineTo(x0 + s * 0.73f, y0 + s * 0.72f)
      // Back of neck
      cubicTo(
        x0 + s * 0.77f,
        y0 + s * 0.44f,
        x0 + s * 0.70f,
        y0 + s * 0.24f,
        x0 + s * 0.50f,
        y0 + s * 0.17f,
      )
      // Ear tip
      lineTo(x0 + s * 0.46f, y0 + s * 0.12f)
      lineTo(x0 + s * 0.40f, y0 + s * 0.21f)
      // Forehead and muzzle
      lineTo(x0 + s * 0.24f, y0 + s * 0.40f)
      lineTo(x0 + s * 0.27f, y0 + s * 0.49f)
      lineTo(x0 + s * 0.42f, y0 + s * 0.46f)
      lineTo(x0 + s * 0.49f, y0 + s * 0.42f)
      // Chest curve down to base
      cubicTo(
        x0 + s * 0.44f,
        y0 + s * 0.56f,
        x0 + s * 0.34f,
        y0 + s * 0.61f,
        x0 + s * 0.29f,
        y0 + s * 0.72f,
      )
      close()
    }
  drawPath(path, color = fill)
  drawPath(path, color = stroke, style = strokeStyle)

  // Eye dot & mane accent
  drawCircle(
    color = stroke,
    radius = s * 0.032f,
    center = Offset(x0 + s * 0.41f, y0 + s * 0.31f),
  )
  drawLine(
    color = detail,
    start = Offset(x0 + s * 0.56f, y0 + s * 0.25f),
    end = Offset(x0 + s * 0.65f, y0 + s * 0.55f),
    strokeWidth = strokeStyle.width * 0.7f,
    cap = StrokeCap.Round,
  )
}

private fun DrawScope.drawBishop(
  x0: Float,
  y0: Float,
  s: Float,
  fill: Color,
  stroke: Color,
  detail: Color,
  strokeStyle: Stroke,
) {
  val body =
    Path().apply {
      moveTo(x0 + s * 0.24f, y0 + s * 0.84f)
      lineTo(x0 + s * 0.76f, y0 + s * 0.84f)
      lineTo(x0 + s * 0.70f, y0 + s * 0.72f)
      cubicTo(
        x0 + s * 0.68f,
        y0 + s * 0.52f,
        x0 + s * 0.67f,
        y0 + s * 0.34f,
        x0 + s * 0.50f,
        y0 + s * 0.22f,
      )
      cubicTo(
        x0 + s * 0.33f,
        y0 + s * 0.34f,
        x0 + s * 0.32f,
        y0 + s * 0.52f,
        x0 + s * 0.30f,
        y0 + s * 0.72f,
      )
      close()
    }
  drawPath(body, color = fill)
  drawPath(body, color = stroke, style = strokeStyle)

  // Mitre finial
  val topCenter = Offset(x0 + s * 0.50f, y0 + s * 0.16f)
  drawCircle(color = fill, radius = s * 0.06f, center = topCenter)
  drawCircle(color = stroke, radius = s * 0.06f, center = topCenter, style = strokeStyle)

  // Mitre slash
  drawLine(
    color = detail,
    start = Offset(x0 + s * 0.44f, y0 + s * 0.47f),
    end = Offset(x0 + s * 0.58f, y0 + s * 0.34f),
    strokeWidth = strokeStyle.width * 0.85f,
    cap = StrokeCap.Round,
  )
  drawLine(
    color = detail,
    start = Offset(x0 + s * 0.35f, y0 + s * 0.70f),
    end = Offset(x0 + s * 0.65f, y0 + s * 0.70f),
    strokeWidth = strokeStyle.width * 0.75f,
    cap = StrokeCap.Round,
  )
}

private fun DrawScope.drawQueen(
  x0: Float,
  y0: Float,
  s: Float,
  fill: Color,
  stroke: Color,
  detail: Color,
  strokeStyle: Stroke,
) {
  val path =
    Path().apply {
      moveTo(x0 + s * 0.22f, y0 + s * 0.84f)
      lineTo(x0 + s * 0.78f, y0 + s * 0.84f)
      lineTo(x0 + s * 0.73f, y0 + s * 0.69f)
      lineTo(x0 + s * 0.82f, y0 + s * 0.31f)
      lineTo(x0 + s * 0.65f, y0 + s * 0.49f)
      lineTo(x0 + s * 0.61f, y0 + s * 0.23f)
      lineTo(x0 + s * 0.50f, y0 + s * 0.46f)
      lineTo(x0 + s * 0.39f, y0 + s * 0.23f)
      lineTo(x0 + s * 0.35f, y0 + s * 0.49f)
      lineTo(x0 + s * 0.18f, y0 + s * 0.31f)
      lineTo(x0 + s * 0.27f, y0 + s * 0.69f)
      close()
    }
  drawPath(path, color = fill)
  drawPath(path, color = stroke, style = strokeStyle)

  // Crown pearls
  val pearls =
    listOf(
      Offset(x0 + s * 0.18f, y0 + s * 0.28f),
      Offset(x0 + s * 0.39f, y0 + s * 0.20f),
      Offset(x0 + s * 0.61f, y0 + s * 0.20f),
      Offset(x0 + s * 0.82f, y0 + s * 0.28f),
    )
  pearls.forEach { center ->
    drawCircle(color = fill, radius = s * 0.045f, center = center)
    drawCircle(color = stroke, radius = s * 0.045f, center = center, style = strokeStyle)
  }

  drawRoundRect(
    color = detail,
    topLeft = Offset(x0 + s * 0.28f, y0 + s * 0.68f),
    size = Size(s * 0.44f, s * 0.055f),
    cornerRadius = CornerRadius(s * 0.03f, s * 0.03f),
  )
}

private fun DrawScope.drawKing(
  x0: Float,
  y0: Float,
  s: Float,
  fill: Color,
  stroke: Color,
  detail: Color,
  strokeStyle: Stroke,
) {
  // Cross at top
  drawLine(
    color = stroke,
    start = Offset(x0 + s * 0.50f, y0 + s * 0.11f),
    end = Offset(x0 + s * 0.50f, y0 + s * 0.27f),
    strokeWidth = strokeStyle.width * 1.15f,
    cap = StrokeCap.Round,
  )
  drawLine(
    color = stroke,
    start = Offset(x0 + s * 0.42f, y0 + s * 0.17f),
    end = Offset(x0 + s * 0.58f, y0 + s * 0.17f),
    strokeWidth = strokeStyle.width * 1.15f,
    cap = StrokeCap.Round,
  )

  val body =
    Path().apply {
      moveTo(x0 + s * 0.23f, y0 + s * 0.84f)
      lineTo(x0 + s * 0.77f, y0 + s * 0.84f)
      lineTo(x0 + s * 0.72f, y0 + s * 0.68f)
      cubicTo(
        x0 + s * 0.83f,
        y0 + s * 0.45f,
        x0 + s * 0.74f,
        y0 + s * 0.29f,
        x0 + s * 0.56f,
        y0 + s * 0.34f,
      )
      lineTo(x0 + s * 0.50f, y0 + s * 0.26f)
      lineTo(x0 + s * 0.44f, y0 + s * 0.34f)
      cubicTo(
        x0 + s * 0.26f,
        y0 + s * 0.29f,
        x0 + s * 0.17f,
        y0 + s * 0.45f,
        x0 + s * 0.28f,
        y0 + s * 0.68f,
      )
      close()
    }
  drawPath(body, color = fill)
  drawPath(body, color = stroke, style = strokeStyle)

  drawLine(
    color = detail,
    start = Offset(x0 + s * 0.50f, y0 + s * 0.34f),
    end = Offset(x0 + s * 0.50f, y0 + s * 0.66f),
    strokeWidth = strokeStyle.width * 0.75f,
    cap = StrokeCap.Round,
  )
  drawLine(
    color = detail,
    start = Offset(x0 + s * 0.30f, y0 + s * 0.69f),
    end = Offset(x0 + s * 0.70f, y0 + s * 0.69f),
    strokeWidth = strokeStyle.width * 0.75f,
    cap = StrokeCap.Round,
  )
}
