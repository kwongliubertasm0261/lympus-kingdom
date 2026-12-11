package com.Bikciku4.Vassax.data.sample

import com.Bikciku4.Vassax.R
import com.Bikciku4.Vassax.domain.model.SiteSpec

data class RuleCard(val spriteRes: Int, val titleRes: Int, val bodyRes: Int)

object SampleData {

    val sites: List<SiteSpec> = listOf(
        SiteSpec(0, R.string.site_one, 3, 4, 2, 3, 3),
        SiteSpec(1, R.string.site_two, 3, 4, 3, 4, 4),
        SiteSpec(2, R.string.site_three, 3, 5, 3, 4, 4),
        SiteSpec(3, R.string.site_four, 3, 5, 3, 5, 4),
        SiteSpec(4, R.string.site_five, 4, 5, 4, 5, 5),
        SiteSpec(5, R.string.site_six, 4, 5, 4, 6, 5),
        SiteSpec(6, R.string.site_seven, 4, 6, 4, 6, 5),
        SiteSpec(7, R.string.site_eight, 4, 6, 5, 6, 6)
    )

    val ruleCards: List<RuleCard> = listOf(
        RuleCard(R.drawable.sprite_1, R.string.rules_one_title, R.string.rules_one_body),
        RuleCard(R.drawable.sprite_5, R.string.rules_two_title, R.string.rules_two_body),
        RuleCard(R.drawable.sprite_2, R.string.rules_three_title, R.string.rules_three_body),
        RuleCard(R.drawable.sprite_4, R.string.rules_four_title, R.string.rules_four_body)
    )

    fun siteAt(index: Int): SiteSpec = sites[index.coerceIn(sites.indices)]
}
