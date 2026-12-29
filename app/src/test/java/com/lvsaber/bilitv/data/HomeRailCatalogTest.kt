package com.lvsaber.bilitv.data

import org.junit.Assert.assertEquals
import org.junit.Test

class HomeRailCatalogTest {
    @Test
    fun previousDefaultsUpgradeOnceAndCustomOrderSurvives() {
        val defaults = HomeRailCatalog.defaultKeys
        assertEquals(defaults, HomeRailCatalog.normalizeOrder(defaults.drop(1)))
        val custom = defaults.drop(1).reversed()
        val migrated = HomeRailCatalog.normalizeOrder(custom)
        assertEquals(custom + HomeRailCatalog.SITE_KEY, migrated)
        assertEquals(migrated, HomeRailCatalog.normalizeOrder(migrated))
    }

    @Test
    fun normalizeOrderKeepsKnownOrderAndAppendsNewRails() {
        assertEquals(
            listOf("music", "featured", "site_recommend", "all_ranking", "animation", "dance", "game", "knowledge", "life", "food", "digital") +
                ChannelCatalog.keys.filterNot { it in ChannelCatalog.legacyHomeKeys },
            HomeRailCatalog.normalizeOrder(listOf("music", "featured", "music", "unknown")),
        )
    }

    @Test
    fun newChannelsHomeRailsAreHiddenByDefaultAndRankingIsThird() {
        val settings = AppSettings()
        val visible = ChannelCatalog.homeRails(settings)
        assertEquals(BrowseSource.ALL_SITE_RECOMMEND, visible[0].source)
        assertEquals("featured", visible[1].key)
        assertEquals("all_ranking", visible[2].key)
        assertEquals(ChannelCatalog.legacyHomeKeys.toSet() + setOf("site_recommend", "featured", "all_ranking"), visible.map { it.key }.toSet())
        assertEquals(BrowseSource.ALL_RANKING, visible[2].source)
    }
}
