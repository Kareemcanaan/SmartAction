package com.smartaction.app.domain.model

enum class IntentCategory {
    NAVIGATION,
    SHOPPING,
    CODING,
    GENERAL;

    companion object {
        fun fromString(value: String): IntentCategory {
            return when (value.trim().uppercase()) {
                "NAVIGATION" -> NAVIGATION
                "SHOPPING" -> SHOPPING
                "CODING" -> CODING
                else -> GENERAL
            }
        }
    }
}
