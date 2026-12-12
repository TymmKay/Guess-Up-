package com.example.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

object AppIcons {
    private val BlackFill = SolidColor(Color.Black)

    private inline fun buildIcon(
        name: String,
        autoMirror: Boolean = false,
        block: ImageVector.Builder.() -> Unit
    ): ImageVector = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
        autoMirror = autoMirror
    ).apply(block).build()

    private inline fun ImageVector.Builder.fillPath(
        fillType: PathFillType = PathFillType.NonZero,
        block: PathBuilder.() -> Unit
    ) {
        path(
            fill = BlackFill,
            pathFillType = fillType,
            pathBuilder = block
        )
    }

    val Remove: ImageVector by lazy {
        buildIcon("Remove") {
            fillPath {
                moveTo(18f, 13f)
                horizontalLineTo(6f)
                curveTo(5.45f, 13f, 5f, 12.55f, 5f, 12f)
                reflectiveCurveTo(5.45f, 11f, 6f, 11f)
                horizontalLineTo(18f)
                curveTo(18.55f, 11f, 19f, 11.45f, 19f, 12f)
                reflectiveCurveTo(18.55f, 13f, 18f, 13f)
                close()
            }
        }
    }

    val Timer: ImageVector by lazy {
        buildIcon("Timer") {
            fillPath {
                moveTo(14f, 1f)
                horizontalLineTo(10f)
                curveTo(9.45f, 1f, 9f, 1.45f, 9f, 2f)
                reflectiveCurveTo(9.45f, 3f, 10f, 3f)
                horizontalLineTo(14f)
                curveTo(14.55f, 3f, 15f, 2.55f, 15f, 2f)
                reflectiveCurveTo(14.55f, 1f, 14f, 1f)
                close()
                moveTo(12f, 14f)
                curveTo(12.55f, 14f, 13f, 13.55f, 13f, 13f)
                verticalLineTo(9f)
                curveTo(13f, 8.45f, 12.55f, 8f, 12f, 8f)
                reflectiveCurveTo(11f, 8.45f, 11f, 9f)
                verticalLineTo(13f)
                curveTo(11f, 13.55f, 11.45f, 14f, 12f, 14f)
                close()
                moveTo(19.03f, 7.39f)
                lineTo(19.78f, 6.64f)
                curveTo(20.17f, 6.25f, 20.17f, 5.62f, 19.78f, 5.23f)
                curveTo(19.39f, 4.84f, 18.76f, 4.84f, 18.37f, 5.23f)
                lineTo(17.62f, 5.98f)
                curveTo(16.07f, 4.74f, 14.12f, 4f, 12f, 4f)
                curveTo(7.2f, 4f, 3.12f, 7.96f, 3.01f, 12.76f)
                curveTo(2.87f, 17.84f, 6.94f, 22f, 12f, 22f)
                curveTo(16.98f, 22f, 21f, 17.97f, 21f, 13f)
                curveTo(21f, 10.88f, 20.26f, 8.93f, 19.03f, 7.39f)
                close()
                moveTo(12f, 20f)
                curveTo(8.13f, 20f, 5f, 16.87f, 5f, 13f)
                reflectiveCurveTo(8.13f, 6f, 12f, 6f)
                reflectiveCurveTo(19f, 9.13f, 19f, 13f)
                reflectiveCurveTo(15.87f, 20f, 12f, 20f)
                close()
            }
        }
    }

    val Groups: ImageVector by lazy {
        buildIcon("Groups") {
            fillPath {
                moveTo(12f, 12.75f)
                curveTo(13.63f, 12.75f, 15.07f, 13.14f, 16.24f, 13.65f)
                curveTo(17.32f, 14.13f, 18f, 15.21f, 18f, 16.38f)
                verticalLineTo(17f)
                curveTo(18f, 17.55f, 17.55f, 18f, 17f, 18f)
                horizontalLineTo(7f)
                curveTo(6.45f, 18f, 6f, 17.55f, 6f, 17f)
                verticalLineTo(16.39f)
                curveTo(6f, 15.21f, 6.68f, 14.13f, 7.76f, 13.66f)
                curveTo(8.93f, 13.14f, 10.37f, 12.75f, 12f, 12.75f)
                close()
                moveTo(4f, 13f)
                curveTo(5.1f, 13f, 6f, 12.1f, 6f, 11f)
                curveTo(6f, 9.9f, 5.1f, 9f, 4f, 9f)
                reflectiveCurveTo(2f, 9.9f, 2f, 11f)
                curveTo(2f, 12.1f, 2.9f, 13f, 4f, 13f)
                close()
                moveTo(5.13f, 14.1f)
                curveTo(4.76f, 14.04f, 4.39f, 14f, 4f, 14f)
                curveTo(3.01f, 14f, 2.07f, 14.21f, 1.22f, 14.58f)
                curveTo(0.48f, 14.9f, 0f, 15.62f, 0f, 16.43f)
                verticalLineTo(17f)
                curveTo(0f, 17.55f, 0.45f, 18f, 1f, 18f)
                horizontalLineTo(4.5f)
                verticalLineTo(16.39f)
                curveTo(4.5f, 15.56f, 4.73f, 14.78f, 5.13f, 14.1f)
                close()
                moveTo(20f, 13f)
                curveTo(21.1f, 13f, 22f, 12.1f, 22f, 11f)
                curveTo(22f, 9.9f, 21.1f, 9f, 20f, 9f)
                reflectiveCurveTo(18f, 9.9f, 18f, 11f)
                curveTo(18f, 12.1f, 18.9f, 13f, 20f, 13f)
                close()
                moveTo(24f, 16.43f)
                curveTo(24f, 15.62f, 23.52f, 14.9f, 22.78f, 14.58f)
                curveTo(21.93f, 14.21f, 20.99f, 14f, 20f, 14f)
                curveTo(19.61f, 14f, 19.24f, 14.04f, 18.87f, 14.1f)
                curveTo(19.27f, 14.78f, 19.5f, 15.56f, 19.5f, 16.39f)
                verticalLineTo(18f)
                horizontalLineTo(23f)
                curveTo(23.55f, 18f, 24f, 17.55f, 24f, 17f)
                verticalLineTo(16.43f)
                close()
                moveTo(12f, 6f)
                curveTo(13.66f, 6f, 15f, 7.34f, 15f, 9f)
                curveTo(15f, 10.66f, 13.66f, 12f, 12f, 12f)
                reflectiveCurveTo(9f, 10.66f, 9f, 9f)
                curveTo(9f, 7.34f, 10.34f, 6f, 12f, 6f)
                close()
            }
        }
    }

    val Leaderboard: ImageVector by lazy {
        buildIcon("Leaderboard") {
            fillPath {
                moveTo(6.5f, 21f)
                horizontalLineTo(3f)
                curveTo(2.45f, 21f, 2f, 20.55f, 2f, 20f)
                verticalLineTo(10f)
                curveTo(2f, 9.45f, 2.45f, 9f, 3f, 9f)
                horizontalLineTo(6.5f)
                curveTo(7.05f, 9f, 7.5f, 9.45f, 7.5f, 10f)
                verticalLineTo(20f)
                curveTo(7.5f, 20.55f, 7.05f, 21f, 6.5f, 21f)
                close()
                moveTo(13.75f, 3f)
                horizontalLineTo(10.25f)
                curveTo(9.7f, 3f, 9.25f, 3.45f, 9.25f, 4f)
                verticalLineTo(20f)
                curveTo(9.25f, 20.55f, 9.7f, 21f, 10.25f, 21f)
                horizontalLineTo(13.75f)
                curveTo(14.3f, 21f, 14.75f, 20.55f, 14.75f, 20f)
                verticalLineTo(4f)
                curveTo(14.75f, 3.45f, 14.3f, 3f, 13.75f, 3f)
                close()
                moveTo(21f, 11f)
                horizontalLineTo(17.5f)
                curveTo(16.95f, 11f, 16.5f, 11.45f, 16.5f, 12f)
                verticalLineTo(20f)
                curveTo(16.5f, 20.55f, 16.95f, 21f, 17.5f, 21f)
                horizontalLineTo(21f)
                curveTo(21.55f, 21f, 22f, 20.55f, 22f, 20f)
                verticalLineTo(12f)
                curveTo(22f, 11.45f, 21.55f, 11f, 21f, 11f)
                close()
            }
        }
    }

    val LeaderboardOutlined: ImageVector by lazy {
        buildIcon("LeaderboardOutlined") {
            fillPath {
                moveTo(16f, 11f)
                verticalLineTo(3f)
                horizontalLineTo(8f)
                verticalLineTo(9f)
                horizontalLineTo(2f)
                verticalLineTo(21f)
                horizontalLineTo(22f)
                verticalLineTo(11f)
                horizontalLineTo(16f)
                close()
                moveTo(10f, 5f)
                horizontalLineTo(14f)
                verticalLineTo(19f)
                horizontalLineTo(10f)
                verticalLineTo(5f)
                close()
                moveTo(4f, 11f)
                horizontalLineTo(8f)
                verticalLineTo(19f)
                horizontalLineTo(4f)
                verticalLineTo(11f)
                close()
                moveTo(20f, 19f)
                horizontalLineTo(16f)
                verticalLineTo(13f)
                horizontalLineTo(20f)
                verticalLineTo(19f)
                close()
            }
        }
    }

    val History: ImageVector by lazy {
        buildIcon("History") {
            fillPath {
                moveTo(13.26f, 3f)
                curveTo(8.17f, 2.86f, 4f, 6.95f, 4f, 12f)
                horizontalLineTo(2.21f)
                curveTo(1.76f, 12f, 1.54f, 12.54f, 1.86f, 12.85f)
                lineTo(4.65f, 15.65f)
                curveTo(4.85f, 15.85f, 5.16f, 15.85f, 5.36f, 15.65f)
                lineTo(8.15f, 12.85f)
                curveTo(8.46f, 12.54f, 8.24f, 12f, 7.79f, 12f)
                horizontalLineTo(6f)
                curveTo(6f, 8.1f, 9.18f, 4.95f, 13.1f, 5f)
                curveTo(16.82f, 5.05f, 19.95f, 8.18f, 20f, 11.9f)
                curveTo(20.05f, 15.81f, 16.9f, 19f, 13f, 19f)
                curveTo(11.39f, 19f, 9.9f, 18.45f, 8.72f, 17.52f)
                curveTo(8.32f, 17.2f, 7.74f, 17.24f, 7.38f, 17.61f)
                curveTo(6.96f, 18.03f, 7f, 18.72f, 7.47f, 19.09f)
                curveTo(9f, 20.29f, 10.91f, 21f, 13f, 21f)
                curveTo(18.05f, 21f, 22.14f, 16.83f, 22f, 11.74f)
                curveTo(21.87f, 7.05f, 17.95f, 3.13f, 13.26f, 3f)
                close()
                moveTo(12.75f, 8f)
                curveTo(12.34f, 8f, 12f, 8.34f, 12f, 8.75f)
                verticalLineTo(12.43f)
                curveTo(12f, 12.78f, 12.19f, 13.11f, 12.49f, 13.29f)
                lineTo(15.61f, 15.14f)
                curveTo(15.97f, 15.35f, 16.43f, 15.23f, 16.64f, 14.88f)
                curveTo(16.85f, 14.52f, 16.73f, 14.06f, 16.38f, 13.85f)
                lineTo(13.5f, 12.14f)
                verticalLineTo(8.75f)
                curveTo(13.5f, 8.34f, 13.16f, 8f, 12.75f, 8f)
                close()
            }
        }
    }

    val HistoryOutlined: ImageVector
        get() = History

    val Tune: ImageVector by lazy {
        buildIcon("Tune") {
            fillPath {
                moveTo(3f, 18f)
                curveTo(3f, 18.55f, 3.45f, 19f, 4f, 19f)
                horizontalLineTo(9f)
                verticalLineTo(17f)
                horizontalLineTo(4f)
                curveTo(3.45f, 17f, 3f, 17.45f, 3f, 18f)
                close()
                moveTo(3f, 6f)
                curveTo(3f, 6.55f, 3.45f, 7f, 4f, 7f)
                horizontalLineTo(13f)
                verticalLineTo(5f)
                horizontalLineTo(4f)
                curveTo(3.45f, 5f, 3f, 5.45f, 3f, 6f)
                close()
                moveTo(13f, 20f)
                verticalLineTo(19f)
                horizontalLineTo(20f)
                curveTo(20.55f, 19f, 21f, 18.55f, 21f, 18f)
                reflectiveCurveTo(20.55f, 17f, 20f, 17f)
                horizontalLineTo(13f)
                verticalLineTo(16f)
                curveTo(13f, 15.45f, 12.55f, 15f, 12f, 15f)
                reflectiveCurveTo(11f, 15.45f, 11f, 16f)
                verticalLineTo(20f)
                curveTo(11f, 20.55f, 11.45f, 21f, 12f, 21f)
                reflectiveCurveTo(13f, 20.55f, 13f, 20f)
                close()
                moveTo(7f, 10f)
                verticalLineTo(11f)
                horizontalLineTo(4f)
                curveTo(3.45f, 11f, 3f, 11.45f, 3f, 12f)
                reflectiveCurveTo(3.45f, 13f, 4f, 13f)
                horizontalLineTo(7f)
                verticalLineTo(14f)
                curveTo(7f, 14.55f, 7.45f, 15f, 8f, 15f)
                reflectiveCurveTo(9f, 14.55f, 9f, 14f)
                verticalLineTo(10f)
                curveTo(9f, 9.45f, 8.55f, 9f, 8f, 9f)
                reflectiveCurveTo(7f, 9.45f, 7f, 10f)
                close()
                moveTo(21f, 12f)
                curveTo(21f, 11.45f, 20.55f, 11f, 20f, 11f)
                horizontalLineTo(11f)
                verticalLineTo(13f)
                horizontalLineTo(20f)
                curveTo(20.55f, 13f, 21f, 12.55f, 21f, 12f)
                close()
                moveTo(16f, 9f)
                curveTo(16.55f, 9f, 17f, 8.55f, 17f, 8f)
                verticalLineTo(7f)
                horizontalLineTo(20f)
                curveTo(20.55f, 7f, 21f, 6.55f, 21f, 6f)
                reflectiveCurveTo(20.55f, 5f, 20f, 5f)
                horizontalLineTo(17f)
                verticalLineTo(4f)
                curveTo(17f, 3.45f, 16.55f, 3f, 16f, 3f)
                reflectiveCurveTo(15f, 3.45f, 15f, 4f)
                verticalLineTo(8f)
                curveTo(15f, 8.55f, 15.45f, 9f, 16f, 9f)
                close()
            }
        }
    }

    val SportsEsports: ImageVector by lazy {
        buildIcon("SportsEsports") {
            fillPath {
                moveTo(21.58f, 16.09f)
                lineTo(20.51f, 8.6f)
                curveTo(20.23f, 6.67f, 18.58f, 5.25f, 16.63f, 5.25f)
                horizontalLineTo(7.37f)
                curveTo(5.42f, 5.25f, 3.77f, 6.67f, 3.49f, 8.6f)
                lineTo(2.42f, 16.09f)
                curveTo(2.22f, 17.51f, 3.33f, 18.75f, 4.76f, 18.75f)
                curveTo(5.54f, 18.75f, 6.27f, 18.37f, 6.72f, 17.73f)
                lineTo(8.22f, 15.6f)
                horizontalLineTo(15.78f)
                lineTo(17.28f, 17.73f)
                curveTo(17.73f, 18.37f, 18.46f, 18.75f, 19.24f, 18.75f)
                curveTo(20.67f, 18.75f, 21.78f, 17.51f, 21.58f, 16.09f)
                close()
                moveTo(10.5f, 11.25f)
                horizontalLineTo(9f)
                verticalLineTo(12.75f)
                curveTo(9f, 13.16f, 8.66f, 13.5f, 8.25f, 13.5f)
                reflectiveCurveTo(7.5f, 13.16f, 7.5f, 12.75f)
                verticalLineTo(11.25f)
                horizontalLineTo(6f)
                curveTo(5.59f, 11.25f, 5.25f, 10.91f, 5.25f, 10.5f)
                reflectiveCurveTo(5.59f, 9.75f, 6f, 9.75f)
                horizontalLineTo(7.5f)
                verticalLineTo(8.25f)
                curveTo(7.5f, 7.84f, 7.84f, 7.5f, 8.25f, 7.5f)
                reflectiveCurveTo(9f, 7.84f, 9f, 8.25f)
                verticalLineTo(9.75f)
                horizontalLineTo(10.5f)
                curveTo(10.91f, 9.75f, 11.25f, 10.09f, 11.25f, 10.5f)
                reflectiveCurveTo(10.91f, 11.25f, 10.5f, 11.25f)
                close()
                moveTo(15f, 10f)
                curveTo(14.45f, 10f, 14f, 9.55f, 14f, 9f)
                reflectiveCurveTo(14.45f, 8f, 15f, 8f)
                reflectiveCurveTo(16f, 8.45f, 16f, 9f)
                reflectiveCurveTo(15.55f, 10f, 15f, 10f)
                close()
                moveTo(17f, 13f)
                curveTo(16.45f, 13f, 16f, 12.55f, 16f, 12f)
                reflectiveCurveTo(16.45f, 11f, 17f, 11f)
                reflectiveCurveTo(18f, 11.45f, 18f, 12f)
                reflectiveCurveTo(17.55f, 13f, 17f, 13f)
                close()
            }
        }
    }

    val SportsEsportsOutlined: ImageVector by lazy {
        buildIcon("SportsEsportsOutlined") {
            path(
                stroke = BlackFill,
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(7.37f, 5.75f)
                horizontalLineTo(16.63f)
                curveTo(18.3f, 5.75f, 19.72f, 6.97f, 19.96f, 8.62f)
                lineTo(20.98f, 15.82f)
                curveTo(21.15f, 17.05f, 20.19f, 18.15f, 18.95f, 18.15f)
                curveTo(18.28f, 18.15f, 17.65f, 17.82f, 17.27f, 17.27f)
                lineTo(15.75f, 15.1f)
                horizontalLineTo(8.25f)
                lineTo(6.73f, 17.27f)
                curveTo(6.35f, 17.82f, 5.72f, 18.15f, 5.05f, 18.15f)
                curveTo(3.81f, 18.15f, 2.85f, 17.05f, 3.02f, 15.82f)
                lineTo(4.04f, 8.62f)
                curveTo(4.28f, 6.97f, 5.7f, 5.75f, 7.37f, 5.75f)
                close()
            }
            fillPath {
                moveTo(8f, 12.2f)
                verticalLineTo(10.8f)
                horizontalLineTo(6.6f)
                verticalLineTo(9.4f)
                horizontalLineTo(8f)
                verticalLineTo(8f)
                horizontalLineTo(9.4f)
                verticalLineTo(9.4f)
                horizontalLineTo(10.8f)
                verticalLineTo(10.8f)
                horizontalLineTo(9.4f)
                verticalLineTo(12.2f)
                close()
                moveTo(15f, 10f)
                curveTo(14.45f, 10f, 14f, 9.55f, 14f, 9f)
                reflectiveCurveTo(14.45f, 8f, 15f, 8f)
                reflectiveCurveTo(16f, 8.45f, 16f, 9f)
                reflectiveCurveTo(15.55f, 10f, 15f, 10f)
                close()
                moveTo(17f, 12.8f)
                curveTo(16.45f, 12.8f, 16f, 12.35f, 16f, 11.8f)
                reflectiveCurveTo(16.45f, 10.8f, 17f, 10.8f)
                reflectiveCurveTo(18f, 11.25f, 18f, 11.8f)
                reflectiveCurveTo(17.55f, 12.8f, 17f, 12.8f)
                close()
            }
        }
    }

    val Pause: ImageVector by lazy {
        buildIcon("Pause") {
            fillPath {
                moveTo(8f, 19f)
                curveTo(9.1f, 19f, 10f, 18.1f, 10f, 17f)
                verticalLineTo(7f)
                curveTo(10f, 5.9f, 9.1f, 5f, 8f, 5f)
                reflectiveCurveTo(6f, 5.9f, 6f, 7f)
                verticalLineTo(17f)
                curveTo(6f, 18.1f, 6.9f, 19f, 8f, 19f)
                close()
                moveTo(14f, 7f)
                verticalLineTo(17f)
                curveTo(14f, 18.1f, 14.9f, 19f, 16f, 19f)
                reflectiveCurveTo(18f, 18.1f, 18f, 17f)
                verticalLineTo(7f)
                curveTo(18f, 5.9f, 17.1f, 5f, 16f, 5f)
                reflectiveCurveTo(14f, 5.9f, 14f, 7f)
                close()
            }
        }
    }

    val SkipNext: ImageVector by lazy {
        buildIcon("SkipNext") {
            fillPath {
                moveTo(7.58f, 16.89f)
                lineTo(13.35f, 12.82f)
                curveTo(13.91f, 12.42f, 13.91f, 11.58f, 13.35f, 11.19f)
                lineTo(7.58f, 7.11f)
                curveTo(6.91f, 6.65f, 6f, 7.12f, 6f, 7.93f)
                verticalLineTo(16.07f)
                curveTo(6f, 16.88f, 6.91f, 17.35f, 7.58f, 16.89f)
                close()
                moveTo(16f, 7f)
                verticalLineTo(17f)
                curveTo(16f, 17.55f, 16.45f, 18f, 17f, 18f)
                reflectiveCurveTo(18f, 17.55f, 18f, 17f)
                verticalLineTo(7f)
                curveTo(18f, 6.45f, 17.55f, 6f, 17f, 6f)
                reflectiveCurveTo(16f, 6.45f, 16f, 7f)
                close()
            }
        }
    }

    val FastForward: ImageVector by lazy {
        buildIcon("FastForward") {
            fillPath {
                moveTo(5.58f, 16.89f)
                lineTo(11.35f, 12.82f)
                curveTo(11.91f, 12.42f, 11.91f, 11.58f, 11.35f, 11.19f)
                lineTo(5.58f, 7.11f)
                curveTo(4.91f, 6.65f, 4f, 7.12f, 4f, 7.93f)
                verticalLineTo(16.07f)
                curveTo(4f, 16.88f, 4.91f, 17.35f, 5.58f, 16.89f)
                close()
                moveTo(13f, 7.93f)
                verticalLineTo(16.07f)
                curveTo(13f, 16.88f, 13.91f, 17.35f, 14.58f, 16.89f)
                lineTo(20.35f, 12.82f)
                curveTo(20.91f, 12.42f, 20.91f, 11.58f, 20.35f, 11.19f)
                lineTo(14.58f, 7.11f)
                curveTo(13.91f, 6.65f, 13f, 7.12f, 13f, 7.93f)
                close()
            }
        }
    }

    val Lightbulb: ImageVector by lazy {
        buildIcon("Lightbulb") {
            fillPath {
                moveTo(12f, 2f)
                curveTo(8.14f, 2f, 5f, 5.14f, 5f, 9f)
                curveTo(5f, 11.38f, 6.19f, 13.47f, 8f, 14.74f)
                verticalLineTo(17f)
                curveTo(8f, 17.55f, 8.45f, 18f, 9f, 18f)
                horizontalLineTo(15f)
                curveTo(15.55f, 18f, 16f, 17.55f, 16f, 17f)
                verticalLineTo(14.74f)
                curveTo(17.81f, 13.47f, 19f, 11.38f, 19f, 9f)
                curveTo(19f, 5.14f, 15.86f, 2f, 12f, 2f)
                close()
                moveTo(9f, 21f)
                curveTo(9f, 21.55f, 9.45f, 22f, 10f, 22f)
                horizontalLineTo(14f)
                curveTo(14.55f, 22f, 15f, 21.55f, 15f, 21f)
                verticalLineTo(20f)
                horizontalLineTo(9f)
                verticalLineTo(21f)
                close()
            }
        }
    }

    val EmojiEvents: ImageVector by lazy {
        buildIcon("EmojiEvents") {
            fillPath {
                moveTo(19f, 5f)
                horizontalLineTo(17f)
                verticalLineTo(4f)
                curveTo(17f, 3.45f, 16.55f, 3f, 16f, 3f)
                horizontalLineTo(8f)
                curveTo(7.45f, 3f, 7f, 3.45f, 7f, 4f)
                verticalLineTo(5f)
                horizontalLineTo(5f)
                curveTo(3.9f, 5f, 3f, 5.9f, 3f, 7f)
                verticalLineTo(8f)
                curveTo(3f, 10.55f, 4.92f, 12.63f, 7.39f, 12.94f)
                curveTo(8.02f, 14.44f, 9.37f, 15.57f, 11f, 15.9f)
                verticalLineTo(19f)
                horizontalLineTo(8f)
                curveTo(7.45f, 19f, 7f, 19.45f, 7f, 20f)
                reflectiveCurveTo(7.45f, 21f, 8f, 21f)
                horizontalLineTo(16f)
                curveTo(16.55f, 21f, 17f, 20.55f, 17f, 20f)
                reflectiveCurveTo(16.55f, 19f, 16f, 19f)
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
    }

    val CloudDone: ImageVector by lazy {
        buildIcon("CloudDone") {
            fillPath {
                moveTo(19.35f, 10.04f)
                curveTo(18.67f, 6.59f, 15.64f, 4f, 12f, 4f)
                curveTo(9.11f, 4f, 6.6f, 5.64f, 5.35f, 8.04f)
                curveTo(2.34f, 8.36f, 0f, 10.91f, 0f, 14f)
                curveTo(0f, 17.31f, 2.69f, 20f, 6f, 20f)
                horizontalLineTo(19f)
                curveTo(21.76f, 20f, 24f, 17.76f, 24f, 15f)
                curveTo(24f, 12.36f, 21.95f, 10.22f, 19.35f, 10.04f)
                close()
                moveTo(10.71f, 16.29f)
                curveTo(10.32f, 16.68f, 9.69f, 16.68f, 9.3f, 16.29f)
                lineTo(6.71f, 13.7f)
                curveTo(6.32f, 13.31f, 6.32f, 12.68f, 6.71f, 12.29f)
                curveTo(7.1f, 11.9f, 7.73f, 11.9f, 8.12f, 12.29f)
                lineTo(10f, 14.17f)
                lineTo(15.18f, 8.99f)
                curveTo(15.57f, 8.6f, 16.2f, 8.6f, 16.59f, 8.99f)
                curveTo(16.98f, 9.38f, 16.98f, 10.01f, 16.59f, 10.4f)
                lineTo(10.71f, 16.29f)
                close()
            }
        }
    }

    val Bolt: ImageVector by lazy {
        buildIcon("Bolt") {
            fillPath {
                moveTo(10.67f, 21f)
                curveTo(10.24f, 21f, 9.93f, 20.59f, 10.05f, 20.17f)
                lineTo(11.35f, 14f)
                horizontalLineTo(7.61f)
                curveTo(6.95f, 14f, 6.53f, 13.28f, 6.86f, 12.71f)
                lineTo(12.2f, 3.45f)
                curveTo(12.46f, 3f, 13.15f, 3.19f, 13.15f, 3.71f)
                verticalLineTo(10f)
                horizontalLineTo(16.71f)
                curveTo(17.39f, 10f, 17.8f, 10.76f, 17.41f, 11.33f)
                lineTo(11.2f, 20.72f)
                curveTo(11.08f, 20.9f, 10.88f, 21f, 10.67f, 21f)
                close()
            }
        }
    }

    val ScreenRotation: ImageVector by lazy {
        buildIcon("ScreenRotation") {
            fillPath {
                moveTo(16.48f, 2.52f)
                curveTo(19.75f, 4.03f, 22.07f, 7.21f, 22.44f, 10.97f)
                curveTo(22.5f, 11.55f, 22.97f, 12f, 23.56f, 12f)
                curveTo(23.81f, 12f, 24f, 11.79f, 23.99f, 11.54f)
                curveTo(23.62f, 5.26f, 18.67f, 0.25f, 12.39f, 0.01f)
                curveTo(11.45f, -0.03f, 10.89f, 1.07f, 11.5f, 1.81f)
                lineTo(13.55f, 4.3f)
                curveTo(13.94f, 4.77f, 14.66f, 4.73f, 15f, 4.22f)
                lineTo(16.48f, 2.52f)
                close()
                moveTo(14.83f, 21.19f)
                lineTo(19.07f, 16.95f)
                curveTo(19.85f, 16.17f, 19.85f, 14.91f, 19.07f, 14.13f)
                lineTo(9.88f, 4.93f)
                curveTo(9.1f, 4.15f, 7.83f, 4.15f, 7.05f, 4.93f)
                lineTo(2.81f, 9.17f)
                curveTo(2.03f, 9.95f, 2.03f, 11.22f, 2.81f, 12f)
                lineTo(12f, 21.19f)
                curveTo(12.78f, 21.97f, 14.05f, 21.97f, 14.83f, 21.19f)
                close()
                moveTo(4.22f, 10.59f)
                lineTo(8.46f, 6.35f)
                lineTo(17.65f, 15.54f)
                lineTo(13.41f, 19.78f)
                lineTo(4.22f, 10.59f)
                close()
                moveTo(7.52f, 21.48f)
                curveTo(4.25f, 19.97f, 1.93f, 16.79f, 1.56f, 13.03f)
                curveTo(1.5f, 12.45f, 1.03f, 12f, 0.44f, 12f)
                curveTo(0.19f, 12f, 0f, 12.21f, 0.01f, 12.46f)
                curveTo(0.38f, 18.74f, 5.33f, 23.75f, 11.61f, 23.99f)
                curveTo(12.55f, 24.03f, 13.11f, 22.93f, 12.5f, 22.19f)
                lineTo(10.45f, 19.7f)
                curveTo(10.06f, 19.23f, 9.34f, 19.27f, 9f, 19.78f)
                lineTo(7.52f, 21.48f)
                close()
            }
        }
    }

    val TouchApp: ImageVector by lazy {
        buildIcon("TouchApp") {
            fillPath {
                moveTo(8.79f, 9.24f)
                verticalLineTo(5.5f)
                curveTo(8.79f, 4.12f, 9.91f, 3f, 11.29f, 3f)
                reflectiveCurveTo(13.79f, 4.12f, 13.79f, 5.5f)
                verticalLineTo(9.24f)
                curveTo(14.99f, 8.43f, 15.79f, 7.06f, 15.79f, 5.5f)
                curveTo(15.79f, 3.01f, 13.78f, 1f, 11.29f, 1f)
                reflectiveCurveTo(6.79f, 3.01f, 6.79f, 5.5f)
                curveTo(6.79f, 7.06f, 7.59f, 8.43f, 8.79f, 9.24f)
                close()
                moveTo(18.84f, 14.87f)
                lineTo(14.3f, 12.61f)
                curveTo(14.11f, 12.52f, 13.9f, 12.47f, 13.69f, 12.47f)
                horizontalLineTo(13f)
                verticalLineTo(6f)
                curveTo(13f, 5.17f, 12.33f, 4.5f, 11.5f, 4.5f)
                reflectiveCurveTo(10f, 5.17f, 10f, 6f)
                verticalLineTo(16.74f)
                lineTo(6.76f, 16.06f)
                curveTo(6.39f, 15.98f, 6.01f, 16.1f, 5.74f, 16.36f)
                curveTo(5.23f, 16.86f, 5.23f, 17.68f, 5.73f, 18.18f)
                lineTo(10.02f, 22.49f)
                curveTo(10.35f, 22.82f, 10.8f, 23f, 11.27f, 23f)
                horizontalLineTo(17.75f)
                curveTo(18.67f, 23f, 19.44f, 22.34f, 19.6f, 21.43f)
                lineTo(20.38f, 16.95f)
                curveTo(20.54f, 16.09f, 19.62f, 15.26f, 18.84f, 14.87f)
                close()
            }
        }
    }

    val VolumeUp: ImageVector by lazy {
        buildIcon("VolumeUp") {
            fillPath {
                moveTo(3f, 10f)
                verticalLineTo(14f)
                curveTo(3f, 14.55f, 3.45f, 15f, 4f, 15f)
                horizontalLineTo(7f)
                lineTo(10.29f, 18.29f)
                curveTo(10.92f, 18.92f, 12f, 18.47f, 12f, 17.58f)
                verticalLineTo(6.41f)
                curveTo(12f, 5.52f, 10.92f, 5.07f, 10.29f, 5.7f)
                lineTo(7f, 9f)
                horizontalLineTo(4f)
                curveTo(3.45f, 9f, 3f, 9.45f, 3f, 10f)
                close()
                moveTo(16.5f, 12f)
                curveTo(16.5f, 10.23f, 15.48f, 8.71f, 14f, 7.97f)
                verticalLineTo(16.02f)
                curveTo(15.48f, 15.29f, 16.5f, 13.77f, 16.5f, 12f)
                close()
                moveTo(14f, 4.45f)
                curveTo(14f, 4.83f, 14.25f, 5.17f, 14.62f, 5.3f)
                curveTo(17.16f, 6.2f, 19f, 8.88f, 19f, 12f)
                reflectiveCurveTo(17.16f, 17.8f, 14.62f, 18.7f)
                curveTo(14.25f, 18.83f, 14f, 19.17f, 14f, 19.55f)
                curveTo(14f, 20.17f, 14.62f, 20.6f, 15.2f, 20.4f)
                curveTo(18.58f, 19.22f, 21f, 15.9f, 21f, 12f)
                reflectiveCurveTo(18.58f, 4.78f, 15.2f, 3.6f)
                curveTo(14.62f, 3.4f, 14f, 3.83f, 14f, 4.45f)
                close()
            }
        }
    }

    val Vibration: ImageVector by lazy {
        buildIcon("Vibration") {
            fillPath {
                moveTo(1f, 15f)
                curveTo(1.55f, 15f, 2f, 14.55f, 2f, 14f)
                verticalLineTo(10f)
                curveTo(2f, 9.45f, 1.55f, 9f, 1f, 9f)
                reflectiveCurveTo(0f, 9.45f, 0f, 10f)
                verticalLineTo(14f)
                curveTo(0f, 14.55f, 0.45f, 15f, 1f, 15f)
                close()
                moveTo(4f, 17f)
                curveTo(4.55f, 17f, 5f, 16.55f, 5f, 16f)
                verticalLineTo(8f)
                curveTo(5f, 7.45f, 4.55f, 7f, 4f, 7f)
                reflectiveCurveTo(3f, 7.45f, 3f, 8f)
                verticalLineTo(16f)
                curveTo(3f, 16.55f, 3.45f, 17f, 4f, 17f)
                close()
                moveTo(22f, 10f)
                verticalLineTo(14f)
                curveTo(22f, 14.55f, 22.45f, 15f, 23f, 15f)
                reflectiveCurveTo(24f, 14.55f, 24f, 14f)
                verticalLineTo(10f)
                curveTo(24f, 9.45f, 23.55f, 9f, 23f, 9f)
                reflectiveCurveTo(22f, 9.45f, 22f, 10f)
                close()
                moveTo(20f, 17f)
                curveTo(20.55f, 17f, 21f, 16.55f, 21f, 16f)
                verticalLineTo(8f)
                curveTo(21f, 7.45f, 20.55f, 7f, 20f, 7f)
                reflectiveCurveTo(19f, 7.45f, 19f, 8f)
                verticalLineTo(16f)
                curveTo(19f, 16.55f, 19.45f, 17f, 20f, 17f)
                close()
                moveTo(16.5f, 3f)
                horizontalLineTo(7.5f)
                curveTo(6.67f, 3f, 6f, 3.67f, 6f, 4.5f)
                verticalLineTo(19.5f)
                curveTo(6f, 20.33f, 6.67f, 21f, 7.5f, 21f)
                horizontalLineTo(16.5f)
                curveTo(17.33f, 21f, 18f, 20.33f, 18f, 19.5f)
                verticalLineTo(4.5f)
                curveTo(18f, 3.67f, 17.33f, 3f, 16.5f, 3f)
                close()
                moveTo(16f, 19f)
                horizontalLineTo(8f)
                verticalLineTo(5f)
                horizontalLineTo(16f)
                verticalLineTo(19f)
                close()
            }
        }
    }

    val Logout: ImageVector by lazy {
        buildIcon("Logout", autoMirror = true) {
            fillPath {
                moveTo(5f, 5f)
                horizontalLineTo(11f)
                curveTo(11.55f, 5f, 12f, 4.55f, 12f, 4f)
                reflectiveCurveTo(11.55f, 3f, 11f, 3f)
                horizontalLineTo(5f)
                curveTo(3.9f, 3f, 3f, 3.9f, 3f, 5f)
                verticalLineTo(19f)
                curveTo(3f, 20.1f, 3.9f, 21f, 5f, 21f)
                horizontalLineTo(11f)
                curveTo(11.55f, 21f, 12f, 20.55f, 12f, 20f)
                reflectiveCurveTo(11.55f, 19f, 11f, 19f)
                horizontalLineTo(5f)
                verticalLineTo(5f)
                close()
                moveTo(20.65f, 11.65f)
                lineTo(17.86f, 8.86f)
                curveTo(17.54f, 8.54f, 17f, 8.76f, 17f, 9.21f)
                verticalLineTo(11f)
                horizontalLineTo(10f)
                curveTo(9.45f, 11f, 9f, 11.45f, 9f, 12f)
                reflectiveCurveTo(9.45f, 13f, 10f, 13f)
                horizontalLineTo(17f)
                verticalLineTo(14.79f)
                curveTo(17f, 15.24f, 17.54f, 15.46f, 17.85f, 15.14f)
                lineTo(20.64f, 12.35f)
                curveTo(20.84f, 12.16f, 20.84f, 11.84f, 20.65f, 11.65f)
                close()
            }
        }
    }

    val Login: ImageVector by lazy {
        buildIcon("Login", autoMirror = true) {
            fillPath {
                moveTo(11f, 7f)
                lineTo(9.6f, 8.4f)
                lineTo(12.2f, 11f)
                horizontalLineTo(2f)
                verticalLineTo(13f)
                horizontalLineTo(12.2f)
                lineTo(9.6f, 15.6f)
                lineTo(11f, 17f)
                lineTo(16f, 12f)
                lineTo(11f, 7f)
                close()
                moveTo(20f, 19f)
                horizontalLineTo(12f)
                verticalLineTo(21f)
                horizontalLineTo(20f)
                curveTo(21.1f, 21f, 22f, 20.1f, 22f, 19f)
                verticalLineTo(5f)
                curveTo(22f, 3.9f, 21.1f, 3f, 20f, 3f)
                horizontalLineTo(12f)
                verticalLineTo(5f)
                horizontalLineTo(20f)
                verticalLineTo(19f)
                close()
            }
        }
    }

    val Share: ImageVector by lazy {
        buildIcon("Share") {
            fillPath {
                moveTo(18f, 16.08f)
                curveTo(17.24f, 16.08f, 16.56f, 16.38f, 16.04f, 16.85f)
                lineTo(8.91f, 12.7f)
                curveTo(8.96f, 12.47f, 9f, 12.24f, 9f, 12f)
                reflectiveCurveTo(8.96f, 11.53f, 8.91f, 11.3f)
                lineTo(15.96f, 7.19f)
                curveTo(16.5f, 7.69f, 17.21f, 8f, 18f, 8f)
                curveTo(19.66f, 8f, 21f, 6.66f, 21f, 5f)
                reflectiveCurveTo(19.66f, 2f, 18f, 2f)
                reflectiveCurveTo(15f, 3.34f, 15f, 5f)
                curveTo(15f, 5.24f, 15.04f, 5.47f, 15.09f, 5.7f)
                lineTo(8.04f, 9.81f)
                curveTo(7.5f, 9.31f, 6.79f, 9f, 6f, 9f)
                curveTo(4.34f, 9f, 3f, 10.34f, 3f, 12f)
                reflectiveCurveTo(4.34f, 15f, 6f, 15f)
                curveTo(6.79f, 15f, 7.5f, 14.69f, 8.04f, 14.19f)
                lineTo(15.16f, 18.35f)
                curveTo(15.11f, 18.56f, 15.08f, 18.78f, 15.08f, 19f)
                curveTo(15.08f, 20.61f, 16.39f, 21.92f, 18f, 21.92f)
                reflectiveCurveTo(20.92f, 20.61f, 20.92f, 19f)
                curveTo(20.92f, 17.39f, 19.61f, 16.08f, 18f, 16.08f)
                close()
            }
        }
    }

    val Shuffle: ImageVector by lazy {
        buildIcon("Shuffle") {
            fillPath {
                moveTo(10.59f, 9.17f)
                lineTo(5.41f, 4f)
                lineTo(4f, 5.41f)
                lineTo(9.17f, 10.58f)
                lineTo(10.59f, 9.17f)
                close()
                moveTo(14.5f, 4f)
                lineTo(16.54f, 6.04f)
                lineTo(4f, 18.59f)
                lineTo(5.41f, 20f)
                lineTo(17.96f, 7.46f)
                lineTo(20f, 9.5f)
                verticalLineTo(4f)
                horizontalLineTo(14.5f)
                close()
                moveTo(14.83f, 13.41f)
                lineTo(13.42f, 14.82f)
                lineTo(16.55f, 17.95f)
                lineTo(14.5f, 20f)
                horizontalLineTo(20f)
                verticalLineTo(14.5f)
                lineTo(17.96f, 16.54f)
                lineTo(14.83f, 13.41f)
                close()
            }
        }
    }
}
