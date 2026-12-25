package com.honoursigbeku.studyhubapp

import android.app.Application
import com.honoursigbeku.studyhubapp.di.AndroidAppContainer

class StudyHubApplication : Application() {

    private var containerInstance: AndroidAppContainer? = null

    val appContainer: AndroidAppContainer
        get() = checkNotNull(containerInstance) { "StudyHubApplication container has not been initialized" }

    override fun onCreate() {
        super.onCreate()
        containerInstance = AndroidAppContainer(applicationContext)
    }

    override fun onTerminate() {
        containerInstance?.close()
        containerInstance = null
        super.onTerminate()
    }
}
