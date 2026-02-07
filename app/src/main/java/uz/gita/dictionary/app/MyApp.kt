package uz.gita.dictionary.app

import android.annotation.SuppressLint
import android.app.Application
import android.content.Context
import android.content.SharedPreferences

class MyApp : Application() {

    companion object{
        @SuppressLint("StaticFieldLeak")
        lateinit var context: Context
        lateinit var preferences: SharedPreferences
    }

    override fun onCreate() {
        super.onCreate()
        context = this
        preferences = getSharedPreferences("pref", Context.MODE_PRIVATE)
    }
}