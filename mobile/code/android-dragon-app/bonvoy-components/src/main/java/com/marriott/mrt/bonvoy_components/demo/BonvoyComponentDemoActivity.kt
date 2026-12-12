package com.marriott.mrt.bonvoy_components.demo

import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity

class BonvoyComponentDemoActivity : AppCompatActivity() {

    private val viewModel: DemoViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            BuildUI(processIntent = viewModel::processIntent)
        }

        viewModel.observeEvents(lifecycle) {
            when (it) {
                is DemoEvent.ShowToast -> Toast.makeText(this, it.message, Toast.LENGTH_LONG).show()
            }
        }
    }
}
