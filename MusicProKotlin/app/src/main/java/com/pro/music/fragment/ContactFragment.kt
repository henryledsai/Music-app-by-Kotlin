package com.pro.music.fragment

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.pro.music.R
import com.pro.music.constant.AboutUsConfig
import com.pro.music.databinding.FragmentContactBinding

class ContactFragment : Fragment() {

    private var mFragmentContactBinding: FragmentContactBinding? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        mFragmentContactBinding = FragmentContactBinding.inflate(inflater, container, false)
        initUi()
        initListener()
        return mFragmentContactBinding?.root
    }

    private fun initUi() {
        mFragmentContactBinding?.tvAboutUsTitle?.text = AboutUsConfig.ABOUT_US_TITLE
        mFragmentContactBinding?.tvAboutUsContent?.text = AboutUsConfig.ABOUT_US_CONTENT
        mFragmentContactBinding?.tvAboutUsWebsite?.text = AboutUsConfig.ABOUT_US_WEBSITE_TITLE
        mFragmentContactBinding?.rcvData?.visibility = View.GONE
    }

    private fun initListener() {
        mFragmentContactBinding?.layoutWebsite?.setOnClickListener {
            startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse(AboutUsConfig.WEBSITE))
            )
        }
    }

    override fun onDestroyView() {
        mFragmentContactBinding = null
        super.onDestroyView()
    }
}
