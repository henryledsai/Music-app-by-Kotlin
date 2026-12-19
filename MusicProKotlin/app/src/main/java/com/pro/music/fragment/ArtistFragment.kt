package com.pro.music.fragment

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import com.pro.music.MyApplication
import com.pro.music.R
import com.pro.music.activity.MainActivity
import com.pro.music.adapter.ArtistVerticalAdapter
import com.pro.music.constant.Constant
import com.pro.music.constant.GlobalFunction
import com.pro.music.databinding.FragmentArtistBinding
import com.pro.music.listener.IOnClickArtistItemListener
import com.pro.music.model.Artist

class ArtistFragment : Fragment() {

    private var mFragmentArtistBinding: FragmentArtistBinding? = null
    private var mListArtist: MutableList<Artist>? = null
    private var mArtistVerticalAdapter: ArtistVerticalAdapter? = null
    var mIsFromMenuLeft = false

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        mFragmentArtistBinding = FragmentArtistBinding.inflate(inflater, container, false)
        getDataIntent()
        initUi()
        getListAllArtist()
        return mFragmentArtistBinding?.root
    }

    private fun getDataIntent() {
        val bundle = arguments ?: return
        mIsFromMenuLeft = bundle.getBoolean(Constant.IS_FROM_MENU_LEFT)
    }

    private fun initUi() {
        if (activity == null) return
        val gridLayoutManager = GridLayoutManager(activity, 2)
        mFragmentArtistBinding?.rcvData?.layoutManager = gridLayoutManager
        mListArtist = ArrayList()
        mArtistVerticalAdapter = ArtistVerticalAdapter(mListArtist, object : IOnClickArtistItemListener {
            override fun onClickItemArtist(artist: Artist) {
                val mainActivity = activity as MainActivity?
                mainActivity?.clickOpenSongsByArtist(artist)
            }
        })
        mFragmentArtistBinding?.rcvData?.adapter = mArtistVerticalAdapter
    }

    @SuppressLint("NotifyDataSetChanged")
    private fun getListAllArtist() {
        if (activity == null) return
        MyApplication[activity].getArtistDatabaseReference()
            ?.addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    if (mListArtist == null) {
                        mListArtist = ArrayList()
                    } else {
                        mListArtist!!.clear()
                    }
                    for (dataSnapshot in snapshot.children) {
                        val artist = dataSnapshot.getValue(Artist::class.java) ?: return
                        mListArtist!!.add(0, artist)
                    }
                    if (mArtistVerticalAdapter != null) mArtistVerticalAdapter!!.notifyDataSetChanged()
                }

                override fun onCancelled(error: DatabaseError) {
                    GlobalFunction.showToastMessage(
                        activity,
                        getString(R.string.msg_get_date_error)
                    )
                }
            })
    }

    companion object {
        fun newInstance(isFromMenuLeft: Boolean): ArtistFragment {
            val fragment = ArtistFragment()
            val bundle = Bundle()
            bundle.putBoolean(Constant.IS_FROM_MENU_LEFT, isFromMenuLeft)
            fragment.arguments = bundle
            return fragment
        }
    }
}