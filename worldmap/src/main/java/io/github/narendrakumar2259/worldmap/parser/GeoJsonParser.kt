package io.github.narendrakumar2259.worldmap.parser

import io.github.narendrakumar2259.worldmap.model.Country
import org.json.JSONObject

object GeoJsonParser {

    fun parse(json: String): List<Country> {
        val countries = mutableListOf<Country>()
        val root = JSONObject(json)
        val features = root.getJSONArray("features")
        for (i in 0 until features.length()) {
            val feature = features.getJSONObject(i)
            val properties = feature.getJSONObject("properties")
            val countryName = properties.getString("ADMIN")
            val geometry = feature.getJSONObject("geometry")
            val geometryType = geometry.getString("type")
            when (geometryType) {
                "Polygon" -> {
                    val coordinates = geometry.getJSONArray("coordinates")
                    val ring = coordinates.getJSONArray(0)  // only first ring!
                    val countryCoordinates = mutableListOf<Pair<Double, Double>>()
                    for (k in 0 until ring.length()) {
                        val point = ring.getJSONArray(k)
                        countryCoordinates.add(Pair(point.getDouble(0), point.getDouble(1)))
                    }
                    countries.add(Country(countryName, countryCoordinates))
                }
                "MultiPolygon" -> {
                    val coordinates = geometry.getJSONArray("coordinates")
                    val countryCoordinates = mutableListOf<Pair<Double, Double>>()
                    for (j in 0 until coordinates.length()) {
                        val multiPolygon = coordinates.getJSONArray(j)
                        for (k in 0 until multiPolygon.length()) {
                            val polygon = multiPolygon.getJSONArray(k)
                            for (l in 0 until polygon.length()) {
                                val point = polygon.getJSONArray(l)
                                val longitude = point.getDouble(0)
                                val latitude = point.getDouble(1)
                                countryCoordinates.add(Pair(longitude, latitude))
                            }
                        }
                    }
                    countries.add(Country(name = countryName, coordinates = countryCoordinates))
                }
            }
        }

        return countries
    }
}