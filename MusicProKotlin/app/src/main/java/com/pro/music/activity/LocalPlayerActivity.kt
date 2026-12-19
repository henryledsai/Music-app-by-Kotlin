package com.pro.music.activity

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.media.MediaPlayer
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.OpenableColumns
import android.view.Gravity
import android.view.ViewGroup
import android.widget.*
import com.pro.music.R

/** No account, network or storage permission needed. The document picker grants access to selected tracks. */
class LocalPlayerActivity : Activity() {
    private val tracks = mutableListOf<Pair<String, Uri>>()
    private val handler = Handler(Looper.getMainLooper())
    private var current = 0
    private var player: MediaPlayer? = null
    private lateinit var status: TextView
    private lateinit var play: Button
    private lateinit var seek: SeekBar
    private lateinit var list: ListView

    private val tick = object : Runnable {
        override fun run() {
            player?.let { if (!seek.isPressed) seek.progress = it.currentPosition }
            handler.postDelayed(this, 500)
        }
    }

    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        val dp = resources.displayMetrics.density
        val pad = (22 * dp).toInt()
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad, pad, pad)
            setBackgroundColor(Color.rgb(249,248,243))
        }
        setContentView(layout)
        fun label(value: String, size: Float) = TextView(this).apply {
            text = value
            setTextColor(Color.rgb(24,49,51))
            textSize = size
            setPadding(0, pad / 2, 0, pad / 2)
            layout.addView(this)
        }
        label("H Music   /   Offline", 24f)
        status = label("Choose a track to begin", 17f)
        seek = SeekBar(this)
        layout.addView(seek)
        seek.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onStartTrackingTouch(bar: SeekBar) {}
            override fun onProgressChanged(bar: SeekBar, n: Int, byUser: Boolean) {}
            override fun onStopTrackingTouch(bar: SeekBar) { player?.seekTo(bar.progress) }
        })
        val row = LinearLayout(this).apply { gravity = Gravity.CENTER }
        layout.addView(row)
        fun control(title: String, action: () -> Unit) = Button(this).apply {
            text = title
            isAllCaps = false
            setOnClickListener { action() }
            row.addView(this, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        }
        control("Prev") { startTrack(current - 1) }
        play = control("Play") {
            val p = player
            when {
                p == null -> startTrack(current)
                p.isPlaying -> pauseTrack()
                else -> { p.start(); play.text = "Pause" }
            }
        }
        control("Next") { startTrack(current + 1) }
        layout.addView(Button(this).apply {
            text = "Add audio from device"
            setOnClickListener {
                startActivityForResult(Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                    addCategory(Intent.CATEGORY_OPENABLE)
                    type = "audio/*"
                    putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
                }, 90)
            }
        })
        list = ListView(this)
        layout.addView(list, LinearLayout.LayoutParams(-1, 0, 1f))
        val ids = listOf(R.raw.pulse0, R.raw.pulse1, R.raw.pulse2)
        listOf("First light", "Warm glass", "Last train").forEachIndexed { i, title ->
            tracks.add(title to Uri.parse("android.resource://$packageName/${ids[i]}"))
        }
        state?.getStringArrayList("library")?.forEach { addFile(Uri.parse(it)) }
        current = (state?.getInt("index") ?: 0).coerceIn(tracks.indices)
        list.setOnItemClickListener { _, _, index, _ -> startTrack(index) }
        refresh()
        handler.post(tick)
    }

    private fun refresh() {
        list.adapter = object : ArrayAdapter<String>(this, android.R.layout.simple_list_item_1, tracks.map { it.first }) {
            override fun getView(index: Int, view: android.view.View?, parent: ViewGroup): android.view.View =
                (super.getView(index, view, parent) as TextView).apply { setTextColor(Color.rgb(24,49,51)) }
        }
    }

    private fun addFile(uri: Uri) {
        if (uri.scheme != "content" || tracks.any { it.second == uri }) return
        val title = runCatching {
            contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { if (it.moveToFirst()) it.getString(0) else null }
        }.getOrNull()
        tracks.add((title ?: "Local track ${tracks.size + 1}") to uri)
    }

    override fun onActivityResult(code: Int, result: Int, data: Intent?) {
        super.onActivityResult(code, result, data)
        if (code != 90 || result != RESULT_OK || data == null) return
        val start = tracks.size
        data.data?.let { addFile(it) }
        data.clipData?.let { clip -> for (i in 0 until clip.itemCount) addFile(clip.getItemAt(i).uri) }
        refresh()
        if (start < tracks.size) startTrack(start)
    }

    private fun startTrack(index: Int) {
        current = ((index % tracks.size) + tracks.size) % tracks.size
        player?.release()
        player = null
        play.text = "Play"
        seek.progress = 0
        val (title, uri) = tracks[current]
        status.text = title
        val p = runCatching { MediaPlayer.create(this, uri) }.getOrNull()
        if (p == null) { status.text = "Cannot open $title"; return }
        player = p
        seek.max = p.duration
        p.setOnErrorListener { _, _, _ ->
            p.release()
            player = null
            play.text = "Play"
            status.text = "Cannot play $title"
            true
        }
        p.setOnCompletionListener { startTrack(current + 1) }
        p.start()
        play.text = "Pause"
    }

    private fun pauseTrack() {
        player?.takeIf { it.isPlaying }?.pause()
        play.text = "Play"
    }

    override fun onSaveInstanceState(out: Bundle) {
        out.putStringArrayList("library", ArrayList(tracks.drop(3).map { it.second.toString() }))
        out.putInt("index", current)
        super.onSaveInstanceState(out)
    }

    override fun onStop() { pauseTrack(); super.onStop() }
    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        player?.release()
        player = null
        super.onDestroy()
    }
}
