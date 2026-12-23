package id.alfatih.kantor

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var office: OfficeView
    private fun text(value:String,size:Float=14f):TextView = TextView(this).apply {
        text=value; textSize=size;setTextColor(Color.WHITE);setPadding(16,9,16,9)
    }
    override fun onCreate(savedInstanceState:Bundle?) {
        super.onCreate(savedInstanceState)
        val root=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL;setBackgroundColor(Color.rgb(11,18,33)) }
        root.addView(text("KANTOR VIRTUAL  •  JON & BOONE",19f))
        root.addView(text("JON  •  ANALISIS       BOONE  •  PENGUJIAN",11f))
        office=OfficeView(this)
        root.addView(office,LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,0,1f))
        val panel=LinearLayout(this).apply {orientation=LinearLayout.VERTICAL;setBackgroundColor(Color.rgb(20,32,53))}
        panel.addView(text("PERCAKAPAN AGEN",16f))
        panel.addView(text("Belum terhubung ke server Muse. Tidak ada pesan simulasi.",12f))
        val row=LinearLayout(this).apply {orientation=LinearLayout.HORIZONTAL}
        val draft=EditText(this).apply {hint="Tulis pesan untuk Jon / Boone";setHintTextColor(Color.LTGRAY);setTextColor(Color.WHITE);isSingleLine=true}
        row.addView(draft,LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f))
        val send=Button(this).apply {text="Kirim";isEnabled=false}
        row.addView(send)
        panel.addView(row)
        panel.addView(text("Pengiriman dinonaktifkan sampai API asli terverifikasi.",11f))
        root.addView(panel)
        setContentView(root)
    }
    override fun onResume(){super.onResume();if(::office.isInitialized)office.onResume()}
    override fun onPause(){if(::office.isInitialized)office.onPause();super.onPause()}
}
