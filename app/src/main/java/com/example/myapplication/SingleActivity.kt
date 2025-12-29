package com.example.myapplication

import android.os.Bundle
import android.widget.Toast
import com.example.myapplication.R

import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.add
import androidx.fragment.app.commit
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavController
import androidx.navigation.Navigation
import androidx.navigation.findNavController
import com.example.myapplication.OnBoardFragment
import com.example.myapplication.databinding.ActivityBinding
import com.example.myapplication.fragments.HomeFragment
import com.example.myapplication.fragments.SignInFragment
import com.example.myapplication.fragments.SignUpFragment
import com.google.android.material.snackbar.Snackbar
import com.mobile.vedroid.kt.extensions.debugging
import kotlinx.coroutines.launch


class SingleActivity : AppCompatActivity (R.layout.activity) {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        debugging("SingleActivity - onStart")

        enableEdgeToEdge()  // reed https://developer.android.com/develop/ui/views/layout/edge-to-edge
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.nav_host_fragment)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }
    
    fun showSnackBar (message : String ){
        Snackbar.make(findViewById(R.id.nav_host_fragment), message, Snackbar.LENGTH_LONG).show()
    }

    fun showToast (message : String ){
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }
}