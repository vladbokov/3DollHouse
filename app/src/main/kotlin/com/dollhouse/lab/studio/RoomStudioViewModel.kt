package com.dollhouse.lab.studio

import android.util.Log
import androidx.datastore.core.DataStore
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.dollhouse.lab.model.RoomLayout
import com.dollhouse.lab.model.defaultRoomLayout
import com.dollhouse.lab.storage.roomLayoutStore
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal class RoomStudioViewModel(private val store: DataStore<RoomLayout>) : ViewModel() {
    private val _layout = MutableStateFlow<RoomLayout?>(null)
    val layout = _layout.asStateFlow()

    init {
        viewModelScope.launch {
            _layout.value =
                try {
                    store.data.first()
                } catch (error: IOException) {
                    Log.e(TAG, "Could not read the room layout", error)
                    defaultRoomLayout
                }
        }
    }

    fun moveFurniture(id: String, centerX: Float, centerZ: Float) {
        _layout.update { it?.moveFurniture(id, centerX, centerZ) }
    }

    fun resetLayout() {
        _layout.value = defaultRoomLayout
        saveLayout()
    }

    fun saveLayout() {
        val snapshot = _layout.value ?: return
        viewModelScope.launch {
            try {
                store.updateData { snapshot }
            } catch (error: IOException) {
                Log.e(TAG, "Could not save the room layout", error)
            }
        }
    }

    companion object {
        private const val TAG = "RoomStudioViewModel"

        val Factory = viewModelFactory {
            initializer {
                val application = checkNotNull(this[APPLICATION_KEY])
                RoomStudioViewModel(application.applicationContext.roomLayoutStore)
            }
        }
    }
}
