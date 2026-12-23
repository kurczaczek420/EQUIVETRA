package pl.equivetra.app.data.local

import androidx.room.TypeConverter
import org.json.JSONArray
import org.json.JSONObject
import pl.equivetra.app.domain.model.ArenaObstacle
import pl.equivetra.app.domain.model.ObstacleKind

/** Serializes user-entered string lists without adding bundled records. */
class Converters {
    @TypeConverter
    fun fromStringList(values: List<String>): String =
        JSONArray().apply { values.forEach { put(it) } }.toString()

    @TypeConverter
    fun toStringList(value: String): List<String> {
        val array = JSONArray(value)
        return (0 until array.length()).map { array.getString(it) }
    }

    @TypeConverter
    fun fromArenaObstacles(values: List<ArenaObstacle>): String =
        JSONArray().apply {
            values.forEach { obstacle ->
                put(JSONObject()
                    .put("id", obstacle.id)
                    .put("kind", obstacle.kind.name)
                    .put("centerXRatio", obstacle.centerXRatio)
                    .put("centerYRatio", obstacle.centerYRatio)
                    .put("rotationDegrees", obstacle.rotationDegrees)
                    .put("widthCm", obstacle.widthCm)
                    .put("depthCm", obstacle.depthCm)
                    .put("heightCm", obstacle.heightCm ?: JSONObject.NULL)
                    .put("label", obstacle.label))
            }
        }.toString()

    @TypeConverter
    fun toArenaObstacles(value: String): List<ArenaObstacle> {
        val array = JSONArray(value)
        return (0 until array.length()).map { index ->
            val item = array.getJSONObject(index)
            ArenaObstacle(
                id = item.getString("id"),
                kind = ObstacleKind.valueOf(item.getString("kind")),
                centerXRatio = item.getDouble("centerXRatio"),
                centerYRatio = item.getDouble("centerYRatio"),
                rotationDegrees = item.getDouble("rotationDegrees"),
                widthCm = item.getInt("widthCm"),
                depthCm = item.getInt("depthCm"),
                heightCm = if (item.isNull("heightCm")) null else item.getInt("heightCm"),
                label = item.optString("label", "")
            )
        }
    }
}
