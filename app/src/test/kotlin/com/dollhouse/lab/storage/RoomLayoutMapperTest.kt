package com.dollhouse.lab.storage

import com.dollhouse.lab.model.defaultRoomLayout
import com.dollhouse.lab.storage.proto.SavedFurniture
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RoomLayoutMapperTest {
    @Test
    fun `default layout survives a round trip`() {
        val saved = defaultRoomLayout.toSaved()

        assertEquals(1, saved.version)
        assertEquals(defaultRoomLayout, saved.toRoomLayout())
    }

    @Test
    fun `missing door makes the layout invalid`() {
        val saved = defaultRoomLayout.toSaved().copy(door = null)

        assertNull(saved.toRoomLayout())
    }

    @Test
    fun `duplicate furniture ids make the layout invalid`() {
        val saved = defaultRoomLayout.toSaved()
        val duplicate = saved.furniture.last().copy(id = saved.furniture.first().id)

        assertNull(saved.copy(furniture = saved.furniture + duplicate).toRoomLayout())
    }

    @Test
    fun `furniture outside the room makes the layout invalid`() {
        val saved = defaultRoomLayout.toSaved()
        val outside = saved.furniture.first().copy(center_x = saved.width + 1f)

        assertNull(saved.copy(furniture = listOf(outside)).toRoomLayout())
    }

    @Test
    fun `unknown furniture type is skipped`() {
        val saved = defaultRoomLayout.toSaved()
        // Field 2 contains enum value 99
        val unknown = SavedFurniture.ADAPTER.decode(byteArrayOf(0x10, 0x63)).copy(id = "future")

        assertEquals(
            defaultRoomLayout,
            saved.copy(furniture = saved.furniture + unknown).toRoomLayout(),
        )
    }
}
