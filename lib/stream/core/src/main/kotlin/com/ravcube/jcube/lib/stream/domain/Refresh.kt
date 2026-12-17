package com.ravcube.jcube.lib.stream.domain

data class Refresh(
    val resourceName: String,
    val resourceId: String,
    val version: Long
) {
    init {
        requireStreamText(resourceName, "resourceName")
        requireStreamText(resourceId, "resourceId")
        require(version >= 0) { "version must not be negative" }
    }
}
