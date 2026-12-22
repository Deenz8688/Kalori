package com.deenzstudios.kalori

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Shader
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.View
import androidx.core.graphics.PathParser
import kotlin.math.min

/** Daily water progress shown as a human silhouette filling from the feet up. */
class WaterRingView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {
    private var ratio = 0f
    private var consumedMl = 0
    private var targetMl = 3000
    private var animator: ValueAnimator? = null
    private val density = resources.displayMetrics.density
    // Original contours: a relaxed standing pose, with hands close to the body.
    private val maleBody = PathParser.createPathFromPathData(
        "M43,35 C38,31 37,24 37,18 C37,8 42,3 50,3 " +
        "C60,3 65,9 64,19 C64,26 61,32 57,35 L57,41 " +
        "C62,44 71,45 76,49 C81,53 83,64 84,76 L85,96 " +
        "C85,104 80,109 75,112 L72,130 C73,150 70,179 70,201 " +
        "L76,209 C82,211 83,216 78,217 L64,217 C59,217 57,214 57,209 " +
        "L54,174 L50,145 L45,174 L42,207 C42,214 39,218 34,218 " +
        "L24,218 C20,218 20,214 23,210 L27,202 L28,170 L29,143 " +
        "L28,112 C22,109 18,103 18,95 L18,76 C18,62 21,53 26,49 " +
        "C31,45 38,44 43,41 Z"
    )!!
    private val femaleBody = PathParser.createPathFromPathData(
        "M30,49 C33,39 32,28 35,18 C38,8 43,3 51,3 " +
        "C61,3 67,11 69,22 C71,32 68,41 74,49 " +
        "C79,52 82,60 83,73 L86,112 C87,117 84,120 81,120 " +
        "L78,143 C77,149 73,149 71,145 " +
        "C72,158 67,177 65,194 L65,205 L70,212 " +
        "C73,217 69,219 65,219 L57,219 C53,218 52,215 52,209 " +
        "L51,178 L49,152 L46,178 L44,208 C44,215 42,219 38,219 " +
        "L30,219 C26,219 25,215 29,211 L32,204 L31,189 " +
        "C28,172 26,157 28,142 C25,147 21,147 20,142 " +
        "L17,121 C13,121 12,117 13,112 L16,75 " +
        "C17,61 18,53 25,51 Z"
    )!!
    private var body: Path = maleBody

    fun setGender(gender: String?) {
        body = if (gender.equals("Perempuan", ignoreCase = true) ||
            gender.equals("Female", ignoreCase = true)) femaleBody else maleBody
        invalidate()
    }
    private val emptyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = LinearGradient(25f, 0f, 75f, 220f,
            Color.rgb(241, 248, 251), Color.rgb(215, 234, 242), Shader.TileMode.CLAMP)
    }
    private val waterPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = LinearGradient(0f, 0f, 0f, 220f,
            Color.rgb(76, 199, 245), Color.rgb(20, 128, 216), Shader.TileMode.CLAMP)
    }
    private val outlinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 0.85f
        color = Color.rgb(139, 188, 209)
        strokeJoin = Paint.Join.ROUND
    }
    private val percentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.rgb(20, 101, 158)
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textSize = 26f * density
    }
    private val amountPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.rgb(84, 110, 122)
        textAlign = Paint.Align.CENTER
        textSize = 14f * density
    }
    private val water = Path()

    fun setProgress(consumedMl: Int, targetMl: Int) {
        this.consumedMl = consumedMl.coerceAtLeast(0)
        this.targetMl = if (targetMl > 0) targetMl else 3000
        val nextRatio = (this.consumedMl.toFloat() / this.targetMl).coerceIn(0f, 1f)
        contentDescription = "Air diminum: ${this.consumedMl} daripada ${this.targetMl} ml, %.0f peratus".format(nextRatio * 100)
        animator?.cancel()
        if (isLaidOut && isAttachedToWindow && ratio != nextRatio) {
            animator = ValueAnimator.ofFloat(ratio, nextRatio).apply {
                duration = 650
                addUpdateListener { ratio = it.animatedValue as Float; invalidate() }
                start()
            }
        } else {
            ratio = nextRatio
            invalidate()
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val availableHeight = height - paddingTop - paddingBottom - 64f * density
        val scale = min((width - paddingLeft - paddingRight) / 100f, availableHeight / 220f)
        if (scale <= 0f) return
        val centerX = paddingLeft + (width - paddingLeft - paddingRight) / 2f
        val checkpoint = canvas.save()
        canvas.translate(centerX - 50f * scale, paddingTop.toFloat())
        canvas.scale(scale, scale)
        canvas.drawPath(body, emptyPaint)
        if (ratio > 0f) {
            val clipCheckpoint = canvas.save()
            canvas.clipPath(body)
            val level = 220f * (1f - ratio)
            water.reset()
            water.moveTo(-5f, level)
            if (ratio < 1f) {
                water.cubicTo(20f, level - 3f, 35f, level + 3f, 50f, level)
                water.cubicTo(65f, level - 3f, 85f, level + 3f, 105f, level)
            } else {
                water.lineTo(105f, level)
            }
            water.lineTo(105f, 225f)
            water.lineTo(-5f, 225f)
            water.close()
            canvas.drawPath(water, waterPaint)
            canvas.restoreToCount(clipCheckpoint)
        }
        canvas.drawPath(body, outlinePaint)
        canvas.restoreToCount(checkpoint)
        val textY = paddingTop + 220f * scale + 28f * density
        canvas.drawText("%.0f%%".format(ratio * 100), centerX, textY, percentPaint)
        canvas.drawText("%.2f L / %.2f L".format(consumedMl / 1000f, targetMl / 1000f),
            centerX, textY + 22f * density, amountPaint)
    }

    override fun onDetachedFromWindow() {
        animator?.cancel()
        animator = null
        super.onDetachedFromWindow()
    }
}
