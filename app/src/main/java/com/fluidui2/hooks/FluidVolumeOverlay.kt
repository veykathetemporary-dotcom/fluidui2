package com.fluidui2.hooks

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.media.AudioManager
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView
import android.util.TypedValue

/**
 * SystemUI-process overlay. Audio changes are delegated to AudioManager; hardware
 * keys continue through Android's own audio policy and stream routing.
 */
object FluidVolumeOverlay {
    private var windowManager: WindowManager? = null
    private var panel: View? = null
    private var timeout: Runnable? = null
    private val main = Handler(Looper.getMainLooper())

    @Synchronized fun show(context: Context): Boolean {
        return try {
            if (Looper.myLooper() != Looper.getMainLooper()) {
                // SystemUI calls showH on its UI handler in supported AOSP builds.
                return false
            }
            val wm = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
            val audio = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
            if (panel == null) {
                panel = buildPanel(context, audio)
                windowManager = wm
                val params = WindowManager.LayoutParams(
                    dp(context, 320), WindowManager.LayoutParams.WRAP_CONTENT,
                    2020, // TYPE_VOLUME_OVERLAY: privileged SystemUI-only window type.
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                        WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                        WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                    android.graphics.PixelFormat.TRANSLUCENT
                ).apply {
                    gravity = Gravity.TOP or Gravity.END
                    x = dp(context, 18)
                    y = dp(context, 110)
                    windowAnimations = android.R.style.Animation_Dialog
                }
                wm.addView(panel, params)
            } else {
                refresh(audio)
            }
            timeout?.let { main.removeCallbacks(it) }
            val close = Runnable { dismiss() }
            timeout = close
            main.postDelayed(close, 3200L)
            true
        } catch (t: Throwable) {
            dismiss()
            android.util.Log.w("FluidUI2", "Could not attach volume overlay", t)
            false
        }
    }

    @Synchronized fun dismiss() {
        timeout?.let { main.removeCallbacks(it) }
        timeout = null
        try { panel?.let { windowManager?.removeView(it) } } catch (_: Throwable) {}
        panel = null
        windowManager = null
    }

    private fun buildPanel(context: Context, audio: AudioManager): View {
        val root = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(context, 20), dp(context, 17), dp(context, 20), dp(context, 16))
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.argb(245, 17, 43, 64), Color.argb(238, 5, 17, 31))
            ).apply {
                cornerRadius = dp(context, 28).toFloat()
                setStroke(dp(context, 1), Color.argb(105, 176, 235, 255))
            }
            elevation = dp(context, 18).toFloat()
        }
        val heading = TextView(context).apply {
            text = "FLUID  ◇  VOLUME"
            setTextColor(Color.rgb(151, 231, 245))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
            letterSpacing = .12f
            setPadding(0, 0, 0, dp(context, 10))
        }
        root.addView(heading)
        addStream(context, root, audio, AudioManager.STREAM_MUSIC, "Media")
        addStream(context, root, audio, AudioManager.STREAM_RING, "Ringtone")
        addStream(context, root, audio, AudioManager.STREAM_ALARM, "Alarm")
        val hint = TextView(context).apply {
            text = "System audio · Samsung fallback remains available"
            setTextColor(Color.argb(175, 226, 242, 250))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 9f)
            setPadding(0, dp(context, 7), 0, 0)
        }
        root.addView(hint)
        return root
    }

    private fun addStream(context: Context, root: LinearLayout, audio: AudioManager, stream: Int, label: String) {
        val row = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, dp(context, 5), 0, dp(context, 5))
        }
        val title = TextView(context).apply {
            text = label
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
        }
        val slider = SeekBar(context).apply {
            max = audio.getStreamMaxVolume(stream).coerceAtLeast(1)
            progress = audio.getStreamVolume(stream).coerceIn(0, max)
            progressTintList = android.content.res.ColorStateList.valueOf(Color.rgb(139, 231, 245))
            thumbTintList = android.content.res.ColorStateList.valueOf(Color.WHITE)
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: SeekBar?, value: Int, fromUser: Boolean) {
                    if (fromUser) audio.setStreamVolume(stream, value, 0)
                }
                override fun onStartTrackingTouch(seekBar: SeekBar?) {}
                override fun onStopTrackingTouch(seekBar: SeekBar?) {}
            })
        }
        row.addView(title)
        row.addView(slider)
        root.addView(row)
    }

    private fun refresh(audio: AudioManager) {
        // Recreate sliders so the values always reflect the system audio controller.
        val ctx = panel?.context ?: return
        val old = panel
        val parent = old.parent as? WindowManager ?: return
        try { parent.removeView(old) } catch (_: Throwable) {}
        panel = buildPanel(ctx, audio)
        val params = WindowManager.LayoutParams(
            dp(ctx, 320), WindowManager.LayoutParams.WRAP_CONTENT, 2020,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            android.graphics.PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.TOP or Gravity.END; x = dp(ctx, 18); y = dp(ctx, 110) }
        parent.addView(panel, params)
        windowManager = parent
    }

    private fun dp(context: Context, value: Int) =
        (value * context.resources.displayMetrics.density + .5f).toInt()
}
