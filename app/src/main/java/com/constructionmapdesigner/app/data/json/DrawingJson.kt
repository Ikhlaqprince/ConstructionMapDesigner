package com.constructionmapdesigner.app.data.json
import org.json.JSONArray
import org.json.JSONObject

object DrawingJson {
    fun emptyDocument(projectType: String): String =
        JSONObject()
            .put("schemaVersion", 1)
            .put("projectType", projectType)
            .put("unit", "FEET")
            .put("elements", JSONArray())
            .toString()
}
