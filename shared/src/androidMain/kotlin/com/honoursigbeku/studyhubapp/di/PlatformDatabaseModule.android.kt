package com.honoursigbeku.studyhubapp.di

import android.content.Context
import com.honoursigbeku.studyhubapp.data.database.DatabaseFactory
import org.koin.core.module.Module
import org.koin.dsl.module

actual val platformDatabaseModule: Module = module {
    single { DatabaseFactory(get<Context>().applicationContext) }
}
