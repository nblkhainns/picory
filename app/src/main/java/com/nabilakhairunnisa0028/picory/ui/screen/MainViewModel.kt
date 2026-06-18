package com.nabilakhairunnisa0028.picory.ui.screen

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nabilakhairunnisa0028.picory.model.Moment
import com.nabilakhairunnisa0028.picory.network.MomentApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainViewModel : ViewModel() {

    init {
        retrieveData()
    }

    private fun retrieveData() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val result = MomentApi.service.getMoments(
                    userEmail = "bilaaa.smiles@gmail.com"
                )
                Log.d("MainViewModel", "Success: $result")
            } catch (e: Exception) {
                Log.d("MainViewModel", "Failure: ${e.message}")
            }
        }
    }
}