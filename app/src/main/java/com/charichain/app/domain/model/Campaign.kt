package com.charichain.app.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Campaign(
    val id: Int? = null,                 // ⬅️ boleh null saat create
    val title: String,
    val description: String,
    val imageUrl: String? = null,        // ⬅️ backend kadang null
    val goalAmount: Long,                // ⬅️ uang → pakai Long
    val collectedAmount: Long? = 0L,     // ⬅️ bisa null; default 0
    val status: String? = null,
    val ownerId: Int? = null
)
