package com.lichvannien.giapha.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

object ContentRepository {
    private var loaded = false
    var classicalPrayers: List<ClassicalPrayer> = emptyList()
        private set
    var modernPrayers: List<ModernPrayer> = emptyList()
        private set
    var guideGroups: List<GuideGroup> = emptyList()
        private set

    fun load(context: Context) {
        if (loaded) return
        classicalPrayers = loadClassical(context)
        modernPrayers = loadModern(context)
        guideGroups = loadGuides(context)
        loaded = true
    }

    private fun readAsset(context: Context, name: String): String {
        return context.assets.open(name).bufferedReader(Charsets.UTF_8).use { it.readText() }
    }

    private fun loadClassical(context: Context): List<ClassicalPrayer> {
        val root = JSONObject(readAsset(context, "vankhan.json"))
        val items = root.optJSONArray("items") ?: JSONArray()
        val result = ArrayList<ClassicalPrayer>()
        for (i in 0 until items.length()) {
            val o = items.optJSONObject(i) ?: continue
            val sections = ArrayList<ClassicalSection>()
            o.optJSONArray("sections")?.let { arr ->
                for (j in 0 until arr.length()) {
                    val s = arr.optJSONObject(j) ?: continue
                    sections.add(ClassicalSection(s.optString("heading", ""), s.optString("body", "")))
                }
            }
            result.add(
                ClassicalPrayer(
                    id = o.optInt("id", i + 1),
                    category = o.optString("category", ""),
                    title = o.optString("title", ""),
                    file = o.optString("file", ""),
                    intro = o.optString("intro", ""),
                    sections = sections,
                    fullText = o.optString("full_text", "")
                )
            )
        }
        return result
    }

    private fun loadModern(context: Context): List<ModernPrayer> {
        val arr = JSONArray(readAsset(context, "modern_prayers.json"))
        val result = ArrayList<ModernPrayer>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val off = o.optJSONObject("offeringsByRegion") ?: JSONObject()
            fun list(key: String): List<String> {
                val a = off.optJSONArray(key) ?: return emptyList()
                val l = ArrayList<String>()
                for (j in 0 until a.length()) l.add(a.optString(j))
                return l
            }
            result.add(
                ModernPrayer(
                    id = o.optString("id"),
                    daiSuMatch = o.optString("daiSuMatch", ""),
                    title = o.optString("title", ""),
                    subtitle = o.optString("subtitle", ""),
                    categoryBadge = o.optString("categoryBadge", ""),
                    bowRule = o.optString("bowRule", ""),
                    incenseCount = o.optString("incenseCount", ""),
                    offeringsBac = list("bac"),
                    offeringsTrung = list("trung"),
                    offeringsNam = list("nam")
                )
            )
        }
        return result
    }

    private fun loadGuides(context: Context): List<GuideGroup> {
        val root = JSONObject(readAsset(context, "offline_guides.json"))
        val groups = root.optJSONArray("groups") ?: JSONArray()
        val result = ArrayList<GuideGroup>()
        for (i in 0 until groups.length()) {
            val g = groups.optJSONObject(i) ?: continue
            val articles = ArrayList<GuideArticle>()
            g.optJSONArray("articles")?.let { arr ->
                for (j in 0 until arr.length()) {
                    val a = arr.optJSONObject(j) ?: continue
                    articles.add(GuideArticle(a.optString("title", ""), a.optString("body", "")))
                }
            }
            result.add(
                GuideGroup(
                    id = g.optString("id", "group-$i"),
                    title = g.optString("title", ""),
                    icon = g.optString("icon", "📜"),
                    articles = articles
                )
            )
        }
        return result
    }
}
