package com.example.siceboy.data.local

import android.app.Application
import com.example.siceboy.data.AppGraph

class SiceboyApp : Application() {

    override fun onCreate() {
        super.onCreate()
        AppGraph.init(this)
    }
}