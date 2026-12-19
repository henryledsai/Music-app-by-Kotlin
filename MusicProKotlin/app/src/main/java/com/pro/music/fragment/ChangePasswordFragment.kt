package com.pro.music.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.google.firebase.auth.FirebaseAuth
import com.pro.music.R
import com.pro.music.activity.MainActivity
import com.pro.music.databinding.FragmentChangePasswordBinding
import com.pro.music.utils.StringUtil

class ChangePasswordFragment : Fragment() {

    private var mFragmentChangePasswordBinding: FragmentChangePasswordBinding? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        mFragmentChangePasswordBinding = FragmentChangePasswordBinding.inflate(
            inflater,
            container, false
        )
        initListener()
        return mFragmentChangePasswordBinding?.root
    }

    private fun initListener() {
        mFragmentChangePasswordBinding?.btnChangePassword
            ?.setOnClickListener { onClickValidateChangePassword() }
    }

    private fun onClickValidateChangePassword() {
        if (activity == null) return
        val strOldPassword =
            mFragmentChangePasswordBinding?.edtOldPassword?.text.toString().trim { it <= ' ' }
        val strNewPassword =
            mFragmentChangePasswordBinding?.edtNewPassword?.text.toString().trim { it <= ' ' }
        val strConfirmPassword =
            mFragmentChangePasswordBinding?.edtConfirmPassword?.text.toString().trim { it <= ' ' }
        if (StringUtil.isEmpty(strOldPassword)) {
            Toast.makeText(
                activity,
                getString(R.string.msg_old_password_require), Toast.LENGTH_SHORT
            ).show()
        } else if (StringUtil.isEmpty(strNewPassword)) {
            Toast.makeText(
                activity,
                getString(R.string.msg_new_password_require), Toast.LENGTH_SHORT
            ).show()
        } else if (StringUtil.isEmpty(strConfirmPassword)) {
            Toast.makeText(
                activity,
                getString(R.string.msg_confirm_password_require), Toast.LENGTH_SHORT
            ).show()
        } else if (strNewPassword != strConfirmPassword) {
            Toast.makeText(
                activity,
                getString(R.string.msg_confirm_password_invalid), Toast.LENGTH_SHORT
            ).show()
        } else if (strOldPassword == strNewPassword) {
            Toast.makeText(
                activity,
                getString(R.string.msg_new_password_invalid), Toast.LENGTH_SHORT
            ).show()
        } else {
            changePassword(strOldPassword, strNewPassword)
        }
    }

    private fun changePassword(old: String, next: String) {
        val host = activity as? MainActivity ?: return
        val user = FirebaseAuth.getInstance().currentUser ?: return
        val email = user.email ?: return
        val credential = com.google.firebase.auth.EmailAuthProvider.getCredential(email, old)
        host.showProgressDialog(true)
        user.reauthenticate(credential).continueWithTask { result ->
            result.exception?.let { throw it }
            user.updatePassword(next)
        }.addOnCompleteListener {
            host.showProgressDialog(false)
            if (!isAdded) return@addOnCompleteListener
            val message = if (it.isSuccessful) R.string.msg_change_password_successfully
                else R.string.msg_old_password_invalid
            Toast.makeText(host, message, Toast.LENGTH_SHORT).show()
            mFragmentChangePasswordBinding?.apply {
                edtOldPassword.text?.clear()
                edtNewPassword.text?.clear()
                edtConfirmPassword.text?.clear()
            }
        }
    }
}
