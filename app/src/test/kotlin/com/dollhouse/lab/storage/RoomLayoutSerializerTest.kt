package com.dollhouse.lab.storage

import androidx.datastore.core.CorruptionException
import com.dollhouse.lab.model.defaultRoomLayout
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.InputStream
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class RoomLayoutSerializerTest {
    @Test
    fun `read and write preserve the moved bed`() = runBlocking {
        val layout = defaultRoomLayout.moveFurniture("bed", centerX = 1.5f, centerZ = 2f)
        val output = ByteArrayOutputStream()

        RoomLayoutSerializer.writeTo(layout, output)
        val restored = RoomLayoutSerializer.readFrom(output.toByteArray().inputStream())

        assertEquals(layout, restored)
    }

    @Test
    fun `truncated data is corrupt`() {
        assertThrows(CorruptionException::class.java) {
            runBlocking {
                val output = ByteArrayOutputStream()
                RoomLayoutSerializer.writeTo(defaultRoomLayout, output)
                val bytes = output.toByteArray()

                RoomLayoutSerializer.readFrom(
                    bytes.inputStream(offset = 0, length = bytes.size - 1)
                )
            }
        }
    }

    @Test
    fun `empty data is corrupt`() {
        assertThrows(CorruptionException::class.java) {
            runBlocking { RoomLayoutSerializer.readFrom(byteArrayOf().inputStream()) }
        }
    }

    @Test
    fun `reads the original layout bytes without a version field`() = runBlocking {
        // These bytes predate the explicit version field
        val bytes =
            ("0d0000404015000080401d00002040220f0d6666863f1d6666663f25000000402a140d6666663f15" +
                    "6666663f1d9a99993f250000803f32110a0372756710011d3333f33f259a99194032110a03626564" +
                    "10021dcdcc0c3f256666863f32160a0877617264726f626510031d9a991940259a99993e")
                .chunked(2)
                .map { it.toInt(16).toByte() }
                .toByteArray()

        assertEquals(defaultRoomLayout, RoomLayoutSerializer.readFrom(bytes.inputStream()))
    }

    @Test
    fun `disk read failure remains an IOException`() {
        val input =
            object : InputStream() {
                override fun read(): Int = throw IOException("Disk read failed")
            }

        val error =
            assertThrows(IOException::class.java) {
                runBlocking { RoomLayoutSerializer.readFrom(input) }
            }
        assertEquals(IOException::class.java, error.javaClass)
    }
}
