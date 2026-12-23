package com.honoursigbeku.studyhubapp.di

import com.honoursigbeku.studyhubapp.data.database.DatabaseFactory

class IosAppContainer : AppContainer(
    databaseFactory = DatabaseFactory(),
)
