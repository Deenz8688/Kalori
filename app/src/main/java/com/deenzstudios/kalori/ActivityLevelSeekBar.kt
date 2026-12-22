package com.deenzstudios.kalori

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import androidx.appcompat.widget.AppCompatSeekBar
import kotlin.math.floor

/** Five discrete levels with the handle centered inside its color segment. */
class ActivityLevelSeekBar @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : AppCompatSeekBar(context, attrs) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val track = RectF()
    private val clip = Path()
    private val density = resources.displayMetrics.density
    private val colors = intArrayOf(0xFFC8EDAC.toInt(), 0xFFA6C991.toInt(),
        0xFF25AF4A.toInt(), 0xFFFF8724.toInt(), 0xFFEB252D.toInt())

    init { max = 4 }

    override fun onDraw(canvas: Canvas) {
        val centerY = height / 2f
        val trackHeight = 32f * density
        track.set(paddingLeft.toFloat(), centerY - trackHeight / 2,
            (width - paddingRight).toFloat(), centerY + trackHeight / 2)
        if (track.width() <= 0) return
        clip.reset()
        clip.addRoundRect(track, trackHeight / 2, trackHeight / 2, Path.Direction.CW)
        val segmentWidth = track.width() / colors.size
        val gradientColors = intArrayOf(0xFFC8EDAC.toInt(), 0xFF63C66B.toInt(),
            0xFF25AF4A.toInt(), 0xFFF2D64B.toInt(), 0xFFFF8724.toInt(), 0xFFEB252D.toInt())
        val rtl = layoutDirection == View.LAYOUT_DIRECTION_RTL
        paint.shader = LinearGradient(
            if (rtl) track.right else track.left, track.centerY(),
            if (rtl) track.left else track.right, track.centerY(),
            gradientColors, floatArrayOf(0f, 0.2f, 0.4f, 0.6f, 0.8f, 1f), Shader.TileMode.CLAMP
        )
        canvas.drawPath(clip, paint)
        paint.shader = null
        val visualProgress = if (layoutDirection == View.LAYOUT_DIRECTION_RTL) 4 - progress else progress
        val centerX = track.left + (visualProgress + 0.5f) * segmentWidth
        paint.color = Color.WHITE
        canvas.drawCircle(centerX, centerY, 13f * density, paint)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 3f * density
        paint.color = Color.rgb(36, 91, 52)
        canvas.drawCircle(centerX, centerY, 13f * density, paint)
        paint.style = Paint.Style.FILL
        paint.color = Color.rgb(36, 91, 52)
        canvas.drawCircle(centerX, centerY, 3f * density, paint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (!isEnabled) return false
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE, MotionEvent.ACTION_UP -> {
                parent?.requestDisallowInterceptTouchEvent(true)
                val trackWidth = (width - paddingLeft - paddingRight).toFloat()
                if (trackWidth <= 0) return false
                val index = floor((event.x - paddingLeft) / trackWidth * 5).toInt().coerceIn(0, 4)
                progress = if (layoutDirection == View.LAYOUT_DIRECTION_RTL) 4 - index else index
                invalidate()
                if (event.actionMasked == MotionEvent.ACTION_UP) {
                    parent?.requestDisallowInterceptTouchEvent(false)
                    performClick()
                }
                return true
            }
            MotionEvent.ACTION_CANCEL -> {
                parent?.requestDisallowInterceptTouchEvent(false)
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }
}
