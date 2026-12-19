package com.pro.music.fragment

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.viewpager2.widget.ViewPager2.OnPageChangeCallback
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import com.pro.music.MyApplication
import com.pro.music.R
import com.pro.music.activity.MainActivity
import com.pro.music.activity.PlayMusicActivity
import com.pro.music.adapter.*
import com.pro.music.constant.Constant
import com.pro.music.constant.GlobalFunction
import com.pro.music.databinding.FragmentHomeBinding
import com.pro.music.listener.IOnClickArtistItemListener
import com.pro.music.listener.IOnClickCategoryItemListener
import com.pro.music.listener.IOnClickSongItemListener
import com.pro.music.model.Artist
import com.pro.music.model.Category
import com.pro.music.model.Song
import com.pro.music.service.MusicService
import java.util.*

class HomeFragment : Fragment() {

    private var mFragmentHomeBinding: FragmentHomeBinding? = null
    private var mListCategory: MutableList<Category>? = null
    private var mListArtist: MutableList<Artist>? = null
    private var mListSong: MutableList<Song>? = null
    private var mListSongBanner: MutableList<Song>? = null
    private var mSongPopularAdapter: SongPopularAdapter? = null
    private val mHandlerBanner = Handler(Looper.getMainLooper())
    private val mRunnableBanner = Runnable {
        if (mListSongBanner == null || mListSongBanner!!.isEmpty()) {
            return@Runnable
        }
        if (mFragmentHomeBinding?.viewpager2?.currentItem == mListSongBanner!!.size - 1) {
            mFragmentHomeBinding?.viewpager2?.currentItem = 0
            return@Runnable
        }
        mFragmentHomeBinding?.viewpager2?.currentItem =
            mFragmentHomeBinding?.viewpager2?.currentItem!! + 1
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        mFragmentHomeBinding = FragmentHomeBinding.inflate(inflater, container, false)
        getListCategoryFromFirebase()
        getListArtistFromFirebase()
        getListSongFromFirebase()
        initListener()
        return mFragmentHomeBinding?.root
    }

    private fun initListener() {
        mFragmentHomeBinding?.layoutSearch?.setOnClickListener { searchSong() }
        mFragmentHomeBinding?.layoutViewAllCategory?.setOnClickListener {
            val mainActivity = activity as MainActivity?
            mainActivity?.clickSeeAllCategory()
        }
        mFragmentHomeBinding?.layoutViewAllArtist?.setOnClickListener {
            val mainActivity = activity as MainActivity?
            mainActivity?.clickSeeAllArtist()
        }
        mFragmentHomeBinding?.layoutViewAllPopular?.setOnClickListener {
            val mainActivity = activity as MainActivity?
            mainActivity?.clickSeeAllPopularSongs()
        }
        mFragmentHomeBinding?.layoutViewAllFavoriteSongs?.setOnClickListener {
            val mainActivity = activity as MainActivity?
            mainActivity?.clickSeeAllFavoriteSongs()
        }
    }

    private fun getListCategoryFromFirebase() {
        if (activity == null) return
        MyApplication[activity].getCategoryDatabaseReference()
            ?.addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    mListCategory = ArrayList()
                    for (dataSnapshot in snapshot.children) {
                        val category = dataSnapshot.getValue(
                            Category::class.java
                        ) ?: return
                        mListCategory?.add(0, category)
                    }
                    displayListCategory()
                }

