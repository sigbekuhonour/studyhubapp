package com.honoursigbeku.studyhubapp

import android.app.Application
import com.honoursigbeku.studyhubapp.di.initKoin
import org.koin.android.ext.koin.androidContext

class StudyHubApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        initKoin {
            androidContext(this@StudyHubApplication)
        }
    }
}
