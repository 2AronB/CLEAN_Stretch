// Renders every catalog stretch's keyframes to PNG with the app's own figure code, from every
// camera view. The shapes come from FigureDrawing, the same code the app paints, so a preview
// matches the app (only the colors are fixed light-theme stand-ins). See README.md.
import dev.clean.stretch.catalog.SampleCatalog
import dev.clean.stretch.catalog.toStageProp
import dev.clean.stretch.figure.FigureDrawing
import dev.clean.stretch.figure.Ink
import dev.clean.stretch.figure.MotionPlayer
import dev.clean.stretch.figure.Shape
import dev.clean.stretch.figure.Stage
import dev.clean.stretch.figure.View
import java.awt.BasicStroke
import java.awt.Color
import java.awt.Font
import java.awt.Graphics2D
import java.awt.RenderingHints
import java.awt.geom.Ellipse2D
import java.awt.geom.Line2D
import java.awt.geom.Path2D
import java.awt.image.BufferedImage
import java.io.File
import javax.imageio.ImageIO

private val paper = Color(0xF1, 0xF4, 0xF2)
private val inks = mapOf(
    Ink.Floor to Color(0xE6, 0xEA, 0xE8),
    Ink.Grid to Color(0xD3, 0xD9, 0xD6),
    Ink.Mat to Color(0xD6, 0xDC, 0xD9),
    Ink.MatEdge to Color(0xB9, 0xC2, 0xBE),
    Ink.Shadow to Color(0xA9, 0xB3, 0xAF),
    Ink.Prop to Color(0xB4, 0xBE, 0xBA),
    Ink.Body to Color(0x3E, 0x5C, 0x55),
    Ink.Highlight to Color(0x8A, 0x4F, 0x7D),
    Ink.Outline to Color(0x12, 0x18, 0x16),
)

private fun mix(a: Color, b: Color, t: Float, alpha: Float): Color {
    fun ch(x: Int, y: Int) = (x + (y - x) * t).toInt().coerceIn(0, 255)
    return Color(ch(a.red, b.red), ch(a.green, b.green), ch(a.blue, b.blue), (alpha * 255).toInt().coerceIn(0, 255))
}

private fun Graphics2D.paint(s: Shape, palette: Map<Ink, Color> = inks, background: Color = paper) {
    color = mix(palette.getValue(s.ink), background, s.fade, s.alpha)
    when (s) {
        is Shape.Poly -> {
            val p = Path2D.Float().apply { s.points.forEachIndexed { i, v -> if (i == 0) moveTo(v.x, v.y) else lineTo(v.x, v.y) }; closePath() }
            if (s.fill) fill(p)
            if (s.stroke > 0f) { stroke = BasicStroke(s.stroke, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND); draw(p) }
        }
        is Shape.Line -> {
            stroke = BasicStroke(s.width, if (s.round) BasicStroke.CAP_ROUND else BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND)
            draw(Line2D.Float(s.a.x, s.a.y, s.b.x, s.b.y))
        }
        is Shape.Dot -> fill(Ellipse2D.Float(s.center.x - s.radius, s.center.y - s.radius, 2 * s.radius, 2 * s.radius))
        is Shape.Torso -> {
            val p = Path2D.Float().apply {
                moveTo(s.hipNear.x, s.hipNear.y)
                quadTo(s.curveNear.x, s.curveNear.y, s.shoulderNear.x, s.shoulderNear.y)
                lineTo(s.shoulderFar.x, s.shoulderFar.y)
                quadTo(s.curveFar.x, s.curveFar.y, s.hipFar.x, s.hipFar.y)
                closePath()
            }
            fill(p)
            stroke = BasicStroke(s.width, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND); draw(p)
        }
    }
}

/**
 * Args: [outDir] [key ...]. With keys, only those stretches are drawn; "rom" or "rom:<key>" draws
 * range-of-motion check pictures (one column per level).
 * Each PNG: one row per view (the stretch's starting view first, marked *), one column per keyframe.
 */
