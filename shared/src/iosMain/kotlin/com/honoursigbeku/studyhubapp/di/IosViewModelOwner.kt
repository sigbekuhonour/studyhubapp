package com.honoursigbeku.studyhubapp.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.viewmodel.CreationExtras
import kotlin.reflect.KClass

class IosViewModelOwner<T : ViewModel> internal constructor(
    viewModelClass: KClass<T>,
    createViewModel: () -> T,
) {
    private val viewModelStore = ViewModelStore()

    val viewModel: T = ViewModelProvider.create(
        store = viewModelStore,
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <VM : ViewModel> create(modelClass: KClass<VM>, extras: CreationExtras): VM =
                createViewModel() as VM
        },
    )[viewModelClass]

    fun clear() {
        viewModelStore.clear()
    }
}
