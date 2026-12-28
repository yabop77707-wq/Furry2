package com.furryrampage.game

import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.*

class CityRenderer : GLSurfaceView.Renderer {
    @Volatile private var targetX = 0f
    @Volatile private var targetZ = 4f
    @Volatile private var smashRequested = false
    private var playerX = 0f
    private var playerZ = 4f
    private val buildings = mutableListOf<Building>()
    private val debris = mutableListOf<Debris>()
    @Volatile private var score = 0
    private var wave = 1
    var onScoreChanged: ((Int) -> Unit)? = null
    private var hitFlash = 0f
    private var program = 0
    private var positionHandle = 0
    private var colorHandle = 0
    private var mvpHandle = 0
    private val projection = FloatArray(16)
    private val view = FloatArray(16)
    private val vp = FloatArray(16)
    private val model = FloatArray(16)
    private val mvp = FloatArray(16)
    private lateinit var cube: FloatBuffer
    private lateinit var sphere: FloatBuffer
    private var sphereCount = 0

    data class Building(val x: Float, val z: Float, val h: Float, val tint: FloatArray, var hp: Int = 2) { val alive get() = hp > 0 }
    data class Debris(var x: Float, var y: Float, var z: Float, val vx: Float, val vy: Float, val vz: Float, val size: Float, val tint: FloatArray, var life: Float = 2.8f)

