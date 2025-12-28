package com.example.myapplication.model

import java.io.Serializable

data class Account (val login: String, val email: String,val password: String) : Serializable {}