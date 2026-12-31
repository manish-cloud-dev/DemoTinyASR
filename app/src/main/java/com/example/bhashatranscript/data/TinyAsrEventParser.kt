package com.example.bhashatranscript.data

import org.json.JSONArray
import org.json.JSONObject

data class TinyAsrEvents(
    val committedText: String = "",
    val partialText: String = "",
    val endOfUtterance: Boolean = false
)

object TinyAsrEventParser {
    fun parse(json: String): TinyAsrEvents {
        val events = try {
            JSONArray(json)
        } catch (_: Exception) {
            return TinyAsrEvents()
        }

        val committed = mutableListOf<String>()
        var partial = ""
        var eou = false

        for (index in 0 until events.length()) {
            val event = events.optJSONObject(index) ?: continue
            when (event.optString("type")) {
                "commit" -> appendWords(committed, event.optJSONArray("words"))
                "partial" -> {
                    val words = mutableListOf<String>()
                    appendWords(words, event.optJSONArray("open"))
                    appendWords(words, event.optJSONArray("tail"))
                    partial = words.joinToString(" ")
                }
                "eou" -> eou = true
            }
        }

        return TinyAsrEvents(
            committedText = committed.joinToString(" "),
            partialText = partial,
            endOfUtterance = eou
        )
    }

    private fun appendWords(target: MutableList<String>, words: JSONArray?) {
        if (words == null) return
        for (index in 0 until words.length()) {
            val item: JSONObject = words.optJSONObject(index) ?: continue
            val text = item.optString("text").trim()
            if (text.isNotEmpty()) target += text
        }
    }
}
