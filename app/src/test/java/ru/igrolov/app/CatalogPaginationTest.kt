package ru.igrolov.app

import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test

class CatalogPaginationTest {
    private fun page(size:Int)=JSONObject().put("items",JSONObject().put("item",JSONArray().apply {
        repeat(size) {put(JSONObject().put("id",it))}
    }))
    @Test fun emptyAndShortPagesStopWithoutPaginationButFullPagesContinue() {
        assertFalse(CatalogPagination.hasNext(page(0),1))
        assertFalse(CatalogPagination.hasNext(page(30),1))
        assertTrue(CatalogPagination.hasNext(page(100),1))
    }
    @Test fun explicitPaginationKeepsShortIntermediatePagesButStopsAtEnd() {
        val root=page(30).put("result",JSONObject().put("total_pages",3))
        assertTrue(CatalogPagination.hasNext(root,1))
        assertFalse(CatalogPagination.hasNext(root,3))
        assertFalse(CatalogPagination.hasNext(page(0).put("result",JSONObject().put("total_pages",3)),1))
    }
    @Test fun alternativeResponseShapesAndInvalidPageCountsAreSupported() {
        val rows=JSONArray().apply {repeat(100) {put(it)}}
        assertTrue(CatalogPagination.hasNext(JSONObject().put("items",rows),1))
        assertTrue(CatalogPagination.hasNext(JSONObject().put("result",JSONObject().put("items",rows).put("total_pages",0)),1))
        assertFalse(CatalogPagination.hasNext(JSONObject().put("result",JSONObject().put("items",JSONArray())),1))
    }

    @Test fun localizedRoyalEditionSurvivesSearchAndEditionFiltering() {
        val root = JSONObject("""{"content":{"has_next_page":false,"items":[
            {"product_id":5688897,"name":[{"locale":"en-US","value":"Other title"},
            {"locale":"ru-RU","value":"Kingdom Come: Deliverance II Royal Edition КЛЮЧ STEAM СНГ + РФ"}]}
        ]}}""")
        val item = CatalogPagination.items(root).getJSONObject(0)
        val title = CatalogPagination.title(item)
        val game = "Kingdom Come: Deliverance II"
        assertEquals("5688897", CatalogPagination.productId(item))
        assertEquals("Key", ManualOfferClassifier.titleType(title, game))
        assertTrue(ManualContentRules.matchesSelectedSteamEdition(title, game, "$game Royal Edition"))
        assertFalse(CatalogPagination.hasNext(root, 1, 1))
        root.getJSONObject("content").put("has_next_page", true)
        assertTrue(CatalogPagination.hasNext(root, 1))
    }

    @Test fun legacyAndFallbackTitles() {
        val old = JSONObject("""{"id_goods":1234,"name":"Old title"}""")
        assertEquals("1234", CatalogPagination.productId(old))
        assertEquals("Old title", CatalogPagination.title(old))
        val english = JSONObject("""{"name":[{"locale":"ru-RU","value":""},{"locale":"en-US","value":"English"}]}""")
        assertEquals("English", CatalogPagination.title(english))
        assertEquals(0, CatalogPagination.items(JSONObject("""{"content":{"total_count":0}}""")).length())
    }

    @Test(expected = IllegalStateException::class)
    fun missingRowsAreNotReportedAsAnEmptySearch() {
        CatalogPagination.items(JSONObject("""{"content":{"total_count":11}}"""))
    }
}
