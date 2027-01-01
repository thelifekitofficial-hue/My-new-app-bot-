package com.animex.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue

class MainActivity : ComponentActivity() {

    private val vm: AnimeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AnimexTheme {
                val state by vm.state.collectAsState()
                AnimeHomeScreen(
                    state = state,
                    onQueryChange = vm::onQueryChange,
                    onSearch = vm::search,
                    onSelect = vm::select,
                    onDismissDetail = vm::clearSelection,
                    onFavorite = vm::markFavorite
                )
            }
        }
    }
}
