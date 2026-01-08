package com.yourname.harihassan.ui.components

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.CornerPathEffect
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Shader
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import com.yourname.harihassan.R

class SimpleLineChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val linePaint = Paint().apply {
        color = Color.parseColor("#FF7A00") // Orange
        style = Paint.Style.STROKE
        strokeWidth = 8f
        isAntiAlias = true
        pathEffect = CornerPathEffect(50f) // Soften corners
        strokeCap = Paint.Cap.ROUND
    }

    private val fillPaint = Paint().apply {
        style = Paint.Style.FILL
        isAntiAlias = true
    }

    // Normalized data points (0.0 to 1.0)
    private var dataPoints = listOf(
        0.3f, 0.4f, 0.35f, 0.5f, 0.6f, 0.55f, 0.65f, 0.7f, 0.68f, 0.8f
    )

    fun setData(points: List<Float>) {
        if (points.isNotEmpty()) {
            this.dataPoints = points
            invalidate() // Trigger redraw
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        if (width == 0 || height == 0) return

        val path = Path()
        val fillPath = Path()
        
        val stepX = width.toFloat() / (dataPoints.size - 1)
        val availableHeight = height.toFloat() * 0.8f // Keep some padding
        val bottomY = height.toFloat()

        // Start path
        path.moveTo(0f, bottomY - (dataPoints[0] * availableHeight))
        fillPath.moveTo(0f, bottomY)
        fillPath.lineTo(0f, bottomY - (dataPoints[0] * availableHeight))

        for (i in 1 until dataPoints.size) {
            val x = i * stepX
            val y = bottomY - (dataPoints[i] * availableHeight)
            path.lineTo(x, y)
            fillPath.lineTo(x, y)
        }

        // Finish fill path
        fillPath.lineTo(width.toFloat(), bottomY)
        fillPath.close()

        // Draw fill gradient
        val gradient = LinearGradient(
            0f, 0f, 0f, height.toFloat(),
            Color.parseColor("#33FF7A00"), // Transparent Orange
            Color.TRANSPARENT,
            Shader.TileMode.CLAMP
        )
        fillPaint.shader = gradient
        canvas.drawPath(fillPath, fillPaint)

        // Draw line
        canvas.drawPath(path, linePaint)
        
        // Draw points (optional, maybe just the last one or none)
        val lastX = width.toFloat()
        val lastY = bottomY - (dataPoints.last() * availableHeight)
        val dotPaint = Paint().apply {
            color = Color.parseColor("#FF7A00")
            style = Paint.Style.FILL
            isAntiAlias = true
        }
        canvas.drawCircle(lastX, lastY, 12f, dotPaint)
    }
}
