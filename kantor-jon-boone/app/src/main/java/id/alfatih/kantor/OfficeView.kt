package id.alfatih.kantor

import android.content.Context
import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import java.nio.ByteBuffer
import java.nio.ByteOrder
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.sin

class OfficeView(context: Context) : GLSurfaceView(context) {
    init { setEGLContextClientVersion(2); setRenderer(OfficeScene()); renderMode = RENDERMODE_CONTINUOUSLY }
}
private class OfficeScene : GLSurfaceView.Renderer {
    private val vs="attribute vec3 aPos; uniform mat4 uMvp; void main(){gl_Position=uMvp*vec4(aPos,1.0);}"
    private val fs="precision mediump float; uniform vec4 uColor; void main(){gl_FragColor=uColor;}"
    private val vertices=floatArrayOf(
        -1f,-1f,1f, 1f,-1f,1f, 1f,1f,1f, -1f,-1f,1f, 1f,1f,1f, -1f,1f,1f,
        1f,-1f,-1f,-1f,-1f,-1f,-1f,1f,-1f, 1f,-1f,-1f,-1f,1f,-1f,1f,1f,-1f,
        -1f,-1f,-1f,-1f,-1f,1f,-1f,1f,1f,-1f,-1f,-1f,-1f,1f,1f,-1f,1f,-1f,
        1f,-1f,1f,1f,-1f,-1f,1f,1f,-1f,1f,-1f,1f,1f,1f,-1f,1f,1f,1f,
        -1f,1f,1f,1f,1f,1f,1f,1f,-1f,-1f,1f,1f,1f,1f,-1f,-1f,1f,-1f,
        -1f,-1f,-1f,1f,-1f,-1f,1f,-1f,1f,-1f,-1f,-1f,1f,-1f,1f,-1f,-1f,1f
    )
    private val buf=ByteBuffer.allocateDirect(vertices.size*4).order(ByteOrder.nativeOrder()).asFloatBuffer().apply{put(vertices);position(0)}
    private val proj=FloatArray(16);private val camera=FloatArray(16);private val model=FloatArray(16)
    private val intermediate=FloatArray(16);private val mvp=FloatArray(16)
    private var program=0;private var pos=0;private var matrix=0;private var color=0
    private var phase=0f
    override fun onSurfaceCreated(gl:GL10?,config:EGLConfig?) {
        GLES20.glClearColor(.025f,.045f,.085f,1f)
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        fun compile(type:Int,source:String):Int {
            val s=GLES20.glCreateShader(type);GLES20.glShaderSource(s,source);GLES20.glCompileShader(s);return s
        }
        program=GLES20.glCreateProgram()
        GLES20.glAttachShader(program,compile(GLES20.GL_VERTEX_SHADER,vs))
        GLES20.glAttachShader(program,compile(GLES20.GL_FRAGMENT_SHADER,fs))
        GLES20.glLinkProgram(program)
        pos=GLES20.glGetAttribLocation(program,"aPos")
        matrix=GLES20.glGetUniformLocation(program,"uMvp")
        color=GLES20.glGetUniformLocation(program,"uColor")
    }
    override fun onSurfaceChanged(gl:GL10?,w:Int,h:Int) {
        GLES20.glViewport(0,0,w,h)
        Matrix.perspectiveM(proj,0,52f,w.toFloat()/h.coerceAtLeast(1),.1f,100f)
    }
    private fun block(x:Float,y:Float,z:Float,sx:Float,sy:Float,sz:Float,r:Float,g:Float,b:Float) {
        Matrix.setIdentityM(model,0);Matrix.translateM(model,0,x,y,z);Matrix.scaleM(model,0,sx,sy,sz)
        Matrix.multiplyMM(intermediate,0,camera,0,model,0)
        Matrix.multiplyMM(mvp,0,proj,0,intermediate,0)
        GLES20.glUniformMatrix4fv(matrix,1,false,mvp,0)
        GLES20.glUniform4f(color,r,g,b,1f)
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES,0,36)
    }
    private fun avatar(x:Float,blue:Boolean,index:Int) {
        val bob=sin(phase+index).toFloat()*.035f
        val typing=sin(phase*3+index).toFloat()*.055f
        val coatR=if(blue).10f else .36f
        val coatG=if(blue).37f else .19f
        val coatB=if(blue).68f else .62f
        // chair, seat, legs and shoes
        block(x,.55f,1.45f,.49f,.55f,.12f,.16f,.23f,.36f)
        block(x,.34f,1.15f,.45f,.12f,.39f,.18f,.25f,.37f)
        for(d in listOf(-.20f,.20f)) {
            block(x+d,.22f,1.35f,.12f,.28f,.15f,.19f,.23f,.33f)
            block(x+d,.07f,1.12f,.15f,.08f,.25f,.07f,.11f,.17f)
        }
        // jacket, collar, neck, head, hair
        block(x,.98f+bob,1.18f,.38f,.54f,.25f,coatR,coatG,coatB)
        block(x,1.42f+bob,1.17f,.13f,.13f,.12f,.84f,.60f,.45f)
        block(x,1.78f+bob,1.18f,.29f,.32f,.27f,.90f,.68f,.52f)
        block(x,2.075f+bob,1.19f,.31f,.105f,.29f,if(blue).12f else .07f,.09f,.08f)
        block(x-.23f,1.82f+bob,1.18f,.08f,.17f,.24f,.13f,.09f,.08f)
        // eyes facing camera, eyebrows, nose and mouth
        for(d in listOf(-.115f,.115f)) {
            block(x+d,1.81f+bob,1.465f,.045f,.035f,.012f,.07f,.09f,.13f)
            block(x+d,1.89f+bob,1.47f,.075f,.018f,.012f,.19f,.13f,.12f)
        }
        block(x,1.73f+bob,1.49f,.055f,.075f,.065f,.84f,.58f,.43f)
        block(x,1.64f+bob,1.466f,.10f,.016f,.014f,.38f,.16f,.19f)
        // arms with subtle typing
        for(d in listOf(-1f,1f)) {
            block(x+d*.48f,1.05f+bob,1.16f,.15f,.32f,.18f,coatR,coatG,coatB)
            block(x+d*.47f,.74f+bob+typing*d, .83f,.13f,.20f,.15f,.86f,.64f,.49f)
        }
        // tie and badge
        block(x,1.18f+bob,1.438f,.07f,.24f,.015f,if(blue).09f else .91f,if(blue).74f else .57f,.83f)
        block(x+.23f,1.22f+bob,1.447f,.095f,.052f,.014f,.91f,.75f,.28f)
    }
    override fun onDrawFrame(gl:GL10?) {
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)
        GLES20.glUseProgram(program);buf.position(0)
        GLES20.glVertexAttribPointer(pos,3,GLES20.GL_FLOAT,false,0,buf)
        GLES20.glEnableVertexAttribArray(pos)
        Matrix.setLookAtM(camera,0,0f,4.25f,10.7f,0f,1.1f,0f,0f,1f,0f)
        phase+=.025f
        // architectural shell and LED trims
        block(0f,-.18f,0f,6f,.12f,5.5f,.105f,.16f,.25f)
        block(0f,2.45f,-5.35f,6f,2.55f,.12f,.085f,.14f,.24f)
        block(-5.9f,1.65f,0f,.12f,3.1f,5.5f,.11f,.20f,.30f)
        block(5.9f,1.65f,0f,.12f,3.1f,5.5f,.11f,.20f,.30f)
        block(0f,.02f,-5.16f,5.3f,.035f,.06f,.06f,.58f,.73f)
        block(0f,4.15f,-5.13f,5.3f,.04f,.06f,.07f,.61f,.78f)
        // large digital status board with decorative tiles (not actual messages)
        block(0f,2.60f,-5.17f,2.65f,1.13f,.10f,.025f,.07f,.15f)
        block(0f,3.46f,-5.05f,2.4f,.065f,.02f,.06f,.65f,.82f)
        for(i in 0..3) {
            val x=-1.65f+i*1.1f
            block(x,2.62f,-5.045f,.39f,.39f,.018f,.06f,.27f+i*.07f,.43f)
            block(x,2.05f,-5.04f,.37f,.055f,.018f,.13f,.68f,.68f)
        }
        // desks, legs, monitors and keyboards
        for(i in 0..1) {
            val x=if(i==0)-2.4f else 2.4f
            block(x,.86f,-.70f,1.58f,.11f,.85f,.40f,.29f,.24f)
            for(d in listOf(-1.30f,1.30f)) block(x+d,.36f,-.70f,.09f,.48f,.10f,.25f,.37f,.48f)
            block(x,1.48f,-1.23f,.76f,.49f,.085f,.025f,.06f,.11f)
            block(x,1.48f,-1.13f,.65f,.39f,.012f,.035f,.43f,.59f)
            block(x,1.03f,-1.15f,.08f,.13f,.08f,.26f,.36f,.45f)
            block(x,.98f,-.30f,.50f,.025f,.18f,.13f,.18f,.24f)
            block(x+1.13f,1.01f,-.82f,.10f,.11f,.10f,.06f,.57f,.69f)
            avatar(x,i==0,i)
        }
        // ceiling fixtures
        for(x in listOf(-3.5f,0f,3.5f))block(x,4.48f,-1.6f,.80f,.035f,.15f,.47f,.74f,.85f)
    }
}
