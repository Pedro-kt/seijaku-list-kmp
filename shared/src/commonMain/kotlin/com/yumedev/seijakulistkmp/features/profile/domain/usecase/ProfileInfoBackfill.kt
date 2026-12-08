package com.yumedev.seijakulistkmp.features.profile.domain.usecase

object ProfileInfoBackfill {

    val DEFAULT_NAMES = setOf("Usuario Local", "Local User")

    data class ProfileInfo(
        val name: String,
        val about: String?,
        val updatedAt: Long
    )

    fun resolveUpload(local: ProfileInfo, remote: ProfileInfo): ProfileInfo? {
        if (local.updatedAt < remote.updatedAt) return null

        val localHasName = local.name.isNotBlank() && local.name !in DEFAULT_NAMES
        val name = if (localHasName) local.name else remote.name
        val about = local.about?.takeIf { it.isNotBlank() } ?: remote.about

        if (name == remote.name && about == remote.about) return null
        return ProfileInfo(name = name, about = about, updatedAt = local.updatedAt)
    }
}
