package com.pro.music

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import com.google.firebase.FirebaseApp
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.pro.music.prefs.DataStoreManager

class MyApplication : Application() {

    private var mFirebaseDatabase: FirebaseDatabase? = null

    override fun onCreate() {
        super.onCreate()
        val firebase = FirebaseApp.initializeApp(this)
        if (firebase != null && !firebase.options.databaseUrl.isNullOrBlank()) {
            mFirebaseDatabase = FirebaseDatabase.getInstance(firebase)
        }
        createChannelNotification()
        DataStoreManager.init(applicationContext)
    }

    private fun createChannelNotification() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID, CHANNEL_NAME,
                NotificationManager.IMPORTANCE_MIN
            )
            channel.setSound(null, null)
            val manager = getSystemService(
                NotificationManager::class.java
            )
            manager.createNotificationChannel(channel)
        }
    }

    fun getCategoryDatabaseReference(): DatabaseReference? {
        return mFirebaseDatabase?.getReference("/category")
    }

    fun getArtistDatabaseReference(): DatabaseReference? {
        return mFirebaseDatabase?.getReference("/artist")
    }

    fun getSongsDatabaseReference(): DatabaseReference? {
        return mFirebaseDatabase?.getReference("/songs")
    }

    fun getFeedbackDatabaseReference(): DatabaseReference? {
        return mFirebaseDatabase?.getReference("/feedback")
    }

    fun getCountViewDatabaseReference(songId: Int): DatabaseReference {
        return FirebaseDatabase.getInstance().getReference("/songs/$songId/count")
    }

    fun getSongDetailDatabaseReference(songId: Int): DatabaseReference {
        return FirebaseDatabase.getInstance().getReference("/songs/$songId")
    }

    companion object {


        const val CHANNEL_ID = "channel_music_basic_id"
        private const val CHANNEL_NAME = "channel_music_basic_name"
        operator fun get(context: Context?): MyApplication {
            return context?.applicationContext as MyApplication
        }
    }
}