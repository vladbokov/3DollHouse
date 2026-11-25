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
    if (!listOf(width, depth, height).all { it.isFinite() && it > 0f }) return null

    val door = door?.toOpening() ?: return null
    val window = window?.toOpening() ?: return null
    val furnitureIds = mutableSetOf<String>()
    val loadedFurniture = mutableListOf<Furniture>()
    for (item in furniture) {
        val type =
            when (item.type) {
                SavedFurnitureType.SAVED_FURNITURE_TYPE_UNSPECIFIED -> continue
                SavedFurnitureType.SAVED_FURNITURE_TYPE_RUG -> FurnitureType.Rug
                SavedFurnitureType.SAVED_FURNITURE_TYPE_BED -> FurnitureType.Bed
                SavedFurnitureType.SAVED_FURNITURE_TYPE_WARDROBE -> FurnitureType.Wardrobe
            }
        if (!item.center_x.isFinite() || !item.center_z.isFinite()) return null
        if (!furnitureIds.add(item.id)) return null

        loadedFurniture.add(Furniture(item.id, type, item.center_x, item.center_z))
    }

    return RoomLayout(width, depth, height, door, window, loadedFurniture)
}

private fun SavedOpening.toOpening(): Opening? {
    if (!listOf(min_x, min_y, width, height).all { it.isFinite() }) return null
    return Opening(minX = min_x, minY = min_y, width = width, height = height)
}
