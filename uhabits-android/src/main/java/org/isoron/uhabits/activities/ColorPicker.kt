package org.isoron.uhabits.activities

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.view.MotionEvent
import android.view.View
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView
import androidx.preference.PreferenceManager
import org.isoron.uhabits.utils.StyledResources

private class Spectrum(context: Context, val pick: (Int) -> Unit) : View(context) {
    private val paint = Paint()
    private val hues = IntArray(7) { Color.HSVToColor(floatArrayOf(it * 60f, 1f, 1f)) }

    override fun onDraw(canvas: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        paint.shader = LinearGradient(0f, 0f, w, 0f, hues, null, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, w, h, paint)
        paint.shader = LinearGradient(0f, 0f, 0f, h, intArrayOf(-1, 0x00FFFFFF, 0x00000000, Color.BLACK), null, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, w, h, paint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        parent.requestDisallowInterceptTouchEvent(true)
        val hue = (event.x / width).coerceIn(0f, 1f) * 360f
        val y = (event.y / height).coerceIn(0f, 1f)
        pick(Color.HSVToColor(floatArrayOf(hue, minOf(1f, y * 2), minOf(1f, (1 - y) * 2))))
        return true
    }
}

private fun slider(context: Context, top: Int, change: (Int) -> Unit) = SeekBar(context).apply {
    max = top
    setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
        override fun onProgressChanged(bar: SeekBar, value: Int, fromUser: Boolean) {
            if (fromUser) change(value)
        }
        override fun onStartTrackingTouch(bar: SeekBar) {}
        override fun onStopTrackingTouch(bar: SeekBar) {}
    })
}

fun showColorGrid(base: Context, onPick: (Int) -> Unit) {
    val context = darkContext(base)
    val prefs = PreferenceManager.getDefaultSharedPreferences(base)
    val palette = StyledResources(base).getPalette()
    val width = minOf(context.px(300), base.resources.displayMetrics.widthPixels - context.px(100))
    var rgb = Color.WHITE
    var opacity = 100
    // Opacity fades the colour towards the black background.
    fun result() = Color.rgb(Color.red(rgb) * opacity / 100, Color.green(rgb) * opacity / 100, Color.blue(rgb) * opacity / 100)
    val preview = TextView(context).apply { gravity = android.view.Gravity.CENTER }
    val channels = mutableListOf<SeekBar>()
    fun refresh() {
        preview.setBackgroundColor(result())
        preview.text = "#%06X  %d%%".format(result() and 0xFFFFFF, opacity)
        preview.setTextColor(if (Color.luminance(result()) > 0.4f) Color.BLACK else Color.WHITE)
    }
    fun choose(color: Int) {
        rgb = color
        channels.forEachIndexed { i, bar -> bar.progress = (color shr (16 - 8 * i)) and 255 }
        refresh()
    }
    fun swatch(color: Int, size: Int) = View(context).apply {
        setBackgroundColor(color)
        layoutParams = LinearLayout.LayoutParams(size, size)
        setOnClickListener { choose(color) }
    }
    val grid = GridLayout(context).apply {
        columnCount = 12
        (28 until palette.size).forEach { addView(swatch(palette[it], width / 12), GridLayout.LayoutParams().apply {
            this.width = width / 12
            height = width / 12
        }) }
    }
    val spectrum = Spectrum(context) { choose(it) }
    val sliders = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        listOf("Red", "Green", "Blue").forEachIndexed { i, name ->
            addView(TextView(context).apply { text = name })
            val bar = slider(context, 255) {
                val shift = 16 - 8 * i
                rgb = (rgb and (255 shl shift).inv()) or (it shl shift)
                refresh()
            }
            channels.add(bar)
            addView(bar, LinearLayout.LayoutParams(width, -2))
        }
    }
    val pages = listOf<View>(grid, spectrum, sliders)
    fun open(index: Int) = pages.forEachIndexed { i, v -> v.visibility = if (i == index) View.VISIBLE else View.GONE }
    val tabs = LinearLayout(context).apply {
        listOf("Grid", "Spectrum", "Slider").forEachIndexed { i, name ->
            addView(pill(context, name) { open(i) }, LinearLayout.LayoutParams(-2, -2).apply { rightMargin = context.px(6) })
        }
    }
    val saved = LinearLayout(context)
    fun savedColors() = prefs.getString("pref_saved_colors", "")!!.split(",").mapNotNull { it.toIntOrNull() }
    fun showSaved() {
        saved.removeAllViews()
        savedColors().forEach { saved.addView(swatch(it, width / 9)) }
        saved.addView(pill(context, "+") {
            val list = (listOf(result()) + savedColors()).distinct().take(6)
            prefs.edit().putString("pref_saved_colors", list.joinToString(",")).apply()
            showSaved()
        })
    }
    val content = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        addView(tabs)
        addView(grid)
        addView(spectrum, LinearLayout.LayoutParams(width, width * 3 / 4))
        addView(sliders)
        addView(TextView(context).apply { text = "Opacity" })
        addView(slider(context, 100) { opacity = it; refresh() }.apply { progress = 100 }, LinearLayout.LayoutParams(width, -2))
        addView(preview, LinearLayout.LayoutParams(width, context.px(36)))
        addView(saved)
    }
    open(0)
    choose(rgb)
    showSaved()
    popup(base, "Colors", android.widget.ScrollView(context).apply { addView(content) }, listOf(
        "Cancel" to {},
        "Done" to {
            val index = palette.indexOf(result())
            onPick(if (index >= 0) index else 0x1000000 + (result() and 0xFFFFFF))
        }
    ))
}
