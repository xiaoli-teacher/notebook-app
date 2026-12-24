package com.example.myapplication1.viewmodel

import androidx.lifecycle.ViewModel
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.State

class HomeScreenViewModel : ViewModel() {
    // 用来保存布局模式，true表示网格布局，false表示列表布局
    private val _isGridLayout = mutableStateOf(true)  // 默认是网格布局
    val isGridLayout: Boolean get() = _isGridLayout.value

    // 切换布局模式
    fun toggleLayout() {
        _isGridLayout.value = !_isGridLayout.value
    }

}

