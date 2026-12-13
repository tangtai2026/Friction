package com.tt.friction.data

/** 一件反复发生的烦心事。 */
data class FrictionItem(
    val id: Long,
    val title: String,
    val category: String,
    val defaultMinutes: Int,
    val automatable: Boolean,
    val createdAt: Long,
)

/** 一次实际发生。 */
data class FrictionLog(
    val id: Long,
    val itemId: Long,
    val minutes: Int,
    val occurredAt: Long,
)

/** 新建 / 编辑事项时表单里的内容。 */
data class ItemDraft(
    val title: String,
    val category: String,
    val defaultMinutes: Int,
    val automatable: Boolean,
)

val CATEGORIES = listOf("工作", "沟通", "家务", "数据处理", "其他")
