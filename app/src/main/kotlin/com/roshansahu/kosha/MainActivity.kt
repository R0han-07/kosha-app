package com.roshansahu.kosha

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
<<<<<<< HEAD
=======
import com.roshansahu.kosha.R
>>>>>>> fd02cef (feat(PH-01-03): slice 1 components C-01..C-08 (state models, composables, previews))
import dagger.hilt.android.AndroidEntryPoint

/**
 * Composition root activity. PH-00-02 wires Hilt; the NavHost with 44
 * destinations arrives with PH-00-06.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(text = stringResource(R.string.app_name))
            }
        }
    }
}
