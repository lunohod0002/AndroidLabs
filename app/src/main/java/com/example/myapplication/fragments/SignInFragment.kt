package com.example.myapplication.fragments

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.activity.addCallback

import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.example.myapplication.R
import com.example.myapplication.SingleActivity
import com.example.myapplication.databinding.OnboardFragmentBinding
import com.example.myapplication.databinding.SigningFragmentBinding
import com.example.myapplication.model.Account
import com.google.android.material.snackbar.Snackbar
import com.mobile.vedroid.kt.extensions.debugging
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlin.getValue

class SignInFragment : Fragment (R.layout.signing_fragment) {
    lateinit var login: EditText
    lateinit var password: EditText
    val LOGIN_KEY = stringPreferencesKey("login")

    private var _binding: SigningFragmentBinding? = null
    private val binding: SigningFragmentBinding
        get() = _binding ?: throw RuntimeException()

    @SuppressLint("NewApi")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        debugging("SignInFragment onViewCreated")
        _binding = SigningFragmentBinding.bind(view)


        login = binding.loginInput1;
        password = binding.passwordInput1

        val sign_up_text: TextView = binding.signUpText

        requireActivity().onBackPressedDispatcher.addCallback(this) {
            debugging("Click to on board")
            findNavController().popBackStack(R.id.screen_onboard, false)
        }
        sign_up_text.setOnClickListener {
            findNavController().navigate(R.id.action_screen_login_to_screen_register)

        }

        val loginFlow: Flow<String> = requireContext().dataStore.data.map { preferences ->
            preferences[LOGIN_KEY] ?: ""
        }
        var login1 = ""
        lifecycleScope.launch {
            viewLifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                loginFlow.collect { login ->
                    if (login != "") {
                        login1=login
                    }
                }
            }
        }
        val sign_in_btn: Button = binding.signIn
        val args: SignInFragmentArgs by navArgs()

        sign_in_btn.setOnClickListener {

//            if (login.text.isNullOrBlank()) {
//                (activity as SingleActivity).showSnackBar("Enter login")
//                return@setOnClickListener
//            }
//            if (password.text.isNullOrBlank()) {
//                (activity as SingleActivity).showSnackBar("Enter password")
//                return@setOnClickListener
//            }
//           // val args: SignInFragmentArgs by navArgs()


//            if (args.ACCOUNT != null) {
//                if (login.text.toString() != login1
//                    ) {
//                        (activity as SingleActivity).showSnackBar("Login and password don't match")
//                        return@setOnClickListener
//
//                    }
//                    if (password.text.toString() != args.ACCOUNT!!.password
//                    ) {
//                        (activity as SingleActivity).showSnackBar("Login and password don't match")
//                        return@setOnClickListener
//
//                    }
            val action = SignInFragmentDirections.actionScreenLoginToScreenHome(
             ACCOUNT = args.ACCOUNT!!
            )
            findNavController().navigate(action)

            return@setOnClickListener

    }
        lifecycleScope.launch {
            viewLifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                loginFlow.collect { login ->
                    if (login != "") {
                        val greeting: TextView = binding.greetingText
                        greeting.text = "Welcome, " + login

                    }
                }
            }
        }


//        if (args.ACCOUNT != null && !args.ACCOUNT!!.login.isBlank()){
//            var txt: String? = "Welcome, "
//            txt = txt + login1 + " with password " + args.ACCOUNT!!.password + " with email " +
//                    args.ACCOUNT!!.email
//
//            val greeting: TextView = binding.greetingText
//            greeting.text = txt
//        }
    }
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
    override fun onPause() {
        super.onPause()
        debugging("SignInFragment - onPause")

    }

    override fun onResume() {
        super.onResume()
        debugging("SignInFragment - onResume")

    }
    override fun onStart() {
        super.onStart()
        debugging("SignInFragment - onStart")

    }

}