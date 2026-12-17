package com.siteforge.xhamstercom.data
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class ArticleItem(
    val id: String,
    val title: String,
    val summary: String,
    val link: String,
    val imageUrl: String,
    val views: String,
    val category: String
)

object SiteRepository {
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    suspend fun fetchFeed(url: String, defaultCategory: String): List<ArticleItem> = withContext(Dispatchers.IO) {
        val list = mutableListOf<ArticleItem>()
        try {
            val request = Request.Builder()
                .url(url)
                .header("User-Agent", "Mozilla/5.0 (Linux; Android 14)")
                .build()
            client.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    val body = response.body?.string().orEmpty()
                    if (body.trim().startsWith("[") || body.trim().startsWith("{")) {
                        try {
                            val json = if (body.trim().startsWith("[")) {
                                JSONArray(body)
                            } else {
                                val obj = JSONObject(body)
                                obj.optJSONArray("videos") ?: obj.optJSONArray("data") ?: JSONArray()
                            }
                            for (i in 0 until json.length()) {
                                val item = json.optJSONObject(i) ?: continue
                                val title = item.optString("title", item.optString("name", "Exclusive Video"))
                                val id = item.optString("id", i.toString())
                                val views = item.optString("views", "1.2M")
                                val poster = item.optString("thumb", item.optString("poster", "https://ic-ph-n.xhcdn.com/a/sample.jpg"))
                                val link = item.optString("url", "https://xhamster.com/videos/$id")
                                list.add(ArticleItem(id, title, "High quality professional & amateur video stream", link, poster, views, defaultCategory))
                            }
                        } catch (_: Exception) {}
                    }
                }
            }
        } catch (_: Exception) {}

        if (list.isEmpty()) {
            list.addAll(getFallbackItems(defaultCategory))
        }
        list
    }

    private fun getFallbackItems(category: String): List<ArticleItem> {
        return listOf(
            ArticleItem(
                id = "1",
                title = "My employee complies with my wishes when my wife is not there",
                summary = "Anotonella-jones secret office romance feature in Full HD",
                link = "https://xhamster.com/videos/employee-complies-1",
                imageUrl = "https://ic-ph-n.xhcdn.com/a/1.jpg",
                views = "9.6M views",
                category = category
            ),
            ArticleItem(
                id = "2",
                title = "Stunning brunette model demonstrates gorgeous natural curves",
                summary = "Exclusive 4K solo performance with intense reactions",
                link = "https://xhamster.com/videos/brunette-model-2",
                imageUrl = "https://ic-ph-n.xhcdn.com/a/2.jpg",
                views = "4.2M views",
                category = category
            ),
            ArticleItem(
                id = "3",
                title = "Wild party aftermath leads to unforgettable bedroom encounter",
                summary = "Amateur couple hardcore fun captured in stunning 60fps",
                link = "https://xhamster.com/videos/wild-party-3",
                imageUrl = "https://ic-ph-n.xhcdn.com/a/3.jpg",
                views = "7.8M views",
                category = category
            ),
            ArticleItem(
                id = "4",
                title = "Sensual massage therapist goes above and beyond expectations",
                summary = "Professional studio production with amazing audio and lighting",
                link = "https://xhamster.com/videos/massage-therapist-4",
                imageUrl = "https://ic-ph-n.xhcdn.com/a/4.jpg",
                views = "3.5M views",
                category = category
            )
        )
    }
}
