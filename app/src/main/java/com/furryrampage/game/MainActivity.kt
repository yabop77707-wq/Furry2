package com.furryrampage.game

import android.app.Activity
import android.opengl.GLSurfaceView
import android.os.Bundle
import android.view.Gravity
import android.view.MotionEvent
import android.widget.FrameLayout
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var game: GameSurface
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        game = GameSurface(this)
        val root = FrameLayout(this)
        root.addView(game)
        val score = TextView(this).apply {
            text = "SCORE  000000"
            textSize = 18f
            setTextColor(0xFFFFFFFF.toInt())
            setPadding(22, 16, 22, 16)
            setBackgroundColor(0x990D1728.toInt())
        }
        game.setScoreListener { value -> runOnUiThread { score.text = "SCORE  " + value.toString().padStart(6, '0') } }
        root.addView(score, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT,
            Gravity.TOP or Gravity.START
        ))
        val help = TextView(this).apply {
            text = "FURRY RAMPAGE   •   DRAG: MOVE   •   TAP: SMASH"
            textSize = 14f
            setTextColor(0xFFFFFFFF.toInt())
            setPadding(22, 16, 22, 16)
            setBackgroundColor(0x990D1728.toInt())
        }
        root.addView(help, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT,
            Gravity.TOP or Gravity.CENTER_HORIZONTAL
        ))
        setContentView(root)
    }
    override fun onPause() { super.onPause(); game.onPause() }
    override fun onResume() { super.onResume(); game.onResume() }
}

private class GameSurface : GLSurfaceView {
    private val gameRenderer: CityRenderer
    constructor(context: android.content.Context) : super(context) {
        setEGLContextClientVersion(2)
        gameRenderer = CityRenderer()
        setRenderer(gameRenderer)
        renderMode = RENDERMODE_CONTINUOUSLY
    }
    fun setScoreListener(listener: (Int) -> Unit) { gameRenderer.onScoreChanged = listener }
    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.action) {
            MotionEvent.ACTION_DOWN -> { gameRenderer.touch(event.x / width, event.y / height, false); return true }
            MotionEvent.ACTION_MOVE -> { gameRenderer.touch(event.x / width, event.y / height, false); return true }
            MotionEvent.ACTION_UP -> { gameRenderer.touch(event.x / width, event.y / height, true); return true }
        }
        return true
    }
}
