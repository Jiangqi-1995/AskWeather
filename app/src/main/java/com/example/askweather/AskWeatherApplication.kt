package com.example.askweather

import android.annotation.SuppressLint
import android.app.Application
import android.content.Context

class AskWeatherApplication: Application() {
    companion object{
        const val TOKEN = "xz6ZP9t96B2Dmgki"
        @SuppressLint("StaticFieldLeak")
        lateinit var context: Context
    }
    override fun onCreate(){
        super.onCreate()
        context = applicationContext
    }

}