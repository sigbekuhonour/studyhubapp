package com.honoursigbeku.studyhubapp.di

class IosBootstrapHelper {
    suspend fun verifyWorkspaceBootstrap(): String {
        val appContainer = IosAppContainer()
        return try {
            appContainer.verifyBootstrapStatus()
        } finally {
            appContainer.close()
        }
    }
}
