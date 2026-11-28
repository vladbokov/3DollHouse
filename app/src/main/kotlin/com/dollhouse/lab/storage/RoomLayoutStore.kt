package com.dollhouse.lab.storage

import android.content.Context
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.dataStore
import com.dollhouse.lab.model.defaultRoomLayout

internal val Context.roomLayoutStore by
    dataStore(
        fileName = "room_layout.pb",
        serializer = RoomLayoutSerializer,
        corruptionHandler = ReplaceFileCorruptionHandler { defaultRoomLayout },
    )
