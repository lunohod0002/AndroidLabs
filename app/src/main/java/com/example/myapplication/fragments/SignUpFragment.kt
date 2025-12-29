package com.example.myapplication.fragments
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.activity.addCallback
import com.example.myapplication.model.Account

import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.myapplication.R
import com.example.myapplication.SingleActivity
import com.example.myapplication.databinding.SignupFragmentBinding
import com.google.android.material.snackbar.Snackbar
import com.mobile.vedroid.kt.extensions.debugging
import kotlin.toString

class SignUpFragment : Fragment (R.layout.signup_fragment) {
    private var _binding: SignupFragmentBinding? = null
    private val binding: SignupFragmentBinding
        get() = _binding ?: throw RuntimeException()
    lateinit var login: EditText
    lateinit var password: EditText
    lateinit var email: EditText
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        _binding = SignupFragmentBinding.bind(view)

        login=binding.loginInput
        password=binding.passwordInput
        email=binding.emailInput2

        val sign_in_text: TextView = binding.signInText
        sign_in_text.setOnClickListener {
            findNavController().navigate(R.id.action_screen_register_to_screen_login)

        }
        requireActivity().onBackPressedDispatcher.addCallback(this) {
            debugging("Click to on board")
            findNavController().popBackStack(R.id.screen_onboard,false)
        }

        val btn_sign_up: Button = binding.btnSignUp2
        btn_sign_up.setOnClickListener {
            debugging("Click to final")
            var loginToAdd  = ""
            var passwordToAdd  =""
            var emailToAdd  =""
            if (!binding.loginInput.text.isNullOrBlank()) {
                loginToAdd= login.text.toString()
            } else {
                (activity as SingleActivity).showToast("Enter login")
            }

            if (!password.text.isNullOrBlank()) {
                passwordToAdd = password.text.toString();
            } else {
                (activity as SingleActivity).showToast("Enter password")
            }
            if (!email.text.isNullOrBlank()) {
                emailToAdd = password.text.toString();
            } else {
                (activity as SingleActivity).showToast("Enter email")

            }
            val account = Account(login=loginToAdd,email=emailToAdd,password=passwordToAdd)
            val action= SignUpFragmentDirections.actionScreenRegisterToScreenLogin(
                ACCOUNT = account
            )
            findNavController().navigate(action)

            return@setOnClickListener
        }
    }
    override fun onPause() {
        super.onPause()
        debugging("SignUpFragment - onPause")

    }

    override fun onResume() {
        super.onResume()
        debugging("SignUpFragment - onResume")

    }
    override fun onStart() {
        super.onStart()
        debugging("SignUpFragment - onStart")

    }
    override fun onDestroyView() {
        super.onDestroyView()
        debugging("SignUpFragment - onDestroy")

        _binding = null
    }




}