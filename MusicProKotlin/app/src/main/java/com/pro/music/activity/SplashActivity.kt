package com.pro.music.activity

import android.annotation.SuppressLint
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Window
import android.view.WindowManager
import androidx.appcompat.app.AppCompatActivity
import com.pro.music.constant.AboutUsConfig
import com.pro.music.constant.GlobalFunction
import com.pro.music.databinding.ActivitySplashBinding
import com.pro.music.prefs.DataStoreManager
import com.pro.music.utils.StringUtil

@SuppressLint("CustomSplashScreen")
class SplashActivity : AppCompatActivity() {

    private var mActivitySplashBinding: ActivitySplashBinding? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportRequestWindowFeature(Window.FEATURE_NO_TITLE)
        window.setFlags(
            WindowManager.LayoutParams.FLAG_FULLSCREEN,
            WindowManager.LayoutParams.FLAG_FULLSCREEN
        )
        mActivitySplashBinding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(mActivitySplashBinding!!.root)
        initUi()
        val handler = Handler(Looper.getMainLooper())
        handler.postDelayed({ goToActivity() }, 2000)
    }

    private fun initUi() {
        mActivitySplashBinding!!.tvAboutUsTitle.text = AboutUsConfig.ABOUT_US_TITLE
        mActivitySplashBinding!!.tvAboutUsSlogan.text = AboutUsConfig.ABOUT_US_SLOGAN
    }

    private fun goToActivity() {
        val configured = com.google.firebase.FirebaseApp.getApps(this)
            .any { !it.options.databaseUrl.isNullOrBlank() }
        if (!configured) {
            startActivity(android.content.Intent(this, LocalPlayerActivity::class.java))
            finish()
            return
        }
        if (com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.email != null && com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.email == DataStoreManager.user?.email) {
            GlobalFunction.startActivity(this, MainActivity::class.java)
        } else {
            GlobalFunction.startActivity(this, SignInActivity::class.java)
        }
        finish()
    }
}