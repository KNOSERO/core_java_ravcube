package com.ravcube.jcube.lib.stream.domain

import com.ravcube.jcube.lib.stream.common.StreamCapacityExceededException
import java.util.Collections

class Subscription private constructor(
    val resourceName: String,
    val resourceIds: Set<String>
) {
    fun accepts(name: String, id: String): Boolean =
        resourceName == name && id in resourceIds

    companion object {
        @JvmStatic
        fun create(name: String, ids: Collection<String>, maxIds: Int): Subscription {
            require(maxIds > 0) { "maxIds must be greater than zero" }
            if (ids.size > maxIds) {
                throw StreamCapacityExceededException(
                    "Maximum number of ids per stream subscription is $maxIds"
                )
            }

            val resourceName = requireStreamText(name, "resourceName")
            val resourceIds = Collections.unmodifiableSet(
                ids.map { id -> requireStreamText(id, "resourceId") }.toSet()
            )
            require(resourceIds.isNotEmpty()) { "resourceIds must not be empty" }
            return Subscription(resourceName, resourceIds)
        }
    }
}

internal fun requireStreamText(value: String, name: String): String {
    require(value.isNotBlank()) { "$name must not be blank" }
    return value
}
