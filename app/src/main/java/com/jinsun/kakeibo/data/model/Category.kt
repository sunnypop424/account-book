package com.jinsun.kakeibo.data.model

enum class Category(val label: String) {
    FOOD("식비"),
    LIVING("생활비"),
    OTHER("기타");

    companion object {
        fun fromName(name: String?): Category =
            entries.firstOrNull { it.name == name } ?: OTHER
    }
}
