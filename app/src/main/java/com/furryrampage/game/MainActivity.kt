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
    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.action) {
            MotionEvent.ACTION_DOWN -> { gameRenderer.touch(event.x / width, event.y / height, false); return true }
            MotionEvent.ACTION_MOVE -> { gameRenderer.touch(event.x / width, event.y / height, false); return true }
            MotionEvent.ACTION_UP -> { gameRenderer.touch(event.x / width, event.y / height, true); return true }
        }
        return true
    }
}
