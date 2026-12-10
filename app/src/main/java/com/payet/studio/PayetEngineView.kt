package com.payet.studio

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.View
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

class PayetEngineView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    private var shirtBitmap: Bitmap? = null
    private var patternStyle = 1 // 1: Kerah V Modern, 2: Tabur Mutiara & Kristal, 3: Sabuk Pinggang
    private var themeIndex = 0

    // Transformasi gestur (geser & cubit/zoom hiasan payet agar pas di baju)
    private var offsetX = 0f
    private var offsetY = 0f
    private var scaleFactor = 1.0f
    private var lastTouchX = 0f
    private var lastTouchY = 0f

    private val scaleDetector = ScaleGestureDetector(context,
        object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
            override fun onScale(detector: ScaleGestureDetector): Boolean {
                scaleFactor *= detector.scaleFactor
                scaleFactor = scaleFactor.coerceIn(0.4f, 2.5f)
                invalidate()
                return true
            }
        })

    // Palet warna payet modern (Emas, Perak Kristal, Rose Gold, Emerald)
    private val colorThemes = listOf(
        intArrayOf(Color.parseColor("#FFD700"), Color.parseColor("#FFF8DC"), Color.parseColor("#B8860B")), // Gold Luxury
        intArrayOf(Color.parseColor("#E0E0E0"), Color.parseColor("#FFFFFF"), Color.parseColor("#9E9E9E")), // Silver Crystal
        intArrayOf(Color.parseColor("#F4C2C2"), Color.parseColor("#FFF0F5"), Color.parseColor("#C08081")), // Rose Gold
        intArrayOf(Color.parseColor("#50C878"), Color.parseColor("#E0FFF0"), Color.parseColor("#1E6B3A"))  // Emerald Glamour
    )

    private val paintBead = Paint(Paint.ANTI_ALIAS_FLAG)
    private val paintShadow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(95, 0, 0, 0)
    }
    private val paintSparkle = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        strokeWidth = 2.5f
    }

    fun setShirtImage(bitmap: Bitmap) {
        shirtBitmap = bitmap
        offsetX = 0f
        offsetY = 0f
        scaleFactor = 1.0f
        invalidate()
    }

    fun setPatternStyle(style: Int) {
        patternStyle = style
        invalidate()
    }

    fun cycleColorTheme() {
        themeIndex = (themeIndex + 1) % colorThemes.size
        invalidate()
    }

    fun exportResultBitmap(): Bitmap {
        val result = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(result)
        draw(canvas)
        return result
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        scaleDetector.onTouchEvent(event)
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                lastTouchX = event.x
                lastTouchY = event.y
            }
            MotionEvent.ACTION_MOVE -> {
                if (!scaleDetector.isInProgress) {
                    offsetX += (event.x - lastTouchX)
                    offsetY += (event.y - lastTouchY)
                    invalidate()
                }
                lastTouchX = event.x
                lastTouchY = event.y
            }
        }
        return true
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawColor(Color.parseColor("#1E1E1E"))

        // 1. Gambar Foto Baju Polos
        shirtBitmap?.let { bmp ->
            val scale = minOf(width.toFloat() / bmp.width, height.toFloat() / bmp.height)
            val drawW = bmp.width * scale
            val drawH = bmp.height * scale
            val left = (width - drawW) / 2f
            val top = (height - drawH) / 2f
            val destRect = RectF(left, top, left + drawW, top + drawH)
            canvas.drawBitmap(bmp, null, destRect, null)
        } ?: run {
            // Siluet baju default jika belum upload
            drawPlaceholderShirt(canvas)
        }

        // 2. Gambar Hiasan Payet Modern Otomatis
        canvas.save()
        val cx = width / 2f + offsetX
        val cy = height / 2f + offsetY
        canvas.translate(cx, cy)
        canvas.scale(scaleFactor, scaleFactor)

        when (patternStyle) {
            1 -> drawModernVNeckPattern(canvas)
            2 -> drawScatteredPearlCrystal(canvas)
            3 -> drawModernWaistBelt(canvas)
        }
        canvas.restore()
    }

    private fun drawPlaceholderShirt(canvas: Canvas) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#2E2E2E") }
        val path = Path().apply {
            moveTo(width * 0.32f, height * 0.22f)
            lineTo(width * 0.68f, height * 0.22f)
            lineTo(width * 0.85f, height * 0.38f)
            lineTo(width * 0.76f, height * 0.45f)
            lineTo(width * 0.68f, height * 0.36f)
            lineTo(width * 0.68f, height * 0.82f)
            lineTo(width * 0.32f, height * 0.82f)
            lineTo(width * 0.32f, height * 0.36f)
            lineTo(width * 0.24f, height * 0.45f)
            lineTo(width * 0.15f, height * 0.38f)
            close()
        }
        canvas.drawPath(path, p)
    }

    // Pola 1: Payet Kerah V Bertingkat dengan Rumbai Kristal
    private fun drawModernVNeckPattern(canvas: Canvas) {
        val steps = 16
        val spreadX = width * 0.18f
        val startY = -height * 0.24f
        val endY = -height * 0.02f

        for (i in 0..steps) {
            val t = i.toFloat() / steps
            val xOffset = spreadX * (1f - t)
            val y = startY + (endY - startY) * t

            // Sisi Kiri & Kanan Kerah
            listOf(-xOffset, xOffset).forEach { x ->
                drawPearlBead(canvas, x, y, 9f)
                drawSequinDisc(canvas, x * 1.18f, y - 6f, 7f)
                if (i % 2 == 0) {
                    drawDiamondCrystal(canvas, x * 1.32f, y + 8f, 8f)
                }
            }
        }
        // Ornamen puncak bawah V
        drawDiamondCrystal(canvas, 0f, endY + 18f, 13f)
        drawPearlBead(canvas, 0f, endY + 38f, 9f)
        drawSparkle(canvas, 0f, endY + 18f, 18f)
    }

    // Pola 2: Taburan Mutiara & Kristal Geometris Dada
    private fun drawScatteredPearlCrystal(canvas: Canvas) {
        val rand = Random(42) // Seed tetap agar pola konsisten & rapi
        val areaW = width * 0.26f
        val areaH = height * 0.22f

        for (i in 0 until 55) {
            val rx = (rand.nextFloat() * 2f - 1f) * areaW
            val ry = (rand.nextFloat() * 2f - 1f) * areaH - height * 0.08f
            when (i % 3) {
                0 -> drawPearlBead(canvas, rx, ry, rand.nextFloat() * 5f + 5f)
                1 -> drawSequinDisc(canvas, rx, ry, rand.nextFloat() * 4f + 5f)
                2 -> {
                    drawDiamondCrystal(canvas, rx, ry, 7f)
                    if (i % 9 == 0) drawSparkle(canvas, rx, ry, 14f)
                }
            }
        }
    }

    // Pola 3: Sabuk Payet Pinggang (Waistline Luxury)
    private fun drawModernWaistBelt(canvas: Canvas) {
        val beltW = width * 0.30f
        val yCenter = height * 0.08f
        val count = 18

        for (i in -count..count) {
            val t = i.toFloat() / count
            val x = t * beltW
            val waveY = yCenter + sin(t * Math.PI).toFloat() * 14f

            drawSequinDisc(canvas, x, waveY - 10f, 7f)
            drawPearlBead(canvas, x, waveY, 8f)
            drawSequinDisc(canvas, x, waveY + 10f, 7f)

            if (i % 4 == 0) {
                drawDiamondCrystal(canvas, x, waveY, 10f)
            }
        }
        drawSparkle(canvas, 0f, yCenter, 20f)
    }

    // Menggambar Mutiara 3D dengan efek gradasi cahaya
    private fun drawPearlBead(canvas: Canvas, x: Float, y: Float, radius: Float) {
        val palette = colorThemes[themeIndex]
        canvas.drawCircle(x + 2f, y + 3f, radius, paintShadow)
        paintBead.shader = RadialGradient(
            x - radius * 0.3f, y - radius * 0.3f, radius * 1.2f,
            intArrayOf(palette[1], palette[0], palette[2]),
            floatArrayOf(0.1f, 0.65f, 1.0f),
            Shader.TileMode.CLAMP
        )
        canvas.drawCircle(x, y, radius, paintBead)
        paintBead.shader = null
    }

    // Menggambar Payet Piringan Pipih Berkilau (Sequin)
    private fun drawSequinDisc(canvas: Canvas, x: Float, y: Float, radius: Float) {
        val palette = colorThemes[themeIndex]
        canvas.drawCircle(x + 1.5f, y + 2f, radius, paintShadow)
        paintBead.color = palette[0]
        canvas.drawCircle(x, y, radius, paintBead)
        paintBead.color = palette[1]
        canvas.drawCircle(x, y, radius * 0.45f, paintBead)
    }

    // Menggambar Kristal Berlian (Rhinestone)
    private fun drawDiamondCrystal(canvas: Canvas, x: Float, y: Float, size: Float) {
        val palette = colorThemes[themeIndex]
        val path = Path().apply {
            moveTo(x, y - size)
            lineTo(x + size * 0.8f, y)
            lineTo(x, y + size)
            lineTo(x - size * 0.8f, y)
            close()
        }
        paintBead.color = palette[1]
        canvas.drawPath(path, paintBead)
        paintBead.color = palette[0]
        canvas.drawCircle(x, y, size * 0.3f, paintBead)
    }

    // Efek kilau cahaya (Glint)
    private fun drawSparkle(canvas: Canvas, x: Float, y: Float, len: Float) {
        canvas.drawLine(x - len, y, x + len, y, paintSparkle)
        canvas.drawLine(x, y - len, x, y + len, paintSparkle)
        val diag = len * 0.6f
        canvas.drawLine(x - diag, y - diag, x + diag, y + diag, paintSparkle)
        canvas.drawLine(x - diag, y + diag, x + diag, y - diag, paintSparkle)
    }
}
