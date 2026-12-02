package com.dollhouse.lab.storage

import androidx.datastore.core.CorruptionException
import androidx.datastore.core.Serializer
import com.dollhouse.lab.model.RoomLayout
import com.dollhouse.lab.model.defaultRoomLayout
import com.dollhouse.lab.storage.proto.SavedRoomLayout
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream

internal object RoomLayoutSerializer : Serializer<RoomLayout> {
    override val defaultValue: RoomLayout = defaultRoomLayout

    override suspend fun readFrom(input: InputStream): RoomLayout {
        // Disk errors must not look like corruption
        val bytes = input.readBytes()
        val saved =
            try {
                SavedRoomLayout.ADAPTER.decode(bytes)
            } catch (e: IOException) {
                throw CorruptionException("Cannot decode the saved room", e)
            }
        return saved.toRoomLayout() ?: throw CorruptionException("The saved room is invalid")
    }

    override suspend fun writeTo(t: RoomLayout, output: OutputStream) {
        output.write(SavedRoomLayout.ADAPTER.encode(t.toSaved()))
    }
}
