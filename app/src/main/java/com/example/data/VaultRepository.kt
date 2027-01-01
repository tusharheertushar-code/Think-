package com.example.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

class VaultRepository(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadSavedPacks(): List<ClipSeoPack> {
        val raw = prefs.getString(KEY_PACKS, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    val pack = fromJsonSafe(obj) ?: continue
                    add(pack)
                }
            }
        }.getOrDefault(emptyList())
    }

    fun savePack(pack: ClipSeoPack): List<ClipSeoPack> {
        val updated = listOf(pack) + loadSavedPacks().filterNot { it.id == pack.id }
        persist(updated)
        return updated
    }

    fun deletePack(id: String): List<ClipSeoPack> {
        val updated = loadSavedPacks().filterNot { it.id == id }
        persist(updated)
        return updated
    }

    fun loadCheckedSteps(): Set<String> =
        prefs.getStringSet(KEY_CHECKLIST, emptySet())?.toSet() ?: emptySet()

    fun toggleChecklistStep(stepId: String): Set<String> {
        val current = loadCheckedSteps().toMutableSet()
        if (!current.add(stepId)) current.remove(stepId)
        prefs.edit().putStringSet(KEY_CHECKLIST, current).apply()
        return current
    }

    fun resetChecklist(): Set<String> {
        prefs.edit().putStringSet(KEY_CHECKLIST, emptySet()).apply()
        return emptySet()
    }

    private fun persist(packs: List<ClipSeoPack>) {
        val array = JSONArray()
        for (p in packs) array.put(toJson(p))
        prefs.edit().putString(KEY_PACKS, array.toString()).apply()
    }

    private fun toJson(p: ClipSeoPack): JSONObject = JSONObject().apply {
        put("id", p.id)
        put("createdAtMillis", p.createdAtMillis)
        put("topic", p.topic)
        put("youtubeUrl", p.youtubeUrl)
        put("platform", p.platform.name)
        put("hookStyle", p.hookStyle.name)
        put("isSampleOutput", p.isSampleOutput)
        put("readinessScore", p.readinessScore)
        put("titles", JSONArray(p.titles))
        put("hookOpeners", JSONArray(p.hookOpeners))
        put("seoDescription", p.seoDescription)
        put("hashtags", JSONArray(p.hashtags))
        put("tags", JSONArray(p.tags))
        put("thumbnailTexts", JSONArray(p.thumbnailTexts))
        put(
            "clipBlueprints",
            JSONArray().apply {
                for (b in p.clipBlueprints) {
                    put(
                        JSONObject().apply {
                            put("label", b.label)
                            put("windowCue", b.windowCue)
                            put("spokenHook", b.spokenHook)
                            put("editCue", b.editCue)
                        },
                    )
                }
            },
        )
        put(
            "crossPlatformVariants",
            JSONArray().apply {
                for (v in p.crossPlatformVariants) {
                    put(
                        JSONObject().apply {
                            put("platform", v.platform.name)
                            put("caption", v.caption)
                            put("hashtags", JSONArray(v.hashtags))
                            put("idealLength", v.idealLength)
                            put("uploadTip", v.uploadTip)
                        },
                    )
                }
            },
        )
    }

    private fun fromJsonSafe(obj: JSONObject): ClipSeoPack? {
        val id = obj.optString("id").ifBlank { UUID.randomUUID().toString() }
        val topic = obj.optString("topic").trim()
        if (topic.isEmpty()) return null
        return ClipSeoPack(
            id = id,
            createdAtMillis = obj.optLong("createdAtMillis", 0L),
            topic = topic,
            youtubeUrl = obj.optString("youtubeUrl"),
            platform = runCatching { TargetPlatform.valueOf(obj.optString("platform")) }
                .getOrDefault(TargetPlatform.SHORTS),
            hookStyle = runCatching { HookStyle.valueOf(obj.optString("hookStyle")) }
                .getOrDefault(HookStyle.CURIOSITY),
            isSampleOutput = obj.optBoolean("isSampleOutput", true),
            readinessScore = obj.optInt("readinessScore", 0),
            titles = obj.optJSONArray("titles").toStringList(),
            hookOpeners = obj.optJSONArray("hookOpeners").toStringList(),
            clipBlueprints = obj.optJSONArray("clipBlueprints").toBlueprintList(),
            seoDescription = obj.optString("seoDescription"),
            hashtags = obj.optJSONArray("hashtags").toStringList(),
            tags = obj.optJSONArray("tags").toStringList(),
            thumbnailTexts = obj.optJSONArray("thumbnailTexts").toStringList(),
            crossPlatformVariants = obj.optJSONArray("crossPlatformVariants").toVariantList(),
        )
    }

    private fun JSONArray?.toStringList(): List<String> {
        if (this == null) return emptyList()
        return List(length()) { i -> optString(i) }.filter { it.isNotBlank() }
    }

    private fun JSONArray?.toBlueprintList(): List<ClipMomentBlueprint> {
        if (this == null) return emptyList()
        return buildList {
            for (i in 0 until length()) {
                val b = optJSONObject(i) ?: continue
                add(
                    ClipMomentBlueprint(
                        label = b.optString("label"),
                        windowCue = b.optString("windowCue"),
                        spokenHook = b.optString("spokenHook"),
                        editCue = b.optString("editCue"),
                    ),
                )
            }
        }
    }

    private fun JSONArray?.toVariantList(): List<PlatformPostVariant> {
        if (this == null) return emptyList()
        return buildList {
            for (i in 0 until length()) {
                val v = optJSONObject(i) ?: continue
                val platform = runCatching { TargetPlatform.valueOf(v.optString("platform")) }
                    .getOrDefault(TargetPlatform.SHORTS)
                add(
                    PlatformPostVariant(
                        platform = platform,
                        caption = v.optString("caption"),
                        hashtags = v.optJSONArray("hashtags").toStringList(),
                        idealLength = v.optString("idealLength"),
                        uploadTip = v.optString("uploadTip"),
                    ),
                )
            }
        }
    }

    companion object {
        private const val PREFS_NAME = "clipspark-vault"
        private const val KEY_PACKS = "saved_packs"
        private const val KEY_CHECKLIST = "retention_checklist"
    }
}
