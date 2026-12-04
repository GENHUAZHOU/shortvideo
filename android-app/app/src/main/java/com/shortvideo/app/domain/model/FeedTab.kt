package com.shortvideo.app.domain.model

/**
 * 首页视频流 Tab。
 * 关注为客户端固定流；分类 Tab 由后端 /api/categories 一级分类动态下发。
 */
data class FeedTab(
    val key: String,
    val name: String,
    val categoryId: Long? = null,
) {
    companion object {
        val FOLLOWING = FeedTab(key = "following", name = "关注")
        val RECOMMEND = FeedTab(key = "recommend", name = "推荐")

        /** 接口不可用时的兜底 Tab 列表。 */
        val defaults = listOf(FOLLOWING, RECOMMEND)
    }
}
