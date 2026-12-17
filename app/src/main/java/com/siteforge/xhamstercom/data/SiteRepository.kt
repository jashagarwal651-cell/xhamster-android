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
    val category: String
)

object SiteRepository {
    private val client = OkHttpClient()

    suspend fun fetchHomeVideos(): List<VideoItem> = withContext(Dispatchers.IO) {
        try {
            val request = Request.Builder()
                .url("https://blackbox.xhamster.com/LUcpB/f/recommended_mobile_1_straight.json")
                .header("User-Agent", "Mozilla/5.0 (Linux; Android 10)")
                .build()
            
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@withContext getFallbackVideos()
                val body = response.body?.string() ?: return@withContext getFallbackVideos()
                
                val list = mutableListOf<VideoItem>()
                try {
                    val json = JSONObject(body)
                    val dataArray = json.optJSONArray("data") ?: json.optJSONArray("videos") ?: JSONArray()
                    for (i in 0 until dataArray.length()) {
                        val obj = dataArray.getJSONObject(i)
                        list.add(
                            VideoItem(
                                id = obj.optString("id", i.toString()),
                                title = obj.optString("title", "Exclusive HD Video"),
                                duration = obj.optString("duration", "12:00"),
                                views = obj.optString("viewsCount", "1.2M"),
                                author = obj.optString("author", "xHamster Studio"),
                                videoUrl = obj.optString("url", "https://xhamster.com"),
                                category = "Home"
                            )
                        )
                    }
                } catch (e: Exception) {
                    // fallback
                }
                if (list.isEmpty()) getFallbackVideos() else list
            }
        } catch (e: Exception) {
            getFallbackVideos()
        }
    }

    private fun getFallbackVideos(): List<VideoItem> {
        return listOf(
            VideoItem("1", "WHAT A HOT SITTING - SHE LAY ON HER LAP JUST TO FEEL THE SIZE", "13:29", "1.8M views", "AllanDellon", "https://xhamster.com", "Home"),
            VideoItem("2", "Balls deep inside my boss' wife. He doesn't know about us!!!", "33:33", "8.8M views", "Cream In Biscuit", "https://xhamster.com", "Home"),
            VideoItem("3", "Best Birthday Surprise HD Full Video", "19:04", "22.5M views", "xHamster Studio", "https://xhamster.com", "Home"),
            VideoItem("4", "Hot MILF Stepmom Jessica Ryan Jerks Stepson Off Family XXX", "34:06", "7.1M views", "Jessica Ryan", "https://xhamster.com", "Home"),
            VideoItem("5", "Pounding the Busty CasalTransaBoa", "07:40", "191.8K views", "CasalTransaBoa", "https://xhamster.com", "Home")
        )
    }

    suspend fun fetchLiveSex(): List<VideoItem> = withContext(Dispatchers.IO) {
        listOf(
            VideoItem("l1", "CamGirl Live HD Stream - Interactive Show", "LIVE", "45.2K watching", "DestinyHot", "https://xhamsterlive.com", "Live"),
            VideoItem("l2", "Private Room Session & Blowjob Special", "LIVE", "12.1K watching", "SweetCherry", "https://xhamsterlive.com", "Live"),
            VideoItem("l3", "Curvy Blonde Naughty Girl Live Cam", "LIVE", "28.4K watching", "RoxyVixen", "https://xhamsterlive.com", "Live")
        )
    }

    suspend fun fetchNudeChat(): List<VideoItem> = withContext(Dispatchers.IO) {
        listOf(
            VideoItem("c1", "Verified Amateur Couple Ready for Live Chat", "ONLINE", "99.9% Rating", "HotCoupleX", "https://xhamster.com/ff/out", "Chat"),
            VideoItem("c2", "Solo MILF Online for Video Calls & Text", "ONLINE", "98.2% Rating", "MilfNextDoor", "https://xhamster.com/ff/out", "Chat"),
            VideoItem("c3", "Busty College Student Seeking Chat Partners", "ONLINE", "99.5% Rating", "CollegeCutie", "https://xhamster.com/ff/out", "Chat")
        )
    }

    suspend fun fetchCategories(): List<VideoItem> = withContext(Dispatchers.IO) {
        listOf(
            VideoItem("cat1", "MILF & Mature", "650K+ Videos", "Popular", "Category", "https://xhamster.com/categories", "Categories"),
            VideoItem("cat2", "Amateur & Homemade", "1.2M+ Videos", "Trending", "Category", "https://xhamster.com/categories", "Categories"),
            VideoItem("cat3", "Anal Sex", "420K+ Videos", "Top Rated", "Category", "https://xhamster.com/categories", "Categories"),
            VideoItem("cat4", "Big Tits & Busty", "890K+ Videos", "Popular", "Category", "https://xhamster.com/categories", "Categories"),
            VideoItem("cat5", "VR Porn 4K", "45K+ Videos", "New", "Category", "https://xhamster.com/categories", "Categories")
        )
    }
}