package com.lvsaber.bilitv.data

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SiteRecommendationsTest {
    private fun parse(items: String, code: Int = 0) =
        BiliApiClient.parseSiteRecommendations(JSONObject("""{"code":$code,"data":{"item":[$items]}}"""))

    @Test fun onlyVideoCardsAreParsed() {
        val video = parse("""{"goto":"live","bvid":"other"},{},{"id":123,"bvid":"BV1","owner":{"name":"UP"}}""").single()
        assertEquals("BV1", video.bvid)
        assertEquals(123L, video.aid)
        assertEquals("UP", video.author)
    }

    @Test fun emptyFeed() = assertTrue(parse("").isEmpty())

    @Test fun riskControlIgnoresPayload() = assertTrue(parse("""{"bvid":"BV1"}""", -352).isEmpty())
}
