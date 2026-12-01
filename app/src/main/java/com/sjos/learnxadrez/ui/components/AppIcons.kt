package com.sjos.learnxadrez.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Lightweight Material-style 24dp vector icons used across Learn Xadrez.
 * Replaces the heavy `material-icons-extended` artifact (~15 MB DEX) with zero visual loss.
 */
object AppIcons {

  private fun icon(
    name: String,
    autoMirror: Boolean = false,
    block: androidx.compose.ui.graphics.vector.PathBuilder.() -> Unit,
  ): ImageVector =
    ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
        autoMirror = autoMirror,
      )
      .apply { path(fill = SolidColor(Color.Black), pathBuilder = block) }
      .build()

  val Shield: ImageVector by lazy {
    icon("Shield") {
      moveTo(12f, 2f)
      lineTo(4f, 5f)
      verticalLineTo(11.09f)
      curveTo(4f, 16.14f, 7.41f, 20.85f, 12f, 22f)
      curveTo(16.59f, 20.85f, 20f, 16.14f, 20f, 11.09f)
      verticalLineTo(5f)
      lineTo(12f, 2f)
      close()
    }
  }

  val MilitaryTech: ImageVector by lazy {
    icon("MilitaryTech") {
      moveTo(17f, 10.43f)
      verticalLineTo(2f)
      horizontalLineTo(7f)
      verticalLineTo(10.43f)
      curveTo(7f, 10.78f, 7.18f, 11.11f, 7.49f, 11.29f)
      lineTo(11.67f, 13.8f)
      lineTo(10.68f, 16.14f)
      lineTo(7.27f, 16.43f)
      lineTo(9.86f, 18.67f)
      lineTo(9.08f, 22f)
      lineTo(12f, 20.23f)
      lineTo(14.92f, 22f)
      lineTo(14.15f, 18.67f)
      lineTo(16.74f, 16.43f)
      lineTo(13.33f, 16.14f)
      lineTo(12.34f, 13.8f)
      lineTo(16.52f, 11.29f)
      curveTo(16.82f, 11.11f, 17f, 10.78f, 17f, 10.43f)
      close()
      moveTo(13f, 12.23f)
      lineTo(12f, 12.83f)
      lineTo(11f, 12.23f)
      verticalLineTo(3f)
      horizontalLineTo(13f)
      verticalLineTo(12.23f)
      close()
    }
  }

  val AutoAwesome: ImageVector by lazy {
    icon("AutoAwesome") {
      moveTo(19f, 9f)
      lineTo(20.25f, 6.25f)
      lineTo(23f, 5f)
      lineTo(20.25f, 3.75f)
      lineTo(19f, 1f)
      lineTo(17.75f, 3.75f)
      lineTo(15f, 5f)
      lineTo(17.75f, 6.25f)
      lineTo(19f, 9f)
      close()
      moveTo(11.5f, 9.5f)
      lineTo(9f, 4f)
      lineTo(6.5f, 9.5f)
      lineTo(1f, 12f)
      lineTo(6.5f, 14.5f)
      lineTo(9f, 20f)
      lineTo(11.5f, 14.5f)
      lineTo(17f, 12f)
      lineTo(11.5f, 9.5f)
      close()
      moveTo(19f, 15f)
      lineTo(17.75f, 17.75f)
      lineTo(15f, 19f)
      lineTo(17.75f, 20.25f)
      lineTo(19f, 23f)
      lineTo(20.25f, 20.25f)
      lineTo(23f, 19f)
      lineTo(20.25f, 17.75f)
      lineTo(19f, 15f)
      close()
    }
  }

  val Bolt: ImageVector by lazy {
    icon("Bolt") {
      moveTo(11f, 21f)
      horizontalLineTo(10f)
      lineTo(11f, 14f)
      horizontalLineTo(7.5f)
      curveTo(6.62f, 14f, 6.43f, 13.4f, 6.77f, 12.8f)
      lineTo(13f, 2f)
      horizontalLineTo(14f)
      lineTo(13f, 9f)
      horizontalLineTo(16.5f)
      curveTo(17.36f, 9f, 17.56f, 9.58f, 17.24f, 10.17f)
      lineTo(11f, 21f)
      close()
    }
  }

  val TouchApp: ImageVector by lazy {
    icon("TouchApp") {
      moveTo(9f, 11.24f)
      verticalLineTo(7.5f)
      curveTo(9f, 6.12f, 10.12f, 5f, 11.5f, 5f)
      reflectiveCurveTo(14f, 6.12f, 14f, 7.5f)
      verticalLineTo(11.24f)
      curveTo(15.21f, 10.43f, 16f, 9.06f, 16f, 7.5f)
      curveTo(16f, 5.01f, 13.99f, 3f, 11.5f, 3f)
      reflectiveCurveTo(7f, 5.01f, 7f, 7.5f)
      curveTo(7f, 9.06f, 7.79f, 10.43f, 9f, 11.24f)
      close()
      moveTo(18.84f, 15.87f)
      lineTo(14.3f, 13.61f)
      curveTo(14.07f, 13.5f, 13.81f, 13.44f, 13.55f, 13.44f)
      horizontalLineTo(13f)
      verticalLineTo(7.5f)
      curveTo(13f, 6.67f, 12.33f, 6f, 11.5f, 6f)
      reflectiveCurveTo(10f, 6.67f, 10f, 7.5f)
      verticalLineTo(18.24f)
      lineTo(6.59f, 17.52f)
      curveTo(6.02f, 17.4f, 5.44f, 17.64f, 5.14f, 18.14f)
      lineTo(4.3f, 19.55f)
      lineTo(9.81f, 23f)
      horizontalLineTo(17.91f)
      curveTo(18.88f, 23f, 19.72f, 22.3f, 19.88f, 21.34f)
      lineTo(20.5f, 17.67f)
      curveTo(20.66f, 16.87f, 19.59f, 16.24f, 18.84f, 15.87f)
      close()
    }
  }

  val Cancel: ImageVector by lazy {
    icon("Cancel") {
      moveTo(12f, 2f)
      curveTo(6.47f, 2f, 2f, 6.47f, 2f, 12f)
      reflectiveCurveTo(6.47f, 22f, 12f, 22f)
      reflectiveCurveTo(22f, 17.53f, 22f, 12f)
      reflectiveCurveTo(17.53f, 2f, 12f, 2f)
      close()
      moveTo(17f, 15.59f)
      lineTo(15.59f, 17f)
      lineTo(12f, 13.41f)
      lineTo(8.41f, 17f)
      lineTo(7f, 15.59f)
      lineTo(10.59f, 12f)
      lineTo(7f, 8.41f)
      lineTo(8.41f, 7f)
      lineTo(12f, 10.59f)
      lineTo(15.59f, 7f)
      lineTo(17f, 8.41f)
      lineTo(13.41f, 12f)
      lineTo(17f, 15.59f)
      close()
    }
  }

  val EmojiEvents: ImageVector by lazy {
    icon("EmojiEvents") {
      moveTo(19f, 5f)
      horizontalLineTo(17f)
      verticalLineTo(3f)
      horizontalLineTo(7f)
      verticalLineTo(5f)
      horizontalLineTo(5f)
      curveTo(3.9f, 5f, 3f, 5.9f, 3f, 7f)
      verticalLineTo(8f)
      curveTo(3f, 10.55f, 4.92f, 12.63f, 7.39f, 12.94f)
      curveTo(8.02f, 14.44f, 9.37f, 15.57f, 11f, 15.9f)
      verticalLineTo(19f)
      horizontalLineTo(7f)
      verticalLineTo(21f)
      horizontalLineTo(17f)
      verticalLineTo(19f)
      horizontalLineTo(13f)
      verticalLineTo(15.9f)
      curveTo(14.63f, 15.57f, 15.98f, 14.44f, 16.61f, 12.94f)
      curveTo(19.08f, 12.63f, 21f, 10.55f, 21f, 8f)
      verticalLineTo(7f)
      curveTo(21f, 5.9f, 20.1f, 5f, 19f, 5f)
      close()
      moveTo(5f, 8f)
      verticalLineTo(7f)
      horizontalLineTo(7f)
      verticalLineTo(10.82f)
      curveTo(5.84f, 10.4f, 5f, 9.3f, 5f, 8f)
      close()
      moveTo(19f, 8f)
      curveTo(19f, 9.3f, 18.16f, 10.4f, 17f, 10.82f)
      verticalLineTo(7f)
      horizontalLineTo(19f)
      verticalLineTo(8f)
      close()
    }
  }

  val FirstPage: ImageVector by lazy {
    icon("FirstPage") {
      moveTo(18.41f, 16.59f)
      lineTo(13.82f, 12f)
      lineTo(18.41f, 7.41f)
      lineTo(17f, 6f)
      lineTo(11f, 12f)
      lineTo(17f, 18f)
      lineTo(18.41f, 16.59f)
      close()
      moveTo(6f, 6f)
      horizontalLineTo(8f)
      verticalLineTo(18f)
      horizontalLineTo(6f)
      verticalLineTo(6f)
      close()
    }
  }

  val LastPage: ImageVector by lazy {
    icon("LastPage") {
      moveTo(5.59f, 7.41f)
      lineTo(10.18f, 12f)
      lineTo(5.59f, 16.59f)
      lineTo(7f, 18f)
      lineTo(13f, 12f)
      lineTo(7f, 6f)
      lineTo(5.59f, 7.41f)
      close()
      moveTo(16f, 6f)
      horizontalLineTo(18f)
      verticalLineTo(18f)
      horizontalLineTo(16f)
      verticalLineTo(6f)
      close()
    }
  }

  val MenuBook: ImageVector by lazy {
    icon("MenuBook") {
      moveTo(21f, 5f)
      curveTo(19.89f, 4.65f, 18.67f, 4.5f, 17.5f, 4.5f)
      curveTo(15.55f, 4.5f, 13.45f, 4.9f, 12f, 6f)
      curveTo(10.55f, 4.9f, 8.45f, 4.5f, 6.5f, 4.5f)
      curveTo(4.55f, 4.5f, 2.45f, 4.9f, 1f, 6f)
      verticalLineTo(20.65f)
      curveTo(1f, 20.9f, 1.25f, 21.15f, 1.5f, 21.15f)
      curveTo(1.6f, 21.15f, 1.65f, 21.1f, 1.75f, 21.1f)
      curveTo(3.1f, 20.45f, 5.05f, 20f, 6.5f, 20f)
      curveTo(8.45f, 20f, 10.55f, 20.4f, 12f, 21.5f)
      curveTo(13.35f, 20.65f, 15.8f, 20f, 17.5f, 20f)
      curveTo(19.15f, 20f, 20.85f, 20.3f, 22.25f, 21.05f)
      curveTo(22.35f, 21.1f, 22.4f, 21.1f, 22.5f, 21.1f)
      curveTo(22.75f, 21.1f, 23f, 20.85f, 23f, 20.6f)
      verticalLineTo(6f)
      curveTo(22.4f, 5.55f, 21.75f, 5.25f, 21f, 5f)
      close()
      moveTo(21f, 18.5f)
      curveTo(19.9f, 18.15f, 18.7f, 18f, 17.5f, 18f)
      curveTo(15.8f, 18f, 13.35f, 18.65f, 12f, 19.5f)
      verticalLineTo(8f)
      curveTo(13.35f, 7.15f, 15.8f, 6.5f, 17.5f, 6.5f)
      curveTo(18.7f, 6.5f, 19.9f, 6.65f, 21f, 7f)
      verticalLineTo(18.5f)
      close()
    }
  }

  val Flag: ImageVector by lazy {
    icon("Flag") {
      moveTo(14.4f, 6f)
      lineTo(14f, 4f)
      horizontalLineTo(5f)
      verticalLineTo(21f)
      horizontalLineTo(7f)
      verticalLineTo(14f)
      horizontalLineTo(12.6f)
      lineTo(13f, 16f)
      horizontalLineTo(20f)
      verticalLineTo(6f)
      horizontalLineTo(14.4f)
      close()
    }
  }

  val Style: ImageVector by lazy {
    icon("Style") {
      moveTo(2.53f, 19.65f)
      lineTo(3.87f, 20.21f)
      verticalLineTo(11.18f)
      lineTo(1.44f, 17.04f)
      curveTo(1.03f, 18.06f, 1.51f, 19.23f, 2.53f, 19.65f)
      close()
      moveTo(22.03f, 15.95f)
      lineTo(17.07f, 3.98f)
      curveTo(16.75f, 3.21f, 16.0f, 2.74f, 15.22f, 2.75f)
      curveTo(14.96f, 2.75f, 14.7f, 2.8f, 14.44f, 2.91f)
      lineTo(7.08f, 5.96f)
      curveTo(6.32f, 6.27f, 5.85f, 7.0f, 5.84f, 7.77f)
      curveTo(5.83f, 8.04f, 5.88f, 8.31f, 5.99f, 8.58f)
      lineTo(10.95f, 20.56f)
      curveTo(11.27f, 21.33f, 12.01f, 21.79f, 12.8f, 21.78f)
      curveTo(13.06f, 21.78f, 13.32f, 21.73f, 13.57f, 21.62f)
      lineTo(20.94f, 18.57f)
      curveTo(21.96f, 18.15f, 22.45f, 16.97f, 22.03f, 15.95f)
      close()
    }
  }

  val Route: ImageVector by lazy {
    icon("Route") {
      moveTo(19f, 15.18f)
      verticalLineTo(7f)
      curveTo(19f, 4.79f, 17.21f, 3f, 15f, 3f)
      reflectiveCurveTo(11f, 4.79f, 11f, 7f)
      verticalLineTo(17f)
      curveTo(11f, 18.1f, 10.1f, 19f, 9f, 19f)
      reflectiveCurveTo(7f, 18.1f, 7f, 17f)
      verticalLineTo(8.82f)
      curveTo(8.16f, 8.4f, 9f, 7.3f, 9f, 6f)
      curveTo(9f, 4.34f, 7.66f, 3f, 6f, 3f)
      reflectiveCurveTo(3f, 4.34f, 3f, 6f)
      curveTo(3f, 7.3f, 3.84f, 8.4f, 5f, 8.82f)
      verticalLineTo(17f)
      curveTo(5f, 19.21f, 6.79f, 21f, 9f, 21f)
      reflectiveCurveTo(13f, 19.21f, 13f, 17f)
      verticalLineTo(7f)
      curveTo(13f, 5.9f, 13.9f, 5f, 15f, 5f)
      reflectiveCurveTo(17f, 5.9f, 17f, 7f)
      verticalLineTo(15.18f)
      curveTo(15.84f, 15.6f, 15f, 16.7f, 15f, 18f)
      curveTo(15f, 19.66f, 16.34f, 21f, 18f, 21f)
      reflectiveCurveTo(21f, 19.66f, 21f, 18f)
      curveTo(21f, 16.7f, 20.16f, 15.6f, 19f, 15.18f)
      close()
    }
  }

  val Psychology: ImageVector by lazy {
    icon("Psychology") {
      moveTo(13f, 8.57f)
      curveTo(12.21f, 8.57f, 11.57f, 9.21f, 11.57f, 10f)
      curveTo(11.57f, 10.79f, 12.21f, 11.43f, 13f, 11.43f)
      reflectiveCurveTo(14.43f, 10.79f, 14.43f, 10f)
      curveTo(14.43f, 9.21f, 13.79f, 8.57f, 13f, 8.57f)
      close()
      moveTo(13f, 3f)
      curveTo(9.25f, 3f, 6.2f, 5.94f, 6.02f, 9.64f)
      lineTo(4.1f, 12.2f)
      curveTo(3.85f, 12.53f, 4.09f, 13f, 4.5f, 13f)
      horizontalLineTo(6f)
      verticalLineTo(16f)
      curveTo(6f, 17.1f, 6.9f, 18f, 8f, 18f)
      horizontalLineTo(9f)
      verticalLineTo(21f)
      horizontalLineTo(16f)
      verticalLineTo(16.31f)
      curveTo(18.36f, 15.19f, 20f, 12.79f, 20f, 10f)
      curveTo(20f, 6.13f, 16.87f, 3f, 13f, 3f)
      close()
    }
  }

  val TrackChanges: ImageVector by lazy {
    icon("TrackChanges") {
      moveTo(19.07f, 4.93f)
      lineTo(17.66f, 6.34f)
      curveTo(19.1f, 7.79f, 20f, 9.79f, 20f, 12f)
      curveTo(20f, 16.42f, 16.42f, 20f, 12f, 20f)
      reflectiveCurveTo(4f, 16.42f, 4f, 12f)
      curveTo(4f, 7.92f, 7.05f, 4.56f, 11f, 4.07f)
      verticalLineTo(6.09f)
      curveTo(8.16f, 6.57f, 6f, 9.03f, 6f, 12f)
      curveTo(6f, 15.31f, 8.69f, 18f, 12f, 18f)
      reflectiveCurveTo(18f, 15.31f, 18f, 12f)
      curveTo(18f, 10.34f, 17.33f, 8.84f, 16.24f, 7.76f)
      lineTo(14.83f, 9.17f)
      curveTo(15.55f, 9.9f, 16f, 10.9f, 16f, 12f)
      curveTo(16f, 14.21f, 14.21f, 16f, 12f, 16f)
      reflectiveCurveTo(8f, 14.21f, 8f, 12f)
      curveTo(8f, 10.14f, 9.28f, 8.59f, 11f, 8.14f)
      verticalLineTo(10.27f)
      curveTo(10.4f, 10.62f, 10f, 11.26f, 10f, 12f)
      curveTo(10f, 13.1f, 10.9f, 14f, 12f, 14f)
      reflectiveCurveTo(14f, 13.1f, 14f, 12f)
      curveTo(14f, 11.26f, 13.6f, 10.62f, 13f, 10.27f)
      verticalLineTo(2f)
      horizontalLineTo(12f)
      curveTo(6.48f, 2f, 2f, 6.48f, 2f, 12f)
      reflectiveCurveTo(6.48f, 22f, 12f, 22f)
      reflectiveCurveTo(22f, 17.52f, 22f, 12f)
      curveTo(22f, 9.24f, 20.88f, 6.74f, 19.07f, 4.93f)
      close()
    }
  }

  val KeyboardArrowLeft: ImageVector by lazy {
    icon("KeyboardArrowLeft", autoMirror = true) {
      moveTo(15.41f, 16.59f)
      lineTo(10.83f, 12f)
      lineTo(15.41f, 7.41f)
      lineTo(14f, 6f)
      lineTo(8f, 12f)
      lineTo(14f, 18f)
      lineTo(15.41f, 16.59f)
      close()
    }
  }

  val KeyboardArrowRight: ImageVector by lazy {
    icon("KeyboardArrowRight", autoMirror = true) {
      moveTo(8.59f, 16.59f)
      lineTo(13.17f, 12f)
      lineTo(8.59f, 7.41f)
      lineTo(10f, 6f)
      lineTo(16f, 12f)
      lineTo(10f, 18f)
      lineTo(8.59f, 16.59f)
      close()
    }
  }

  val HomeOutlined: ImageVector by lazy {
    icon("HomeOutlined") {
      moveTo(12f, 5.69f)
      lineTo(17f, 10.19f)
      verticalLineTo(18f)
      horizontalLineTo(15f)
      verticalLineTo(12f)
      horizontalLineTo(9f)
      verticalLineTo(18f)
      horizontalLineTo(7f)
      verticalLineTo(10.19f)
      lineTo(12f, 5.69f)
      close()
      moveTo(12f, 3f)
      lineTo(2f, 12f)
      horizontalLineTo(5f)
      verticalLineTo(20f)
      horizontalLineTo(11f)
      verticalLineTo(14f)
      horizontalLineTo(13f)
      verticalLineTo(20f)
      horizontalLineTo(19f)
      verticalLineTo(12f)
      horizontalLineTo(22f)
      lineTo(12f, 3f)
      close()
    }
  }

  val PersonOutlined: ImageVector by lazy {
    icon("PersonOutlined") {
      moveTo(12f, 6f)
      curveTo(13.1f, 6f, 14f, 6.9f, 14f, 8f)
      reflectiveCurveTo(13.1f, 10f, 12f, 10f)
      reflectiveCurveTo(10f, 9.1f, 10f, 8f)
      reflectiveCurveTo(10.9f, 6f, 12f, 6f)
      close()
      moveTo(12f, 16f)
      curveTo(14.7f, 16f, 17.8f, 17.29f, 18f, 18f)
      horizontalLineTo(6f)
      curveTo(6.23f, 17.28f, 9.31f, 16f, 12f, 16f)
      close()
      moveTo(12f, 4f)
      curveTo(9.79f, 4f, 8f, 5.79f, 8f, 8f)
      reflectiveCurveTo(9.79f, 12f, 12f, 12f)
      reflectiveCurveTo(16f, 10.21f, 16f, 8f)
      reflectiveCurveTo(14.21f, 4f, 12f, 4f)
      close()
      moveTo(12f, 14f)
      curveTo(9.33f, 14f, 4f, 15.34f, 4f, 18f)
      verticalLineTo(20f)
      horizontalLineTo(20f)
      verticalLineTo(18f)
      curveTo(20f, 15.34f, 14.67f, 14f, 12f, 14f)
      close()
    }
  }
}