fun main(args: Array<String>) {
    val outDir = File(args.getOrElse(0) { "tools/pose-preview/out" }).apply { mkdirs() }
    val only = args.drop(1).toSet()
    val stretches = SampleCatalog.all.filter { only.isEmpty() || it.key in only }
    val cell = 240
    val names = listOf("start", "stretch", "deep")
    for (s in stretches) {
        val poses = MotionPlayer.keyframes(s.motion)
        val deepCount = if (s.motion.deep != null) 1 else 0
        fun frameName(i: Int) = if (i < 2 + deepCount) names[i] else "step ${i - deepCount}"
        val views = listOf(s.motion.view) + View.entries.filter { it != s.motion.view }
        val img = BufferedImage(cell * poses.size, cell * views.size + 28, BufferedImage.TYPE_INT_RGB)
        val g = img.createGraphics()
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE)
        g.color = paper; g.fillRect(0, 0, img.width, img.height)
        g.color = Color.DARK_GRAY; g.font = Font(Font.SANS_SERIF, Font.BOLD, 14)
        g.drawString("${s.name}  (${s.key})", 8, 19)
        views.forEachIndexed { row, view ->
            val stage = Stage.of(poses, view.camera, s.prop?.toStageProp())
            poses.forEachIndexed { col, pose ->
                val sub = g.create(col * cell, 28 + row * cell, cell, cell) as Graphics2D
                FigureDrawing.shapes(pose, stage, s.highlight, cell.toFloat(), cell.toFloat()).forEach { sub.paint(it) }
                sub.color = Color.DARK_GRAY; sub.font = Font(Font.SANS_SERIF, Font.PLAIN, 12)
                sub.drawString("${view.label}${if (row == 0) " *" else ""} · ${frameName(col)}", 6, 14)
                sub.dispose()
            }
        }
        g.dispose()
        ImageIO.write(img, "png", File(outDir, "${s.key}.png"))
    }
    // Range-of-motion check pictures: "rom" draws every check, "rom:<key>" one check. One column per level.
    val roms = dev.clean.stretch.plan.RomTests.all.filter { t -> "rom" in only || "rom:${t.key}" in only }
    for (t in roms) {
        val views = listOf(t.view) + View.entries.filter { it != t.view }
        val img = BufferedImage(cell * t.pictures.size, cell * views.size + 28, BufferedImage.TYPE_INT_RGB)
        val g = img.createGraphics()
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
        g.color = paper; g.fillRect(0, 0, img.width, img.height)
        g.color = Color.DARK_GRAY; g.font = Font(Font.SANS_SERIF, Font.BOLD, 14)
        g.drawString("Check: ${t.name}  (${t.key})", 8, 19)
        views.forEachIndexed { row, view ->
            val stage = Stage.of(t.pictures, view.camera, null)
            t.pictures.forEachIndexed { col, pose ->
                val sub = g.create(col * cell, 28 + row * cell, cell, cell) as Graphics2D
                FigureDrawing.shapes(pose, stage, t.highlight, cell.toFloat(), cell.toFloat()).forEach { sub.paint(it) }
                sub.color = Color.DARK_GRAY; sub.font = Font(Font.SANS_SERIF, Font.PLAIN, 11)
                sub.drawString("${view.label}${if (row == 0) " *" else ""} · ${t.levels[col]}", 6, 14)
                sub.dispose()
            }
        }
        g.dispose()
        ImageIO.write(img, "png", File(outDir, "rom_${t.key}.png"))
    }
    val feature = if ("feature" in only) { drawFeatureGraphic(outDir); 1 } else 0
    println("Wrote ${stretches.size + roms.size + feature} previews to ${outDir.path}")
}

// ---- Draft Play Store feature graphic (1024 x 500), run with the key "feature". ----
// Colours are the app's light theme (ui/theme/Theme.kt) put through the same mixing as
// figureColors() in ui/figure/FigureView.kt, so the figures look as they do in the app.

