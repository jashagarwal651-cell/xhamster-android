package com.siteforge.xhamstercom.data
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject

data class VideoItem(
    val id: String,
    val title: String,
    val duration: String,
    val views: String,
    val author: String,
    val videoUrl: String,
    val thumbnailUrl: String
)

class SiteRepository {
    private val client = OkHttpClient()

    suspend fun fetchFeed(): List<VideoItem> = withContext(Dispatchers.IO) {
        val fallback = getFallbackVideos()
        try {
            val request = Request.Builder()
                .url("https://blackbox.xhamster.com/LUcpB/f/recommended_mobile_1_straight.json")
                .header("User-Agent", "Mozilla/5.0 (Linux; Android 10)")
                .build()
            
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@withContext fallback
                val bodyString = response.body?.string() ?: return@withContext fallback
                
                val list = mutableListOf<VideoItem>()
                try {
                    val json = JSONObject(bodyString)
                    val dataArray = json.optJSONArray("data") ?: json.optJSONArray("videos") ?: JSONArray()
                    
                    for (i in 0 until dataArray.length()) {
                        val item = dataArray.optJSONObject(i) ?: continue
                        val title = item.optString("title", "Exclusive Video")
                        val id = item.optString("id", i.toString())
                        val duration = item.optString("duration_formatted", "10:00")
                        val views = item.optString("views_formatted", "1.2M views")
                        val author = item.optString("author_name", item.optString("channel", "xHamster Creator"))
                        val url = item.optString("url", "https://xhamster.com")
                        val thumb = item.optJSONObject("image")?.optString("src") 
                            ?: item.optString("thumbURL", "https://ic.phncdn.com/videos/2023/default.jpg")
                        
                        list.add(VideoItem(id, title, duration, views, author, url, thumb))
                    }
                } catch (e: Exception) {
                    // parsing failed, use fallback
                }
                
                if (list.isNotEmpty()) list else fallback
            }
        } catch (e: Exception) {
            fallback
        }
    }

    private fun getFallbackVideos(): List<VideoItem> {
        return listOf(
            VideoItem("1", "Daydreaming About My Little Step D Danny Dirt", "10:12", "595.3K views", "Danny Dirt", "https://xhamster.com", "https://ic.phncdn.com/videos/1.jpg"),
            VideoItem("2", "Private Society sex party (Kansas City)", "08:12", "3.5M views", "Private Society", "https://xhamster.com", "https://ic.phncdn.com/videos/2.jpg"),
            VideoItem("3", "Stepsis Shares Cock with Her Best Friend", "10:12", "561.2K views", "Juniper Ren", "https://xhamster.com", "https://ic.phncdn.com/videos/3.jpg"),
            VideoItem("4", "Surprise Fuck for Cheating Step Mom - Brianna Beach", "07:49", "2.4M views", "Brianna Beach", "https://xhamster.com", "https://ic.phncdn.com/videos/4.jpg"),
            VideoItem("5", "We Almost Got Caught... I Fucked My Neighbor", "07:03", "1.1M views", "Lovescape", "https://xhamster.com", "https://ic.phncdn.com/videos/5.jpg")
        )
    }
}
