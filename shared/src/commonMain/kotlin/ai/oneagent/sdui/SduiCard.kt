package ai.oneagent.sdui

import kotlinx.serialization.json.*

/** Typed card variants the agent can emit via tool responses */
sealed class SduiCard {
    data class Checklist(
        val title: String,
        val items: List<CheckItem>
    ) : SduiCard()

    data class FileList(
        val directory: String,
        val entries: List<FileEntry>,
        val count: Int
    ) : SduiCard()

    data class StorageInfo(
        val totalGB: String,
        val freeGB: String,
        val usedGB: String
    ) : SduiCard()

    data class OperationResult(
        val success: Boolean,
        val message: String,
        val detail: String? = null
    ) : SduiCard()

    data class PlainText(val text: String) : SduiCard()
}

data class CheckItem(val label: String, var checked: Boolean = false)

data class FileEntry(
    val name: String,
    val path: String,
    val isDir: Boolean,
    val sizeBytes: Long
)

/**
 * Parses agent/tool response content into a typed [SduiCard].
 * Falls back to [SduiCard.PlainText] if content isn't structured JSON.
 */
object SduiParser {

    fun parse(content: String, toolName: String? = null): SduiCard {
        if (content.isBlank()) return SduiCard.PlainText(content)

        // Try to find JSON object in content (agent may prepend text)
        val jsonStr = extractJson(content) ?: return SduiCard.PlainText(content)

        return try {
            val json = Json.parseToJsonElement(jsonStr).jsonObject
            when {
                json["uiType"]?.jsonPrimitive?.content == "CHECKLIST" -> parseChecklist(json)
                json.containsKey("entries") -> parseFileList(json)
                json.containsKey("totalGB") -> parseStorageInfo(json)
                json.containsKey("moved")   -> parseOperationResult(json, "Moved ${json["moved"]} file(s)")
                json.containsKey("newPath") -> parseOperationResult(json, "Renamed successfully")
                json.containsKey("content") -> SduiCard.PlainText(json["content"]?.jsonPrimitive?.content ?: content)
                json["success"]?.jsonPrimitive?.booleanOrNull == false ->
                    SduiCard.OperationResult(false, json["error"]?.jsonPrimitive?.content ?: "Failed")
                else -> SduiCard.PlainText(content)
            }
        } catch (e: Exception) {
            SduiCard.PlainText(content)
        }
    }

    private fun extractJson(text: String): String? {
        val start = text.indexOf('{')
        val end = text.lastIndexOf('}')
        if (start == -1 || end == -1 || end < start) return null
        return text.substring(start, end + 1)
    }

    private fun parseChecklist(json: JsonObject): SduiCard.Checklist {
        val title = json["title"]?.jsonPrimitive?.content ?: "Checklist"
        val items = json["items"]?.jsonArray?.map { element ->
            CheckItem(label = element.jsonPrimitive.content)
        } ?: emptyList()
        return SduiCard.Checklist(title, items)
    }

    private fun parseFileList(json: JsonObject): SduiCard.FileList {
        val dir = json["directory"]?.jsonPrimitive?.content ?: ""
        val count = json["count"]?.jsonPrimitive?.intOrNull ?: 0
        val entries = json["entries"]?.jsonArray?.map { el ->
            val obj = el.jsonObject
            FileEntry(
                name      = obj["name"]?.jsonPrimitive?.content ?: "",
                path      = obj["path"]?.jsonPrimitive?.content ?: "",
                isDir     = obj["isDir"]?.jsonPrimitive?.booleanOrNull ?: false,
                sizeBytes = obj["size"]?.jsonPrimitive?.longOrNull ?: 0L
            )
        } ?: emptyList()
        return SduiCard.FileList(dir, entries, count)
    }

    private fun parseStorageInfo(json: JsonObject) = SduiCard.StorageInfo(
        totalGB = json["totalGB"]?.jsonPrimitive?.content ?: "?",
        freeGB  = json["freeGB"]?.jsonPrimitive?.content ?: "?",
        usedGB  = json["usedGB"]?.jsonPrimitive?.content ?: "?"
    )

    private fun parseOperationResult(json: JsonObject, defaultMsg: String): SduiCard.OperationResult {
        val success = json["success"]?.jsonPrimitive?.booleanOrNull ?: false
        val msg = if (success) defaultMsg else json["error"]?.jsonPrimitive?.content ?: "Failed"
        return SduiCard.OperationResult(success, msg)
    }
}