private fun rgb(hex: Int) = Color(hex shr 16 and 0xFF, hex shr 8 and 0xFF, hex and 0xFF)
private fun lerp(a: Color, b: Color, t: Float) = mix(a, b, t, 1f)

private val appBackground = rgb(0xFFF8F5)   // surface / background
private val appOnSurface = rgb(0x221A16)
private val appOnSurfaceVariant = rgb(0x53433D)
private val appPrimary = rgb(0xA0461C)
private val appTertiary = rgb(0x4E6A3A)
private val appOutlineVariant = rgb(0xD8C2B9)
private val appCard = rgb(0xF8EBE5)         // surfaceContainer

private fun appInks(background: Color): Map<Ink, Color> {
    val floor = lerp(appOutlineVariant, background, 0.2f)
    return mapOf(
        Ink.Floor to lerp(background, floor, 0.14f),
        Ink.Grid to lerp(background, floor, 0.38f),
        Ink.Mat to lerp(background, floor, 0.34f),
        Ink.MatEdge to lerp(background, floor, 0.62f),
        Ink.Shadow to lerp(background, floor, 0.78f),
        Ink.Prop to lerp(appOutlineVariant, background, 0.35f),
        Ink.Body to lerp(appOnSurface, appPrimary, 0.35f),
        Ink.Highlight to appTertiary,
        Ink.Outline to lerp(Color.BLACK, appPrimary, 0.1f),
    )
}

private fun drawFeatureGraphic(outDir: File) {
    val w = 1024; val h = 500
    val img = BufferedImage(w, h, BufferedImage.TYPE_INT_RGB)
    val g = img.createGraphics()
    g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
    g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON)
    g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE)
    g.color = appBackground; g.fillRect(0, 0, w, h)

    // Left: name and the store short description (PLAY_RELEASE.md), no health claims.
    g.color = appPrimary; g.fillRoundRect(56, 150, 64, 8, 8, 8)
    g.color = appOnSurface; g.font = Font(Font.SANS_SERIF, Font.BOLD, 64)
    g.drawString("Stretch", 52, 236)
    g.color = appOnSurfaceVariant; g.font = Font(Font.SANS_SERIF, Font.PLAIN, 24)
    g.drawString("Hands-free stretching routines", 56, 284)
    g.drawString("that fit your goals.", 56, 316)
    g.color = appPrimary; g.font = Font(Font.SANS_SERIF, Font.BOLD, 18)
    g.drawString("Offline  ·  No ads  ·  No account", 56, 362)

    // Right: three moves at their "stretch" keyframe, each in a rounded card.
    val wanted = listOf("standing_side_bend", "overhead_reach", "knee_circles")
    val picks = (wanted.mapNotNull { k -> SampleCatalog.all.firstOrNull { it.key == k } } +
        SampleCatalog.all).distinctBy { it.key }.take(3)
    val cardW = 186; val cardH = 340; val gap = 14
    val x0 = w - 40 - 3 * cardW - 2 * gap; val y0 = (h - cardH) / 2
    val inks = appInks(appCard)
    picks.forEachIndexed { i, s ->
        val poses = MotionPlayer.keyframes(s.motion)
        val pose = poses[minOf(1, poses.size - 1)]
        val stage = Stage.of(poses, s.motion.view.camera, s.prop?.toStageProp())
        val x = x0 + i * (cardW + gap)
        val sub = g.create(x, y0, cardW, cardH) as Graphics2D
        sub.clip(java.awt.geom.RoundRectangle2D.Float(0f, 0f, cardW.toFloat(), cardH.toFloat(), 36f, 36f))
        sub.color = appCard; sub.fillRect(0, 0, cardW, cardH)
        FigureDrawing.shapes(pose, stage, s.highlight, cardW.toFloat(), cardH.toFloat())
            .forEach { sub.paint(it, inks, appCard) }
        sub.dispose()
    }
    g.dispose()
    ImageIO.write(img, "png", File(outDir, "feature_graphic_1024x500.png"))
}
