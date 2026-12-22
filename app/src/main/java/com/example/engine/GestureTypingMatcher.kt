package com.example.engine

import kotlin.math.hypot

/**
 * Lightweight geometric gesture typing matcher using squared Euclidean distance
 * against normalized QWERTY key coordinates. Bounded samples keep memory and CPU tiny.
 */
object GestureTypingMatcher {

    data class NormPoint(val x: Float, val y: Float)

    fun match(
        rawPoints: List<NormPoint>,
        languageCode: String,
        limit: Int = 3
    ): List<String> {
        if (rawPoints.size < 4) return emptyList()
        val start = rawPoints.first()
        val end = rawPoints.last()
        val totalLen = computePathLength(rawPoints)
        if (totalLen < 0.08f) return emptyList()

        val sampled = resample(rawPoints, 10)
        val candidates = MultilingualDictionary.getGestureCandidates(languageCode)
        val scored = ArrayList<Pair<String, Float>>(16)

        for (rawWord in candidates) {
            val word = rawWord.lowercase()
            if (word.length < 2) continue
            val firstCenter = KeyboardLayouts.qwertyKeyCenters[word.first()] ?: continue
            val lastCenter = KeyboardLayouts.qwertyKeyCenters[word.last()] ?: continue

            val startDist = distSq(start.x, start.y, firstCenter.first, firstCenter.second)
            val endDist = distSq(end.x, end.y, lastCenter.first, lastCenter.second)
            if (startDist > 0.09f || endDist > 0.09f) continue

            // Compare word letters sequentially against sampled gesture curve
            var curveScore = 0f
            val steps = word.length
            for (i in 0 until steps) {
                val c = word[i]
                val kc = KeyboardLayouts.qwertyKeyCenters[c] ?: continue
                val tIdx = ((i.toFloat() / (steps - 1).coerceAtLeast(1)) * (sampled.lastIndex))
                    .toInt()
                    .coerceIn(0, sampled.lastIndex)
                val p = sampled[tIdx]
                curveScore += distSq(p.x, p.y, kc.first, kc.second)
            }
            val avgScore = (curveScore / steps) + (startDist * 1.4f) + (endDist * 1.4f)
            if (avgScore < 0.14f) {
                val mapped = MultilingualDictionary.mapTransliteration(languageCode, rawWord)
                scored.add(mapped to avgScore)
            }
        }

        return scored
            .sortedBy { it.second }
            .map { it.first }
            .distinct()
            .take(limit)
    }

    private fun distSq(x1: Float, y1: Float, x2: Float, y2: Float): Float {
        val dx = x1 - x2
        val dy = y1 - y2
        return dx * dx + dy * dy
    }

    private fun computePathLength(pts: List<NormPoint>): Float {
        var len = 0f
        for (i in 1 until pts.size) {
            len += hypot(pts[i].x - pts[i - 1].x, pts[i].y - pts[i - 1].y)
        }
        return len
    }

    private fun resample(pts: List<NormPoint>, targetCount: Int): List<NormPoint> {
        if (pts.size <= targetCount) return pts
        val out = ArrayList<NormPoint>(targetCount)
        val step = (pts.size - 1).toFloat() / (targetCount - 1)
        for (i in 0 until targetCount) {
            val idx = (i * step).toInt().coerceIn(0, pts.lastIndex)
            out.add(pts[idx])
        }
        return out
    }
}
