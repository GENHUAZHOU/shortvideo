package com.shortvideo.app.data.remote.dto

import kotlinx.serialization.Serializable

/** 后端一级分类（首页动态 Tab 数据源）。 */
@Serializable
data class CategoryDto(
    val id: Long,
    val name: String,
    val icon: String? = null,
    val sort: Int? = null,
)