                override fun onCancelled(error: DatabaseError) {
                    GlobalFunction.showToastMessage(
                        activity,
                        getString(R.string.msg_get_date_error)
                    )
                }
            })
    }

    private fun getListArtistFromFirebase() {
        if (activity == null) return
        MyApplication[activity].getArtistDatabaseReference()
            ?.addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    mListArtist = ArrayList()
                    for (dataSnapshot in snapshot.children) {
                        val artist = dataSnapshot.getValue(Artist::class.java) ?: return
                        mListArtist?.add(0, artist)
                    }
                    displayListArtist()
                }

                override fun onCancelled(error: DatabaseError) {
                    GlobalFunction.showToastMessage(
                        activity,
                        getString(R.string.msg_get_date_error)
                    )
                }
            })
    }

    private fun getListSongFromFirebase() {
        if (activity == null) return
        MyApplication[activity].getSongsDatabaseReference()
            ?.addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    mListSong = ArrayList()
                    for (dataSnapshot in snapshot.children) {
                        val song = dataSnapshot.getValue(Song::class.java) ?: return
                        mListSong?.add(0, song)
                    }
                    displayListBannerSongs()
                    displayListPopularSongs()
                    displayListFavoriteSongs()
                }

                override fun onCancelled(error: DatabaseError) {
                    GlobalFunction.showToastMessage(
                        activity,
                        getString(R.string.msg_get_date_error)
                    )
                }
            })
    }

    private fun displayListCategory() {
        val gridLayoutManager = GridLayoutManager(activity, 2)
        mFragmentHomeBinding?.rcvCategory?.layoutManager = gridLayoutManager
        val categoryAdapter = CategoryAdapter(getListCategory(), object : IOnClickCategoryItemListener {
            override fun onClickItemCategory(category: Category) {
                val mainActivity = activity as MainActivity?
                mainActivity?.clickOpenSongsByCategory(category)
            }
        })
        mFragmentHomeBinding?.rcvCategory?.adapter = categoryAdapter
    }

    private fun displayListArtist() {
        val linearLayoutManager = LinearLayoutManager(
            activity,
            LinearLayoutManager.HORIZONTAL, false
        )
        mFragmentHomeBinding?.rcvArtist?.layoutManager = linearLayoutManager
        val artistHorizontalAdapter = ArtistHorizontalAdapter(getListArtist(), object : IOnClickArtistItemListener {
            override fun onClickItemArtist(artist: Artist) {
                val mainActivity = activity as MainActivity?
                mainActivity?.clickOpenSongsByArtist(artist)
            }
        })
        mFragmentHomeBinding?.rcvArtist?.adapter = artistHorizontalAdapter
    }

    private fun displayListBannerSongs() {
        val bannerSongAdapter =
            BannerSongAdapter(getListBannerSongs(), object : IOnClickSongItemListener {
                override fun onClickItemSong(song: Song) {
                    goToSongDetail(song)
                }

                override fun onClickFavoriteSong(song: Song, favorite: Boolean) {}
                override fun onClickMoreOptions(song: Song) {}
            })
        mFragmentHomeBinding?.viewpager2?.adapter = bannerSongAdapter
        mFragmentHomeBinding?.indicator3?.setViewPager(mFragmentHomeBinding?.viewpager2)
        mFragmentHomeBinding?.viewpager2?.registerOnPageChangeCallback(object :
            OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                mHandlerBanner.removeCallbacks(mRunnableBanner)
                mHandlerBanner.postDelayed(mRunnableBanner, 3000)
            }
        })
    }

    private fun getListBannerSongs(): List<Song> {
        if (mListSongBanner != null) {
            mListSongBanner!!.clear()
        } else {
            mListSongBanner = ArrayList()
        }
        if (mListSong == null || mListSong!!.isEmpty()) {
            return mListSongBanner!!
        }
        for (song in mListSong!!) {
            if (song.isFeatured && mListSongBanner!!.size < Constant.MAX_COUNT_BANNER) {
                mListSongBanner!!.add(song)
            }
        }
        return mListSongBanner!!
    }

    private fun displayListPopularSongs() {
        val linearLayoutManager = LinearLayoutManager(activity)
        mFragmentHomeBinding?.rcvPopularSongs?.layoutManager = linearLayoutManager
        mSongPopularAdapter = SongPopularAdapter(
            activity, getListPopularSongs(),
            object : IOnClickSongItemListener {
                override fun onClickItemSong(song: Song) {
                    goToSongDetail(song)
                }

                override fun onClickMoreOptions(song: Song) {
                    GlobalFunction.handleClickMoreOptions(activity, song)
                }

                override fun onClickFavoriteSong(song: Song, favorite: Boolean) {
                    GlobalFunction.onClickFavoriteSong(activity, song, favorite)
                }
            })
        mFragmentHomeBinding?.rcvPopularSongs?.adapter = mSongPopularAdapter
    }

    private fun getListPopularSongs(): List<Song> {
        val list: MutableList<Song> = ArrayList()
        if (mListSong == null || mListSong!!.isEmpty()) {
            return list
        }
        val allSongs: List<Song> = ArrayList(mListSong!!)
        Collections.sort(allSongs) { song1: Song, song2: Song -> song2.count - song1.count }
        for (song in allSongs) {
            if (list.size < Constant.MAX_COUNT_POPULAR) {
                list.add(song)
            }
        }
        return list
    }

    private fun displayListFavoriteSongs() {
        if (activity == null) return
        val list = getListFavoriteSongs()
        if (list.isEmpty()) {
            mFragmentHomeBinding?.layoutFavorite?.visibility = View.GONE
        } else {
            mFragmentHomeBinding?.layoutFavorite?.visibility = View.VISIBLE
            val linearLayoutManager = LinearLayoutManager(activity)
            mFragmentHomeBinding?.rcvFavoriteSongs?.layoutManager = linearLayoutManager
            val songAdapter = SongAdapter(getListFavoriteSongs(), object : IOnClickSongItemListener {
                override fun onClickItemSong(song: Song) {
                    goToSongDetail(song)
                }

                override fun onClickFavoriteSong(song: Song, favorite: Boolean) {
                    GlobalFunction.onClickFavoriteSong(activity, song, favorite)
                }

                override fun onClickMoreOptions(song: Song) {
                    GlobalFunction.handleClickMoreOptions(activity, song)
                }
            })
            mFragmentHomeBinding?.rcvFavoriteSongs?.adapter = songAdapter
        }
    }

    private fun getListCategory(): List<Category> {
        val list: MutableList<Category> = ArrayList()
        if (mListCategory == null || mListCategory!!.isEmpty()) return list
        for (category in mListCategory!!) {
            if (list.size < Constant.MAX_COUNT_CATEGORY) {
                list.add(category)
            }
        }
        return list
    }

    private fun getListArtist(): List<Artist> {
        val list: MutableList<Artist> = ArrayList()
        if (mListArtist == null || mListArtist!!.isEmpty()) return list
        for (artist in mListArtist!!) {
            if (list.size < Constant.MAX_COUNT_ARTIST) {
                list.add(artist)
            }
        }
        return list
    }

    private fun getListFavoriteSongs(): List<Song> {
        val list: MutableList<Song> = ArrayList()
        if (mListSong == null || mListSong!!.isEmpty()) {
            return list
        }
        for (song in mListSong!!) {
            if (GlobalFunction.isFavoriteSong(song) && list.size < Constant.MAX_COUNT_FAVORITE) {
                list.add(song)
            }
        }
        return list
    }

    private fun searchSong() {
        val mainActivity = activity as MainActivity?
        mainActivity?.clickSearchSongScreen()
    }

    private fun goToSongDetail(song: Song) {
        MusicService.clearListSongPlaying()
        MusicService.mListSongPlaying!!.add(song)
        MusicService.isPlaying = false
        GlobalFunction.startMusicService(activity, Constant.PLAY, 0)
        GlobalFunction.startActivity(activity, PlayMusicActivity::class.java)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        if (mSongPopularAdapter != null) {
            mSongPopularAdapter!!.release()
        }
    }
}