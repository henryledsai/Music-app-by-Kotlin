package com.pro.music.activity

import android.os.Bundle
import android.widget.Toast
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.AuthResult
import com.google.firebase.auth.FirebaseAuth
import com.pro.music.R
import com.pro.music.constant.GlobalFunction
import com.pro.music.databinding.ActivitySignInBinding
import com.pro.music.model.User
import com.pro.music.prefs.DataStoreManager
import com.pro.music.utils.StringUtil

class SignInActivity : BaseActivity() {

    private var mActivitySignInBinding: ActivitySignInBinding? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mActivitySignInBinding = ActivitySignInBinding.inflate(
            layoutInflater
        )
        setContentView(mActivitySignInBinding?.root)
        initListener()
    }

    private fun initListener() {
        mActivitySignInBinding?.layoutSignUp?.setOnClickListener {
            GlobalFunction.startActivity(
                this@SignInActivity,
                SignUpActivity::class.java
            )
        }
        mActivitySignInBinding?.btnSignIn?.setOnClickListener { onClickValidateSignIn() }
        mActivitySignInBinding?.tvForgotPassword?.setOnClickListener { onClickForgotPassword() }
    }

    private fun onClickForgotPassword() {
        GlobalFunction.startActivity(this, ForgotPasswordActivity::class.java)
    }

    private fun onClickValidateSignIn() {
        val strEmail = mActivitySignInBinding?.edtEmail?.text.toString().trim { it <= ' ' }
        val strPassword = mActivitySignInBinding?.edtPassword?.text.toString().trim { it <= ' ' }
        if (StringUtil.isEmpty(strEmail)) {
            Toast.makeText(
                this@SignInActivity,
                getString(R.string.msg_email_require),
                Toast.LENGTH_SHORT
            ).show()
        } else if (StringUtil.isEmpty(strPassword)) {
            Toast.makeText(
                this@SignInActivity,
                getString(R.string.msg_password_require),
                Toast.LENGTH_SHORT
            ).show()
        } else if (!StringUtil.isValidEmail(strEmail)) {
            Toast.makeText(
                this@SignInActivity,
                getString(R.string.msg_email_invalid),
                Toast.LENGTH_SHORT
            ).show()
        } else {
            signInUser(strEmail, strPassword)
        }
    }

    private fun signInUser(email: String, password: String) {
        showProgressDialog(true)
        val firebaseAuth = FirebaseAuth.getInstance()
        firebaseAuth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task: Task<AuthResult?> ->
                showProgressDialog(false)
                if (task.isSuccessful) {
                    val user = firebaseAuth.currentUser
                    if (user != null) {
                        val userObject = User(user.email)
                        DataStoreManager.user = userObject
                        GlobalFunction.startActivity(this@SignInActivity, MainActivity::class.java)
                        finishAffinity()
                    }
                } else {
                    Toast.makeText(
                        this@SignInActivity, getString(R.string.msg_sign_in_error),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
    }
}