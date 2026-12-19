package com.pro.music.activity

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Toast
import com.pro.music.R
import com.pro.music.adapter.MusicViewPagerAdapter
import com.pro.music.constant.GlobalFunction
import com.pro.music.databinding.ActivityPlayMusicBinding
import com.pro.music.model.Song

class PlayMusicActivity : BaseActivity() {

    private var mSong: Song? = null
    private var mActivityPlayMusicBinding: ActivityPlayMusicBinding? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mActivityPlayMusicBinding = ActivityPlayMusicBinding.inflate(
            layoutInflater
        )
        setContentView(mActivityPlayMusicBinding?.root)
        initToolbar()
        initUI()
    }

    private fun initToolbar() {
        mActivityPlayMusicBinding?.toolbar?.imgLeft?.setImageResource(R.drawable.ic_back_white)
        mActivityPlayMusicBinding?.toolbar?.tvTitle?.setText(R.string.music_player)
        mActivityPlayMusicBinding?.toolbar?.layoutPlayAll?.visibility = View.GONE
        mActivityPlayMusicBinding?.toolbar?.imgLeft?.setOnClickListener { onBackPressed() }
    }

    private fun initUI() {
        val musicViewPagerAdapter = MusicViewPagerAdapter(this)
        mActivityPlayMusicBinding?.viewpager2?.adapter = musicViewPagerAdapter
        mActivityPlayMusicBinding?.indicator3?.setViewPager(mActivityPlayMusicBinding?.viewpager2)
        mActivityPlayMusicBinding?.viewpager2?.currentItem = 1
    }

    fun downloadSong(song: Song?) {
        mSong = song
        checkPermission()
    }

    private fun checkPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_DENIED) {
                val permission = arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                requestPermissions(permission, REQUEST_PERMISSION_CODE)
            } else {
                GlobalFunction.startDownloadFile(this, mSong)
            }
        } else {
            GlobalFunction.startDownloadFile(this, mSong)
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<String>,
        grantResults: IntArray
    ) {
        if (requestCode == REQUEST_PERMISSION_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                GlobalFunction.startDownloadFile(this, mSong)
            } else {
                Toast.makeText(
                    this, getString(R.string.msg_permission_denied),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    companion object {
        private const val REQUEST_PERMISSION_CODE = 10
    }
}