//package com.example.movie_metadata_fromapi
//
//import android.content.Intent
//import android.os.Bundle
//import android.widget.Button
//import android.widget.LinearLayout
//import androidx.activity.enableEdgeToEdge
//import androidx.appcompat.app.AppCompatActivity
//import androidx.core.view.ViewCompat
//import androidx.core.view.WindowInsetsCompat
//
//class MainActivity : AppCompatActivity() {
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        enableEdgeToEdge()
//        setContentView(R.layout.activity_main)
//        val getstartbutton=findViewById<Button>(R.id.btn_start)
//       // val titlecontainter=findViewById<LinearLayout>(R.id.title_container)
//        getstartbutton.setOnClickListener{
//            val intent= Intent(this,MovieGalleryActivity::class.java)
//            startActivity(intent)
//           // titlecontainter.startAnimation(this,R.anim.fade_in)
//            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
//
//
//
//
//        }
//
//    }
//}
package com.example.movie_metadata_fromapi

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Shader
import android.os.Bundle
import android.view.View
import android.view.animation.Animation
import android.view.animation.AnimationUtils
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        val getstartbutton = findViewById<Button>(R.id.btn_start)
        val titlecontainer = findViewById<LinearLayout>(R.id.title_container)

        // --- APPLY GRADIENT TO "METADATA" TEXT ---
        val textMetadata = findViewById<TextView>(R.id.txt_metadata)

        textMetadata.setShadowLayer(
            12f,
            0f,
            0f,
            Color.parseColor("#66000000")
        )


        textMetadata.post {
            val width = textMetadata.width.toFloat()

            val paint = textMetadata.paint
            val shader = LinearGradient(
                0f, 0f, width, textMetadata.textSize,
                intArrayOf(
                    Color.parseColor("#69A81B"), // start color
                    Color.parseColor("#FFFFFF"),   // middle color
                    Color.parseColor("#69A81B")   // end color

                ),
                null,
                Shader.TileMode.CLAMP
            )
            paint.shader = shader
            textMetadata.invalidate()
        }


        getstartbutton.setOnClickListener {

            // Button press animation
            getstartbutton.animate()
                .scaleX(0.9f)
                .scaleY(0.9f)
                .setDuration(120)
                .withEndAction {
                    getstartbutton.animate().scaleX(1f).scaleY(1f).duration = 120
                }

            // Fade animation
            val fade = AnimationUtils.loadAnimation(this, R.anim.fade_in)
            titlecontainer.startAnimation(fade)

            fade.setAnimationListener(object : Animation.AnimationListener {
                override fun onAnimationStart(animation: Animation?) {}

                override fun onAnimationEnd(animation: Animation?) {
                    startActivity(Intent(this@MainActivity, MovieGalleryActivity::class.java))
                    overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
                }

                override fun onAnimationRepeat(animation: Animation?) {}
            })
        }
    }
}
