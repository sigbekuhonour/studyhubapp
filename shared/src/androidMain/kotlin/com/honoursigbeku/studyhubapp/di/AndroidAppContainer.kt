package com.honoursigbeku.studyhubapp.di

import android.content.Context
import com.honoursigbeku.studyhubapp.data.database.DatabaseFactory

class AndroidAppContainer(context: Context) : AppContainer(
    databaseFactory = DatabaseFactory(context.applicationContext),
)
