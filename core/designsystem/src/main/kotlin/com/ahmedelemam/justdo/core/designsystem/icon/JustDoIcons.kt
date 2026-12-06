package com.ahmedelemam.justdo.core.designsystem.icon

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/**
 * justDo icon set — 24-unit grid, 2px round strokes (same paths as the design system).
 * Colour comes from the Icon's tint, so the stroke colour here is irrelevant.
 */
object JustDoIcons {
    val Home = icon("Home", "M4 10.5 12 4l8 6.5V19a1 1 0 0 1-1 1h-4v-6H9v6H5a1 1 0 0 1-1-1z")
    val Tasks = icon("Tasks", "m4 7 2 2 4-4M4 16l2 2 4-4", "M13 7h7M13 17h7")
    val Calendar = icon("Calendar", rect(3f, 5f, 18f, 16f, 3f), "M8 3v4M16 3v4M3 10h18")
    val Folder = icon("Folder", "M3 7a2 2 0 0 1 2-2h4l2 2h8a2 2 0 0 1 2 2v8a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z")
    val User = icon("User", circle(12f, 8f, 4f), "M4 20c1.5-3.5 4.5-5 8-5s6.5 1.5 8 5")
    val Plus = icon("Plus", "M12 5v14M5 12h14")
    val Check = icon("Check", "m5 12.5 4.5 4.5L19 7.5", strokeWidth = 3f)
    val Close = icon("Close", "M6 6l12 12M18 6 6 18")
    val Bell = icon("Bell", "M6 16v-5a6 6 0 0 1 12 0v5l1.5 2h-15z", "M10 20a2 2 0 0 0 4 0")
    val Clock = icon("Clock", circle(12f, 12f, 9f), "M12 7v5l3 2")
    val ChevronDown = icon("ChevronDown", "m6 9 6 6 6-6")
    val ChevronLeft = icon("ChevronLeft", "m15 6-6 6 6 6", autoMirror = true)
    val ChevronRight = icon("ChevronRight", "m9 6 6 6-6 6", autoMirror = true)
    val ArrowLeft = icon("ArrowLeft", "M19 12H5M11 6l-6 6 6 6", autoMirror = true)
    val ArrowRight = icon("ArrowRight", "M5 12h14M13 6l6 6-6 6", autoMirror = true)
    val Briefcase = icon("Briefcase", rect(3f, 7f, 18f, 13f, 3f), "M9 7V5a2 2 0 0 1 2-2h2a2 2 0 0 1 2 2v2M3 13h18")
    val Book = icon("Book", "M5 4h11a3 3 0 0 1 3 3v13H8a3 3 0 0 1-3-3z", "M5 17a3 3 0 0 1 3-3h11")
    val Heart = icon("Heart", "M12 20s-7-4.5-7-10a4 4 0 0 1 7-2.5A4 4 0 0 1 19 10c0 5.5-7 10-7 10z")
    val Search = icon("Search", circle(11f, 11f, 7f), "m20 20-3.5-3.5")
    val Camera = icon("Camera", rect(3f, 7f, 18f, 13f, 3f), "M8 7l1.5-3h5L16 7", circle(12f, 13.5f, 3.5f))
    val Image = icon("Image", rect(3f, 4f, 18f, 16f, 3f), circle(9f, 10f, 1.5f), "m21 16-5-5-9 9")
    val Sliders = icon("Sliders", "M4 7h10M18 7h2M4 17h4M12 17h8", circle(16f, 7f, 2f), circle(10f, 17f, 2f))
    val Flag = icon("Flag", "M5 21V4M5 4h11l-2 4 2 4H5")
    // Project icons (and category chips)
    val Code = icon("Code", "m8 8-4 4 4 4M16 8l4 4-4 4M13.5 5l-3 14")
    val Palette = icon(
        "Palette",
        "M12 3a9 9 0 1 0 0 18c1.1 0 2-.9 2-2 0-.5-.2-1-.5-1.3-.3-.4-.5-.8-.5-1.3 0-1.1.9-2 2-2h2a4 4 0 0 0 4-4c0-4.1-4-7.4-9-7.4z",
        circle(7.5f, 11.5f, 0.6f), circle(10f, 7.5f, 0.6f), circle(15f, 8f, 0.6f),
    )
    val Dumbbell = icon("Dumbbell", "M6 7v10M3 9.5v5M18 7v10M21 9.5v5M6 12h12")
    val Cart = icon("Cart", "M3 4h2l2.4 11h10.2L20 7H6.2", circle(9f, 19.5f, 1.5f), circle(17f, 19.5f, 1.5f))
    val Plane = icon("Plane", "M10.5 4.5c0-1 .7-1.5 1.5-1.5s1.5.5 1.5 1.5V9l7 4v2l-7-2v4l2 1.5V20l-3.5-1-3.5 1v-1.5l2-1.5v-4l-7 2v-2l7-4z")
    val Wallet = icon("Wallet", rect(3f, 6f, 18f, 14f, 3f), "M21 11h-4a1.5 1.5 0 0 0 0 3h4", "M6 6l9-3 1 3")
    val GraduationCap = icon("GraduationCap", "M2 9.5 12 5l10 4.5-10 4.5z", "M6 11.5V16c3.5 2.5 8.5 2.5 12 0v-4.5", "M22 9.5V14")
    val Text = icon("Text", "M4 6h16M4 12h16M4 18h10")
    val More = icon("More", circle(5f, 12f, 1f), circle(12f, 12f, 1f), circle(19f, 12f, 1f))

    val Edit = icon("Edit", "M4 20h4L18.5 9.5a2.1 2.1 0 0 0-3-3L5 17z", "M13.5 6.5l3 3")
    val Trash = icon("Trash", "M4 7h16M10 11v6M14 11v6", "M6 7l1 13h10l1-13M9 7V4h6v3")
    val Globe = icon("Globe", circle(12f, 12f, 9f), "M3 12h18", "M12 3a14 14 0 0 1 0 18a14 14 0 0 1 0-18")
    val Phone = icon("Phone", rect(7f, 3f, 10f, 18f, 2.5f), "M11 17.5h2")
}

/** [autoMirror]: direction icons (arrows, chevrons) flip in right-to-left languages. */
private fun icon(name: String, vararg paths: String, strokeWidth: Float = 2f, autoMirror: Boolean = false): ImageVector =
    ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
        autoMirror = autoMirror,
    ).apply {
        paths.forEach { data ->
            addPath(
                pathData = addPathNodes(data),
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = strokeWidth,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
        }
    }.build()

/** SVG <circle> as a path (two half-arcs). */
private fun circle(cx: Float, cy: Float, r: Float) =
    "M${cx - r},$cy a$r,$r 0 1,0 ${2 * r},0 a$r,$r 0 1,0 ${-2 * r},0"

/** SVG <rect rx> as a path. */
private fun rect(x: Float, y: Float, w: Float, h: Float, r: Float) =
    "M${x + r},$y h${w - 2 * r} a$r,$r 0 0 1 $r,$r v${h - 2 * r} a$r,$r 0 0 1 -$r,$r " +
            "h${-(w - 2 * r)} a$r,$r 0 0 1 -$r,-$r v${-(h - 2 * r)} a$r,$r 0 0 1 $r,-$r z"