    fun touch(nx: Float, ny: Float, up: Boolean) {
        targetX = (nx.coerceIn(0.05f, 0.95f) - 0.5f) * 17f
        targetZ = (ny.coerceIn(0.05f, 0.95f) - 0.5f) * 17f + 2f
        if (up) smashRequested = true
    }

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES20.glClearColor(0.48f, 0.72f, 0.91f, 1f)
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        GLES20.glEnable(GLES20.GL_CULL_FACE)
        program = createProgram(VERTEX_SHADER, FRAGMENT_SHADER)
        positionHandle = GLES20.glGetAttribLocation(program, "aPosition")
        colorHandle = GLES20.glGetUniformLocation(program, "uColor")
        mvpHandle = GLES20.glGetUniformLocation(program, "uMVP")
        cube = buffer(CUBE)
        val generated = makeSphere(14, 18)
        sphere = buffer(generated.first)
        sphereCount = generated.second
        populateCity()
    }

    private fun populateCity() {
        buildings.clear()
        val colors = arrayOf(
            floatArrayOf(0.94f,0.42f,0.28f,1f), floatArrayOf(0.96f,0.72f,0.25f,1f),
            floatArrayOf(0.36f,0.65f,0.88f,1f), floatArrayOf(0.66f,0.48f,0.82f,1f),
            floatArrayOf(0.38f,0.76f,0.66f,1f), floatArrayOf(0.84f,0.58f,0.40f,1f)
        )
        for (x in -3..3) for (z in -3..3) {
            if (x == 0 && z == 0) continue
            val seed = (x * 17 + z * 29 + wave * 13 + 500).absoluteValue
            val h = 1.7f + (seed % 6) * 0.48f
            val hp = 2 + (wave - 1) / 2
            buildings.add(Building(x * 3.1f, z * 3.1f, h, colors[seed % colors.size], hp))
        }
    }
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        GLES20.glViewport(0, 0, width, height)
        Matrix.perspectiveM(projection, 0, 52f, width.toFloat() / height.coerceAtLeast(1), 0.1f, 100f)
    }

    override fun onDrawFrame(gl: GL10?) {
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)
        playerX += (targetX - playerX) * 0.055f
        playerZ += (targetZ - playerZ) * 0.055f
        if (smashRequested) {
            val hit = buildings.filter { it.alive }.minByOrNull { hypot(it.x-playerX, it.z-playerZ) }
            if (hit != null && hypot(hit.x-playerX, hit.z-playerZ) < 4.8f) {
                hit.hp -= 1
                hitFlash = 0.22f
                if (!hit.alive) {
                    score += 100 * wave
                    onScoreChanged?.invoke(score)
                    repeat(18) {
                        val a = it * 2.399f
                        debris.add(Debris(hit.x, hit.h * (0.25f + (it % 5) * 0.13f), hit.z,
                            cos(a) * (1.2f + (it % 3)), 2.0f + (it % 4) * 0.7f,
                            sin(a) * (1.2f + (it % 4)), 0.18f + (it % 3) * 0.12f,
                            hit.tint.copyOf()))
                    }
                    if (buildings.none { it.alive }) {
                        wave += 1
                        score += 500 * wave
                        onScoreChanged?.invoke(score)
                        populateCity()
                    }
                }
            }
            smashRequested = false
        }
        hitFlash = (hitFlash - 0.016f).coerceAtLeast(0f)
        val iterator = debris.iterator()
        while (iterator.hasNext()) {
            val d = iterator.next()
            d.x += d.vx * 0.016f; d.y += d.vy * 0.016f; d.z += d.vz * 0.016f
            d.y = (d.y - 0.055f).coerceAtLeast(0.08f)
            d.life -= 0.016f
            if (d.life <= 0f) iterator.remove()
        }
        Matrix.setLookAtM(view, 0, playerX + 8.5f, 10.5f, playerZ + 13f, playerX, 0.8f, playerZ, 0f, 1f, 0f)
        Matrix.multiplyMM(vp, 0, projection, 0, view, 0)
        GLES20.glUseProgram(program)
        GLES20.glEnableVertexAttribArray(positionHandle)
        GLES20.glVertexAttribPointer(positionHandle, 3, GLES20.GL_FLOAT, false, 12, cube)
        drawCube(0f, -0.35f, 0f, 24f, 0.45f, 24f, floatArrayOf(0.29f,0.62f,0.34f,1f))
        for (b in buildings) if (b.alive) {
            drawCube(b.x, b.h/2f, b.z, 1.65f, b.h * (if (b.hp == 1 && hitFlash > 0f) 0.82f else 1f), 1.65f, b.tint)
            drawCube(b.x, b.h+0.12f, b.z, 1.72f, 0.18f, 1.72f, floatArrayOf(0.22f,0.25f,0.32f,1f))
            for (floor in 0 until (b.h/0.75f).toInt()) {
                drawCube(b.x, floor*0.75f+0.38f, b.z-0.835f, 0.48f, 0.32f, 0.035f, floatArrayOf(0.95f,0.88f,0.55f,1f))
            }
        }
        // Scattered building fragments continue to fall after a smash.
        GLES20.glVertexAttribPointer(positionHandle, 3, GLES20.GL_FLOAT, false, 12, cube)
        for (d in debris) drawCube(d.x, d.y, d.z, d.size, d.size, d.size, d.tint)
        // Giant original fluffy creature: rounded body, head, ears and paws.
        GLES20.glVertexAttribPointer(positionHandle, 3, GLES20.GL_FLOAT, false, 12, sphere)
        val fur = floatArrayOf(0.98f,0.72f,0.82f,1f)
        drawSphere(playerX, 1.05f, playerZ, 1.25f, 1.05f, 1.05f, floatArrayOf(0.94f,0.63f,0.76f,1f))
        for (i in 0 until 12) {
            val a = i * (2f * PI.toFloat() / 12f)
            drawSphere(playerX + cos(a)*0.92f, 1.12f + sin(a*2f)*0.36f, playerZ + sin(a)*0.86f,
                0.28f, 0.30f, 0.28f, fur)
        }
        drawSphere(playerX, 2.05f, playerZ-0.15f, 0.82f, 0.82f, 0.78f, floatArrayOf(0.98f,0.76f,0.83f,1f))
        drawSphere(playerX-0.57f, 2.72f, playerZ-0.1f, 0.28f, 0.48f, 0.28f, floatArrayOf(0.98f,0.66f,0.76f,1f))
        drawSphere(playerX+0.57f, 2.72f, playerZ-0.1f, 0.28f, 0.48f, 0.28f, floatArrayOf(0.98f,0.66f,0.76f,1f))
        drawSphere(playerX-0.29f, 2.13f, playerZ-0.84f, 0.105f,0.14f,0.08f, floatArrayOf(0.12f,0.10f,0.16f,1f))
        drawSphere(playerX+0.29f, 2.13f, playerZ-0.84f, 0.105f,0.14f,0.08f, floatArrayOf(0.12f,0.10f,0.16f,1f))
        drawSphere(playerX, 1.88f, playerZ-0.9f, 0.13f,0.09f,0.08f, floatArrayOf(0.55f,0.22f,0.34f,1f))
        // Keep the renderer's score available to the HUD through the score callback.
        GLES20.glDisableVertexAttribArray(positionHandle)
    }

    private fun drawCube(x:Float,y:Float,z:Float,sx:Float,sy:Float,sz:Float,c:FloatArray) {
        Matrix.setIdentityM(model,0); Matrix.translateM(model,0,x,y,z); Matrix.scaleM(model,0,sx,sy,sz)
        Matrix.multiplyMM(mvp,0,vp,0,model,0)
        GLES20.glUniformMatrix4fv(mvpHandle,1,false,mvp,0); GLES20.glUniform4fv(colorHandle,1,c,0)
        GLES20.glVertexAttribPointer(positionHandle,3,GLES20.GL_FLOAT,false,12,cube)
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES,0,36)
    }
    private fun drawSphere(x:Float,y:Float,z:Float,sx:Float,sy:Float,sz:Float,c:FloatArray) {
        Matrix.setIdentityM(model,0); Matrix.translateM(model,0,x,y,z); Matrix.scaleM(model,0,sx,sy,sz)
        Matrix.multiplyMM(mvp,0,vp,0,model,0)
        GLES20.glUniformMatrix4fv(mvpHandle,1,false,mvp,0); GLES20.glUniform4fv(colorHandle,1,c,0)
        GLES20.glVertexAttribPointer(positionHandle,3,GLES20.GL_FLOAT,false,12,sphere)
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES,0,sphereCount)
    }
    private fun buffer(data:FloatArray):FloatBuffer = ByteBuffer.allocateDirect(data.size*4).order(ByteOrder.nativeOrder()).asFloatBuffer().apply { put(data); position(0) }
    private fun makeSphere(lat:Int, lon:Int):Pair<FloatArray,Int> {
        val out=ArrayList<Float>()
        fun point(a:Int,b:Int):FloatArray {
            val theta=PI*a/lat; val phi=2.0*PI*b/lon
            return floatArrayOf((sin(theta)*cos(phi)).toFloat(),cos(theta).toFloat(),(sin(theta)*sin(phi)).toFloat())
        }
        for (i in 0 until lat) for (j in 0 until lon) {
            val p1=point(i,j); val p2=point(i+1,j); val p3=point(i,j+1); val p4=point(i+1,j+1)
            for (p in arrayOf(p1,p2,p3,p3,p2,p4)) { out.add(p[0]);out.add(p[1]);out.add(p[2]) }
        }
        return Pair(out.toFloatArray(),out.size/3)
    }
    private fun createProgram(v:String,f:String):Int {
        fun shader(type:Int,src:String):Int { val s=GLES20.glCreateShader(type); GLES20.glShaderSource(s,src); GLES20.glCompileShader(s); return s }
        val p=GLES20.glCreateProgram(); GLES20.glAttachShader(p,shader(GLES20.GL_VERTEX_SHADER,v)); GLES20.glAttachShader(p,shader(GLES20.GL_FRAGMENT_SHADER,f)); GLES20.glLinkProgram(p); return p
    }
    companion object {
        private const val VERTEX_SHADER="attribute vec4 aPosition; uniform mat4 uMVP; void main(){ gl_Position=uMVP*aPosition; }"
        private const val FRAGMENT_SHADER="precision mediump float; uniform vec4 uColor; void main(){ gl_FragColor=uColor; }"
        private val CUBE=floatArrayOf(
            -0.5f,-0.5f,0.5f, 0.5f,-0.5f,0.5f, 0.5f,0.5f,0.5f, -0.5f,-0.5f,0.5f, 0.5f,0.5f,0.5f, -0.5f,0.5f,0.5f,
            0.5f,-0.5f,-0.5f, -0.5f,-0.5f,-0.5f, -0.5f,0.5f,-0.5f, 0.5f,-0.5f,-0.5f, -0.5f,0.5f,-0.5f, 0.5f,0.5f,-0.5f,
            -0.5f,-0.5f,-0.5f, -0.5f,-0.5f,0.5f, -0.5f,0.5f,0.5f, -0.5f,-0.5f,-0.5f, -0.5f,0.5f,0.5f, -0.5f,0.5f,-0.5f,
            0.5f,-0.5f,0.5f, 0.5f,-0.5f,-0.5f, 0.5f,0.5f,-0.5f, 0.5f,-0.5f,0.5f, 0.5f,0.5f,-0.5f, 0.5f,0.5f,0.5f,
            -0.5f,0.5f,0.5f, 0.5f,0.5f,0.5f, 0.5f,0.5f,-0.5f, -0.5f,0.5f,0.5f, 0.5f,0.5f,-0.5f, -0.5f,0.5f,-0.5f,
            -0.5f,-0.5f,-0.5f, 0.5f,-0.5f,-0.5f, 0.5f,-0.5f,0.5f, -0.5f,-0.5f,-0.5f, 0.5f,-0.5f,0.5f, -0.5f,-0.5f,0.5f
        )
    }
}
