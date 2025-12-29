package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import androidx.activity.addCallback

import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.myapplication.databinding.OnboardFragmentBinding
import com.example.myapplication.fragments.SignInFragment
import com.example.myapplication.fragments.SignUpFragment
import com.mobile.vedroid.kt.extensions.debugging

class OnBoardFragment : Fragment (R.layout.onboard_fragment) {
    private var _binding: OnboardFragmentBinding? = null
    private val binding: OnboardFragmentBinding
        get() = _binding ?: throw RuntimeException()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = OnboardFragmentBinding.bind(view)
        debugging("OnBoardFragment - onViewCreated")


        binding.btnSignIn.setOnClickListener {
            findNavController().navigate(R.id.action_screen_on_board_to_login)

        }

        binding.btnSignUp.setOnClickListener {
            findNavController().navigate(R.id.action_screen_on_board_to_register)

        }
        binding.btnSettings.setOnClickListener {
            findNavController().navigate(R.id.action_screen_onboard_to_settingsFragment)

        }

    }
    override fun onPause() {
        super.onPause()
        debugging("OnBoardFragment - onPause")

    }

    override fun onResume() {
        super.onResume()
        debugging("OnBoardFragment - onResume")

    }
    override fun onStart() {
        super.onStart()
        debugging("OnBoardFragment - onStart")

    }
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }


}