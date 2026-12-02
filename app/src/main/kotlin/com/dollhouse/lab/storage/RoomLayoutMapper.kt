package com.dollhouse.lab.storage

import com.dollhouse.lab.model.Furniture
import com.dollhouse.lab.model.FurnitureType
import com.dollhouse.lab.model.Opening
import com.dollhouse.lab.model.RoomLayout
import com.dollhouse.lab.storage.proto.SavedFurniture
import com.dollhouse.lab.storage.proto.SavedFurnitureType
import com.dollhouse.lab.storage.proto.SavedOpening
import com.dollhouse.lab.storage.proto.SavedRoomLayout

private const val ROOM_LAYOUT_VERSION = 1

internal fun RoomLayout.toSaved(): SavedRoomLayout =
    SavedRoomLayout(
        width = width,
        depth = depth,
        height = height,
        door = door.toSaved(),
        window = window.toSaved(),
        furniture =
            furniture.map { item ->
                SavedFurniture(
                    id = item.id,
                    type =
                        when (item.type) {
                            FurnitureType.Rug -> SavedFurnitureType.SAVED_FURNITURE_TYPE_RUG
                            FurnitureType.Bed -> SavedFurnitureType.SAVED_FURNITURE_TYPE_BED
                            FurnitureType.Wardrobe ->
                                SavedFurnitureType.SAVED_FURNITURE_TYPE_WARDROBE
                        },
                    center_x = item.centerX,
                    center_z = item.centerZ,
                )
            },
        version = ROOM_LAYOUT_VERSION,
    )

private fun Opening.toSaved(): SavedOpening =
    SavedOpening(min_x = minX, min_y = minY, width = width, height = height)

internal fun SavedRoomLayout.toRoomLayout(): RoomLayout? {
    val door = door?.toOpening() ?: return null
    val window = window?.toOpening() ?: return null
    val loadedFurniture =
        furniture.mapNotNull { item ->
            val type =
                when (item.type) {
                    SavedFurnitureType.SAVED_FURNITURE_TYPE_UNSPECIFIED -> return@mapNotNull null
                    SavedFurnitureType.SAVED_FURNITURE_TYPE_RUG -> FurnitureType.Rug
                    SavedFurnitureType.SAVED_FURNITURE_TYPE_BED -> FurnitureType.Bed
                    SavedFurnitureType.SAVED_FURNITURE_TYPE_WARDROBE -> FurnitureType.Wardrobe
                }
            Furniture(item.id, type, item.center_x, item.center_z)
        }

    return try {
        RoomLayout(width, depth, height, door, window, loadedFurniture)
    } catch (_: IllegalArgumentException) {
        null
    }
}

private fun SavedOpening.toOpening(): Opening =
    Opening(minX = min_x, minY = min_y, width = width, height = height)
