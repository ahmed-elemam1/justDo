package com.ahmedelemam.justdo.core.notifications

import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.graphics.vector.VectorPath
import androidx.core.graphics.createBitmap
import com.ahmedelemam.justdo.core.designsystem.icon.JustDoIcons
import com.ahmedelemam.justdo.core.designsystem.theme.DarkJustDoColors
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoColors
import com.ahmedelemam.justdo.core.designsystem.theme.LightJustDoColors
import com.ahmedelemam.justdo.core.designsystem.theme.tone
import com.ahmedelemam.justdo.core.model.Category
import com.ahmedelemam.justdo.core.ui.icon
import com.ahmedelemam.justdo.core.ui.tone

/**
 * The pictures on the right of a notification ("large icon"), drawn to bitmaps from the design system:
 * a category's tile (its soft colour + icon, like a task card), the done tick, and today's date.
 * Colours follow the phone's dark mode, since that's what the notification shade uses.
 */
internal class NotificationArt(private val context: Context) {

    private val colors: JustDoColors
        get() {
            val night = Resources.getSystem().configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
            return if (night == Configuration.UI_MODE_NIGHT_YES) DarkJustDoColors else LightJustDoColors
        }

    /** Text colour for "Overdue": coral ink, readable on the shade in either mode. */
    val overdueColor: Int get() = colors.coralInk.toArgb()

    fun categoryTile(category: Category): Bitmap {
        val tone = colors.tone(category.tone())
        return iconTile(category.icon(), tone.soft, tone.ink)
    }

    fun doneTile(): Bitmap = colors.let { iconTile(JustDoIcons.Check, it.mintSoft, it.mintInk) }

    /** "SAT" over "21" on Iris, like a tear-off calendar page. */
    fun dateTile(weekday: String, day: String): Bitmap {
        val px = sizePx()
        return createBitmap(px, px).also { bitmap ->
            val canvas = Canvas(bitmap)
            drawTile(canvas, px, colors.primary.toArgb())
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = colors.onPrimary.toArgb()
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            paint.textSize = px * 0.17f
            paint.letterSpacing = 0.08f
            canvas.drawText(weekday, px / 2f, px * 0.38f, paint)
            paint.textSize = px * 0.38f
            paint.letterSpacing = 0f
            canvas.drawText(day, px / 2f, px * 0.79f, paint)
        }
    }

    private fun iconTile(icon: ImageVector, background: Color, foreground: Color): Bitmap {
        val px = sizePx()
        return createBitmap(px, px).also { bitmap ->
            val canvas = Canvas(bitmap)
            drawTile(canvas, px, background.toArgb())
            val glyph = px * 0.5f
            canvas.translate((px - glyph) / 2f, (px - glyph) / 2f)
            canvas.scale(glyph / icon.viewportWidth, glyph / icon.viewportHeight)
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                color = foreground.toArgb()
                strokeCap = Paint.Cap.ROUND
                strokeJoin = Paint.Join.ROUND
            }
            // JustDoIcons are flat lists of stroked paths, so no groups or transforms to follow.
            icon.root.forEach { node ->
                if (node is VectorPath) {
                    paint.strokeWidth = node.strokeLineWidth
                    canvas.drawPath(PathParser().addPathNodes(node.pathData).toPath().asAndroidPath(), paint)
                }
            }
        }
    }

    private fun drawTile(canvas: Canvas, px: Int, color: Int) {
        val radius = px * 0.27f
        canvas.drawRoundRect(0f, 0f, px.toFloat(), px.toFloat(), radius, radius, Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color })
    }

    private fun sizePx(): Int = context.resources.getDimensionPixelSize(android.R.dimen.notification_large_icon_width)
}
