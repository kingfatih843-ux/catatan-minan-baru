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
    init { setEGLContextClientVersion(2); setRenderer(Scene()); renderMode = RENDERMODE_CONTINUOUSLY }
}

private class Scene : GLSurfaceView.Renderer {
    private val vertex = "attribute vec3 p; uniform mat4 mvp; void main(){gl_Position=mvp*vec4(p,1.0);}"
    private val fragment = "precision mediump float; uniform vec4 color; void main(){gl_FragColor=color;}"
    private val verts = floatArrayOf(
        -1f,-1f,1f, 1f,-1f,1f, 1f,1f,1f, -1f,-1f,1f, 1f,1f,1f, -1f,1f,1f,
        1f,-1f,-1f, -1f,-1f,-1f, -1f,1f,-1f, 1f,-1f,-1f, -1f,1f,-1f, 1f,1f,-1f,
        -1f,-1f,-1f, -1f,-1f,1f, -1f,1f,1f, -1f,-1f,-1f, -1f,1f,1f, -1f,1f,-1f,
        1f,-1f,1f, 1f,-1f,-1f, 1f,1f,-1f, 1f,-1f,1f, 1f,1f,-1f, 1f,1f,1f,
        -1f,1f,1f, 1f,1f,1f, 1f,1f,-1f, -1f,1f,1f, 1f,1f,-1f, -1f,1f,-1f,
        -1f,-1f,-1f, 1f,-1f,-1f, 1f,-1f,1f, -1f,-1f,-1f, 1f,-1f,1f, -1f,-1f,1f
    )
    private val buffer = ByteBuffer.allocateDirect(verts.size*4).order(ByteOrder.nativeOrder()).asFloatBuffer().apply { put(verts); position(0) }
    private val projection=FloatArray(16)
    private val view=FloatArray(16)
    private val model=FloatArray(16)
    private val tmp=FloatArray(16)
    private val mvp=FloatArray(16)
    private var program=0
    private var p=0
    private var uMvp=0
    private var uColor=0
    private var t=0f
    override fun onSurfaceCreated(gl:GL10?,config:EGLConfig?) {
        GLES20.glClearColor(.035f,.06f,.12f,1f)
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        fun shader(type:Int,src:String):Int {
            val id=GLES20.glCreateShader(type)
            GLES20.glShaderSource(id,src); GLES20.glCompileShader(id)
            return id
        }
        program=GLES20.glCreateProgram()
        GLES20.glAttachShader(program,shader(GLES20.GL_VERTEX_SHADER,vertex))
        GLES20.glAttachShader(program,shader(GLES20.GL_FRAGMENT_SHADER,fragment))
        GLES20.glLinkProgram(program)
        p=GLES20.glGetAttribLocation(program,"p")
        uMvp=GLES20.glGetUniformLocation(program,"mvp")
        uColor=GLES20.glGetUniformLocation(program,"color")
    }
    override fun onSurfaceChanged(gl:GL10?,w:Int,h:Int) {
        GLES20.glViewport(0,0,w,h)
        Matrix.perspectiveM(projection,0,48f,w.toFloat()/h.coerceAtLeast(1),.1f,100f)
    }
    private fun cube(x:Float,y:Float,z:Float,sx:Float,sy:Float,sz:Float,r:Float,g:Float,b:Float) {
        Matrix.setIdentityM(model,0)
        Matrix.translateM(model,0,x,y,z)
        Matrix.scaleM(model,0,sx,sy,sz)
        Matrix.multiplyMM(tmp,0,view,0,model,0)
        Matrix.multiplyMM(mvp,0,projection,0,tmp,0)
        GLES20.glUniformMatrix4fv(uMvp,1,false,mvp,0)
        GLES20.glUniform4f(uColor,r,g,b,1f)
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES,0,36)
    }
    override fun onDrawFrame(gl:GL10?) {
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)
        GLES20.glUseProgram(program)
        buffer.position(0)
        GLES20.glVertexAttribPointer(p,3,GLES20.GL_FLOAT,false,0,buffer)
        GLES20.glEnableVertexAttribArray(p)
        Matrix.setLookAtM(view,0,0f,5.8f,13f,0f,1.1f,0f,0f,1f,0f)
        t+=.035f
        cube(0f,-.25f,0f,7f,.18f,6f,.14f,.20f,.31f)
        cube(0f,3f,-5.7f,7f,3.1f,.18f,.08f,.13f,.24f)
        cube(-3.8f,1.4f,0f,.15f,2.8f,5.5f,.12f,.18f,.28f)
        cube(3.8f,1.4f,0f,.15f,2.8f,5.5f,.12f,.18f,.28f)
        cube(0f,2.6f,-5.45f,2.6f,1.15f,.10f,.07f,.45f,.64f)
        for(i in 0..1) {
            val x=if(i==0) -2f else 2f
            cube(x,.9f,-1.2f,1.55f,.12f,.85f,.45f,.29f,.22f)
            cube(x-.9f,.35f,-1.2f,.12f,.55f,.12f,.3f,.4f,.5f)
            cube(x+.9f,.35f,-1.2f,.12f,.55f,.12f,.3f,.4f,.5f)
            cube(x,1.55f,-1.65f,.65f,.46f,.08f,.05f,.11f,.18f)
            cube(x,1.55f,-1.55f,.5f,.34f,.03f,.09f,.57f,.68f)
            val bob=sin(t+i).toFloat()*.055f
            cube(x,.85f,1.0f,.36f,.7f,.25f,if(i==0).13f else .52f,.42f,.75f)
            cube(x,1.85f+bob,1f,.27f,.28f,.25f,.87f,.66f,.51f)
            cube(x-.48f,1.1f+sin(t*2+i).toFloat()*.08f,1f,.14f,.48f,.14f,.74f,.59f,.48f)
            cube(x+.48f,1.1f-sin(t*2+i).toFloat()*.08f,1f,.14f,.48f,.14f,.74f,.59f,.48f)
        }
    }
}
