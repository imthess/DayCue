package com.daycue.app.activities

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
import android.app.Activity
import android.app.Dialog
import android.graphics.Bitmap
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.widget.FrameLayout
import android.widget.ImageView
import androidx.preference.PreferenceManager
import com.daycue.app.utils.StyledResources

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

private class Grid(context: Context, val colors: IntArray, val pick: (Int) -> Unit) : View(context) {
    var selected = -1
    private val paint = Paint()

    override fun onDraw(canvas: Canvas) {
        val w = width / 12f
        val h = height / 10f
        paint.style = Paint.Style.FILL
        colors.forEachIndexed { i, c ->
            paint.color = c
            canvas.drawRect(i % 12 * w, i / 12 * h, (i % 12 + 1) * w + 1, (i / 12 + 1) * h + 1, paint)
        }
        val i = colors.indexOf(selected)
        if (i < 0) return
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = context.px(3).toFloat()
        paint.color = if (i == 0) Color.GRAY else Color.WHITE
        canvas.drawRect(i % 12 * w, i / 12 * h, (i % 12 + 1) * w, (i / 12 + 1) * h, paint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        parent.requestDisallowInterceptTouchEvent(true)
        val c = (event.x * 12 / width).toInt().coerceIn(0, 11)
        val r = (event.y * 10 / height).toInt().coerceIn(0, 9)
        pick(colors[r * 12 + c])
        return true
    }
}

/** Eyedropper: tap anywhere on a snapshot of the screen underneath. */
private fun eyedrop(base: Context, pick: (Int) -> Unit) {
    val view = (base as? Activity)?.window?.decorView ?: return
    val shot = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
    view.draw(Canvas(shot))
    val dialog = Dialog(base, android.R.style.Theme_Black_NoTitleBar_Fullscreen)
    dialog.setContentView(ImageView(base).apply {
        setImageBitmap(shot)
        scaleType = ImageView.ScaleType.FIT_XY
        setOnTouchListener { v, e ->
            if (e.action == MotionEvent.ACTION_UP) {
                val x = (e.x * shot.width / v.width).toInt().coerceIn(0, shot.width - 1)
                val y = (e.y * shot.height / v.height).toInt().coerceIn(0, shot.height - 1)
                pick(shot.getPixel(x, y) or Color.BLACK)
                dialog.dismiss()
            }
            true
        }
    })
    dialog.show()
}

fun showColorGrid(base: Context, onPick: (Int) -> Unit) {
    val context = darkContext(base)
    val dark = base.isDark()
    val ink = if (dark) Color.WHITE else Color.BLACK
    val soft = if (dark) 0xFF48484A.toInt() else 0xFFE5E5EA.toInt()
    val prefs = PreferenceManager.getDefaultSharedPreferences(base)
    val palette = StyledResources(base).getPalette()
    val width = minOf(context.px(320), base.resources.displayMetrics.widthPixels - context.px(72))
    fun box(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = context.px(radius).toFloat()
    }
    fun label(value: String, size: Float) = TextView(context).apply {
        text = value
        textSize = size
        setTextColor(ink)
        gravity = Gravity.CENTER
    }
    var rgb = Color.WHITE
    var opacity = 100
    var changed = false
    fun result() = Color.rgb(Color.red(rgb) * opacity / 100, Color.green(rgb) * opacity / 100, Color.blue(rgb) * opacity / 100)
    val preview = View(context)
    val percent = label("100%", 15f).apply { background = box(Color.BLACK, 8); setTextColor(Color.WHITE) }
    val track = box(Color.BLACK, 18).apply { orientation = GradientDrawable.Orientation.LEFT_RIGHT }
    val channels = mutableListOf<SeekBar>()
    var grid: Grid? = null
    val tracks = List(3) { box(Color.BLACK, 16).apply { orientation = GradientDrawable.Orientation.LEFT_RIGHT } }
    val values = List(3) { label("255", 14f).apply { background = box(soft, 8) } }
    fun refresh() {
        preview.background = box(result(), 10)
        percent.text = "$opacity%"
        track.colors = intArrayOf(Color.BLACK, rgb)
        tracks.forEachIndexed { i, t ->
            val mask = 255 shl (16 - 8 * i)
            t.colors = intArrayOf(rgb and mask.inv(), rgb or mask)
            values[i].text = ((rgb shr (16 - 8 * i)) and 255).toString()
        }
        grid?.selected = rgb
        grid?.invalidate()
    }
    fun choose(color: Int, user: Boolean = true) {
        rgb = color
        if (user) changed = true
        channels.forEachIndexed { i, bar -> bar.progress = (color shr (16 - 8 * i)) and 255 }
        refresh()
    }
    grid = Grid(context, palette.copyOfRange(28, palette.size)) { choose(it) }
    val spectrum = Spectrum(context) { choose(it) }
    val sliders = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        listOf("RED", "GREEN", "BLUE").forEachIndexed { i, name ->
            addView(label(name, 12f).apply { gravity = Gravity.START }, LinearLayout.LayoutParams(width, -2).apply { topMargin = context.px(8) })
            val bar = slider(context, 255) {
                val shift = 16 - 8 * i
                rgb = (rgb and (255 shl shift).inv()) or (it shl shift)
                changed = true
                refresh()
            }
            bar.background = tracks[i]
            bar.progressDrawable = ColorDrawable(0)
            bar.thumb = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setSize(context.px(28), context.px(28))
                setStroke(context.px(3), Color.WHITE)
            }
            bar.splitTrack = false
            channels.add(bar)
            addView(LinearLayout(context).apply {
                gravity = Gravity.CENTER_VERTICAL
                addView(bar, LinearLayout.LayoutParams(0, context.px(32), 1f))
                addView(values[i], LinearLayout.LayoutParams(context.px(52), context.px(32)).apply { leftMargin = context.px(10) })
            }, LinearLayout.LayoutParams(width, -2).apply { topMargin = context.px(4) })
        }
    }
    val pages = listOf<View>(grid!!, spectrum, sliders)
    val tabs = LinearLayout(context).apply {
        background = box(if (dark) 0xFF2C2C2E.toInt() else 0xFFF2F2F7.toInt(), 10)
        setPadding(context.px(2), context.px(2), context.px(2), context.px(2))
    }
    fun open(index: Int) {
        pages.forEachIndexed { i, v -> v.visibility = if (i == index) View.VISIBLE else View.GONE }
        for (i in 0 until tabs.childCount) tabs.getChildAt(i).background = if (i == index) box(soft, 8) else null
    }
    listOf("Grid", "Spectrum", "Slider").forEachIndexed { i, name ->
        tabs.addView(label(name, 15f).apply { setOnClickListener { open(i) } }, LinearLayout.LayoutParams(0, context.px(36), 1f))
    }
    val rows = GridLayout(context).apply { columnCount = 5 }
    val dot = (width - context.px(96)) / 5
    fun savedColors() = prefs.getString("pref_swatches", "-1,-1,-1085284,-11788109,-2504193,-21760,-29308,-48108,-40110")!!
        .split(",").mapNotNull { it.toIntOrNull() }
    fun showSaved() {
        rows.removeAllViews()
        fun add(view: View) = rows.addView(view, GridLayout.LayoutParams().apply {
            this.width = dot - context.px(10)
            height = dot - context.px(10)
            setMargins(context.px(5), context.px(5), context.px(5), context.px(5))
        })
        savedColors().take(9).forEach { c -> add(View(context).apply { background = box(c, 40); setOnClickListener { choose(c) } }) }
        add(label("+", 20f).apply {
            background = box(soft, 40)
            setOnClickListener {
                prefs.edit().putString("pref_swatches", (listOf(result()) + savedColors()).distinct().take(9).joinToString(",")).apply()
                showSaved()
            }
        })
    }
    val dialog = Dialog(context)
    val header = FrameLayout(context).apply {
        addView(label("\u2316", 24f).apply {
            contentDescription = "Eyedropper"
            setOnClickListener { eyedrop(base) { choose(it) } }
        }, FrameLayout.LayoutParams(context.px(40), context.px(40), Gravity.START))
        addView(label("Colors", 18f), FrameLayout.LayoutParams(-1, context.px(40)))
    }
    val card = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        background = box(if (dark) 0xFF373737.toInt() else Color.WHITE, 18)
        setPadding(context.px(16), context.px(10), context.px(16), context.px(16))
        fun gap(height: Int = -2, w: Int = width) = LinearLayout.LayoutParams(w, height).apply { topMargin = context.px(12) }
        addView(header, LinearLayout.LayoutParams(width, -2))
        addView(tabs, gap())
        addView(grid, gap(width * 10 / 12))
        addView(spectrum, gap(width * 10 / 12))
        addView(sliders, gap())
        addView(label("OPACITY", 12f).apply { gravity = Gravity.START }, gap())
        addView(LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            addView(slider(context, 100) { opacity = it; changed = true; refresh() }.apply {
                progress = 100
                background = track
                progressDrawable = ColorDrawable(0)
                thumb = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setSize(context.px(30), context.px(30))
                    setStroke(context.px(3), Color.WHITE)
                }
                splitTrack = false
            }, LinearLayout.LayoutParams(0, context.px(36), 1f))
            addView(percent, LinearLayout.LayoutParams(context.px(68), context.px(36)).apply { leftMargin = context.px(10) })
        }, gap())
        addView(LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            addView(preview, LinearLayout.LayoutParams(context.px(80), context.px(80)).apply { rightMargin = context.px(12) })
            addView(rows)
        }, gap())
    }
    dialog.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE)
    dialog.setContentView(android.widget.ScrollView(context).apply { addView(card) })
    dialog.window?.setBackgroundDrawable(ColorDrawable(0))
    card.addView(LinearLayout(context).apply {
        gravity = Gravity.END
        addView(pill(context, "Cancel") { dialog.dismiss() })
        addView(pill(context, "OK") {
            if (changed) {
                val index = palette.indexOf(result())
                onPick(if (index >= 0) index else 0x1000000 + (result() and 0xFFFFFF))
            }
            dialog.dismiss()
        }, LinearLayout.LayoutParams(-2, -2).apply { leftMargin = context.px(8) })
    }, LinearLayout.LayoutParams(width, -2).apply { topMargin = context.px(14) })
    open(0)
    choose(rgb, false)
    showSaved()
    dialog.show()
    addCross(dialog)
}
