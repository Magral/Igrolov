package ru.igrolov.app

import org.json.JSONArray
import org.json.JSONObject

/** Digiseller search2 returns localized titles in content, older responses used items/result. */
object CatalogPagination {
    fun items(root: JSONObject): JSONArray {
        val content = root.optJSONObject("content")
        val result = root.optJSONObject("result")
        return content?.optJSONArray("items")
            ?: root.optJSONObject("items")?.optJSONArray("item")
            ?: root.optJSONArray("items") ?: result?.optJSONArray("items")
            ?: if (content?.optInt("total_count", -1) == 0 || result?.optInt("total", -1) == 0)
                JSONArray() else error("Неполный ответ каталога Plati")
    }

    fun productId(item: JSONObject): String = item.optString("product_id")
        .ifBlank { item.optString("id") }.ifBlank { item.optString("id_goods") }

    fun title(item: JSONObject): String {
        val names = item.optJSONArray("name") ?: return (item.opt("name") as? String).orEmpty().trim()
        val translations = (0 until names.length()).mapNotNull { names.optJSONObject(it) }
            .filter { it.optString("value").isNotBlank() }
        val preferred = translations.firstOrNull { it.optString("locale").equals("ru-RU", true) }
            ?: translations.firstOrNull { it.optString("locale").equals("en-US", true) }
            ?: translations.firstOrNull()
        return preferred?.optString("value").orEmpty().trim()
    }

    fun hasNext(root: JSONObject, page: Int, pageSize: Int = 100): Boolean {
        val count = items(root).length()
        if (count == 0) return false
        val metadata = root.optJSONObject("content") ?: root.optJSONObject("result")
        if (metadata?.has("has_next_page") == true && !metadata.isNull("has_next_page"))
            return metadata.getBoolean("has_next_page")
        val totalPages = metadata?.optInt("total_pages", 0) ?: 0
        return if (totalPages > 0) page < totalPages else count >= pageSize
    }
}
