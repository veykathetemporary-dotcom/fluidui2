package com.fluidui2.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Color
import android.view.Choreographer
import android.view.View
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Lightweight pseudo-3D plasma snow. Depth controls perspective scale and speed;
 * a sinusoidal radial deformation gives each flake a subtle plasma-like silhouette.
 */
class PlasmaSnowView(context: Context) : View(context), Choreographer.FrameCallback {
    private data class Flake(
        var x: Float, var y: Float, var z: Float, var vx: Float, var vy: Float,
        var phase: Float, var rotation: Float, var spin: Float, var life: Float
    )
    private val flakes = MutableList(34) { createFlake(true) }
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var previous = 0L
    private var intensity = .7f

    fun setIntensity(value: Float) { intensity = value.coerceIn(0f, 1f); invalidate() }
    private var running = false

    private fun createFlake(randomY: Boolean): Flake = Flake(
        Random.nextFloat(), if (randomY) Random.nextFloat() else -.08f,
        .25f + Random.nextFloat() * .75f,
        (Random.nextFloat() - .5f) * .035f, .035f + Random.nextFloat() * .075f,
        Random.nextFloat() * 6.28f, Random.nextFloat() * 6.28f,
        (Random.nextFloat() - .5f) * 1.8f, 0f
    )

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        running = true
        Choreographer.getInstance().postFrameCallback(this)
    }

    override fun onDetachedFromWindow() {
        running = false
        Choreographer.getInstance().removeFrameCallback(this)
        super.onDetachedFromWindow()
    }

    override fun doFrame(frameTimeNanos: Long) {
        if (!running) return
        val dt = if (previous == 0L) 1f / 60f else ((frameTimeNanos - previous) / 1e9f).coerceIn(0f, .04f)
        previous = frameTimeNanos
        flakes.forEach { f ->
            f.phase += dt * (1.4f + f.z)
            f.rotation += f.spin * dt
            f.vy += .012f * dt // gentle gravity
            f.x += f.vx * dt
            f.y += f.vy * dt * (0.65f + f.z)
            f.life += dt
            if (f.y > 1.1f || f.x < -.1f || f.x > 1.1f || f.life > 22f) {
                val replacement = createFlake(false)
                f.x = replacement.x; f.y = replacement.y; f.z = replacement.z
                f.vx = replacement.vx; f.vy = replacement.vy; f.phase = replacement.phase
                f.rotation = replacement.rotation; f.spin = replacement.spin; f.life = 0f
            }
        }
        invalidate()
        Choreographer.getInstance().postFrameCallback(this)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        flakes.forEach { f ->
            val depthScale = .45f + f.z * .9f
            val radius = (2.1f + f.z * 3.2f) * resources.displayMetrics.density
            val cx = f.x * w
            val cy = f.y * h
            val alpha = ((90 + f.z * 150) * intensity).toInt().coerceIn(0, 235)
            paint.color = Color.argb(alpha, 177, 239, 255)
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = (0.7f + f.z) * resources.displayMetrics.density
            canvas.save()
            canvas.translate(cx, cy)
            canvas.rotate(f.rotation * 57.2958f)
            val path = Path()
            for (i in 0 until 6) {
                val a = i * (Math.PI / 3.0).toFloat()
                val deformation = 1f + .18f * sin(f.phase + i * 1.7f)
                val r = radius * depthScale * deformation
                val px = cos(a) * r
                val py = sin(a) * r
                if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
                val branch = Path().apply {
                    moveTo(0f, 0f); lineTo(px, py)
                    val bx = cos(a) * r * .55f
                    val by = sin(a) * r * .55f
                    lineTo(bx + cos(a + .7f) * r * .22f, by + sin(a + .7f) * r * .22f)
                    moveTo(bx, by)
                    lineTo(bx + cos(a - .7f) * r * .22f, by + sin(a - .7f) * r * .22f)
                }
                canvas.drawPath(branch, paint)
            }
            path.close()
            paint.style = Paint.Style.FILL
            paint.color = Color.argb(alpha / 3, 125, 218, 255)
            canvas.drawCircle(0f, 0f, radius * .3f, paint)
            canvas.restore()
        }
    }
}
