package com.restu.ternakku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import com.restu.ternakku.ui.navigation.TernakNavGraph
import com.restu.ternakku.ui.theme.TernakTheme
import com.restu.ternakku.ui.viewmodel.AuthViewModel
import com.restu.ternakku.ui.viewmodel.HewanViewModel

class MainActivity : ComponentActivity() {

    private val factory by lazy { ViewModelFactory((application as TernakApplication).container) }
    private val authViewModel: AuthViewModel by viewModels { factory }
    private val hewanViewModel: HewanViewModel by viewModels { factory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TernakTheme {
                TernakNavGraph(authVm = authViewModel, hewanVm = hewanViewModel)
            }
        }
    }
}