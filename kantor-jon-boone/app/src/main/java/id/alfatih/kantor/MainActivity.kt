package id.alfatih.kantor

import android.app.Activity
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.TextView
import android.graphics.Color
import android.view.ViewGroup

class MainActivity : Activity() {
    private lateinit var office: OfficeView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(Color.rgb(12,19,35)) }
        val title = TextView(this).apply {
            text = "KANTOR VIRTUAL • JON & BOONE"
            textSize = 20f
            setTextColor(Color.WHITE)
            setPadding(20,30,20,20)
        }
        root.addView(title)
        office = OfficeView(this)
        root.addView(office, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,0,1f))
        val info = TextView(this).apply {
            text = "Pratinjau 3D Native Kotlin • Belum tersambung ke server Muse"
            textSize = 14f
            setTextColor(Color.WHITE)
            setPadding(20,16,20,28)
        }
        root.addView(info)
        setContentView(root)
    }
    override fun onResume() { super.onResume(); if (::office.isInitialized) office.onResume() }
    override fun onPause() { if (::office.isInitialized) office.onPause(); super.onPause() }
}
