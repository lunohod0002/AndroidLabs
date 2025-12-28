package com.mobile.vedroid.kt.extensions

import android.app.Activity
import android.util.Log

fun Activity.debugging(message: String) {
    if (DEBUG) Log.d("${TAG}_${localClassName}", message)
}