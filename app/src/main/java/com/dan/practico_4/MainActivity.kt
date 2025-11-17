package com.dan.practico_4

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import com.dan.practico_4.ui.theme.Practico_4Theme
import com.dan.practico_4.vm.RoutesViewModel

class MainActivity : ComponentActivity() {

    private val vm: RoutesViewModel by viewModels()
    private var hasLocationPermission by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val launcher = registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted -> hasLocationPermission = granted }

        val fineGranted = ContextCompat.checkSelfPermission(
            this, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (!fineGranted) {
            launcher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        } else {
            hasLocationPermission = true
        }

        setContent {
            Practico_4Theme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    AppRoot(
                        vm = vm,
                        hasLocationPermission = hasLocationPermission
                    )
                }
            }
        }
    }
}
