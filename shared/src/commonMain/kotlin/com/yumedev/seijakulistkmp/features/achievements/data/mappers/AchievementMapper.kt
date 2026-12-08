package com.yumedev.seijakulistkmp.features.achievements.data.mappers

import com.yumedev.seijakulistkmp.features.achievements.data.local.entities.AchievementEntity
import com.yumedev.seijakulistkmp.features.achievements.domain.models.Achievement
import com.yumedev.seijakulistkmp.features.achievements.domain.models.AchievementRequirement
import com.yumedev.seijakulistkmp.features.achievements.domain.models.AchievementTier
import kotlinx.datetime.Instant
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

private val json = Json { ignoreUnknownKeys = true }

fun AchievementEntity.toDomain(): Achievement {
    return Achievement(
        id = id,
        categoryId = categoryId,
        nameKey = nameKey,
        descriptionKey = descriptionKey,
        iconName = iconName,
        shapeName = shapeName,
        tier = AchievementTier.valueOf(tier),
        points = points,
        isSecret = isSecret,
        isTemporal = isTemporal,
        temporalStartDate = temporalStartDate?.let { Instant.parse(it) },
        temporalEndDate = temporalEndDate?.let { Instant.parse(it) },
        requirement = parseRequirement(requirementJson),
        order = order
    )
}

fun AchievementEntity.toDomainOrNull(): Achievement? = runCatching { toDomain() }.getOrNull()

fun List<AchievementEntity>.toDomainList(): List<Achievement> = mapNotNull { it.toDomainOrNull() }

fun Achievement.toEntity(): AchievementEntity {
    return AchievementEntity(
        id = id,
        categoryId = categoryId,
        nameKey = nameKey,
        descriptionKey = descriptionKey,
        iconName = iconName,
        shapeName = shapeName,
        tier = tier.name,
        points = points,
        isSecret = isSecret,
        isTemporal = isTemporal,
        temporalStartDate = temporalStartDate?.toString(),
        temporalEndDate = temporalEndDate?.toString(),
        requirementJson = serializeRequirement(requirement),
        order = order
    )
}

fun parseRequirement(jsonString: String): AchievementRequirement {
    val jsonElement = json.parseToJsonElement(jsonString)
    val jsonObject = jsonElement.jsonObject

    return when (val type = jsonObject["type"]?.jsonPrimitive?.content) {
        "counter" -> {
            val metric = jsonObject["metric"]?.jsonPrimitive?.content ?: ""
            val target = jsonObject["target"]?.jsonPrimitive?.int ?: 0
            AchievementRequirement.Counter(
                metric = AchievementRequirement.Metric.valueOf(metric.uppercase()),
                target = target
            )
        }
        "diversity" -> {
            val metric = jsonObject["metric"]?.jsonPrimitive?.content ?: ""
            val target = jsonObject["target"]?.jsonPrimitive?.int ?: 0
            AchievementRequirement.Diversity(
                metric = AchievementRequirement.DiversityMetric.valueOf(metric.uppercase()),
                target = target
            )
        }
        "special_media" -> {
            val mediaIds = jsonObject["mediaIds"]?.jsonArray?.map { it.jsonPrimitive.int } ?: emptyList()
            val condition = jsonObject["condition"]?.jsonPrimitive?.content ?: "any"
            AchievementRequirement.SpecialMedia(
                mediaIds = mediaIds,
                condition = AchievementRequirement.MediaCondition.valueOf(condition.uppercase())
            )
        }
        "multi_condition" -> {
            val operator = jsonObject["operator"]?.jsonPrimitive?.content ?: "AND"
            val conditions = jsonObject["conditions"]?.jsonArray?.map { conditionJson ->
                val condObj = conditionJson.jsonObject
                val metric = condObj["metric"]?.jsonPrimitive?.content ?: ""
                val target = condObj["target"]?.jsonPrimitive?.int ?: 0
                AchievementRequirement.Condition(
                    metric = AchievementRequirement.Metric.valueOf(metric.uppercase()),
                    target = target
                )
            } ?: emptyList()
            AchievementRequirement.MultiCondition(
                conditions = conditions,
                operator = AchievementRequirement.Operator.valueOf(operator)
            )
        }
        else -> throw IllegalArgumentException("Unknown requirement type: $type")
    }
}

fun serializeRequirement(requirement: AchievementRequirement): String {
    return when (requirement) {
        is AchievementRequirement.Counter -> {
            """{"type":"counter","metric":"${requirement.metric.name.lowercase()}","target":${requirement.target}}"""
        }
        is AchievementRequirement.Diversity -> {
            """{"type":"diversity","metric":"${requirement.metric.name.lowercase()}","target":${requirement.target}}"""
        }
        is AchievementRequirement.SpecialMedia -> {
            val mediaIdsJson = requirement.mediaIds.joinToString(",")
            """{"type":"special_media","mediaIds":[$mediaIdsJson],"condition":"${requirement.condition.name.lowercase()}"}"""
        }
        is AchievementRequirement.MultiCondition -> {
            val conditionsJson = requirement.conditions.joinToString(",") { condition ->
                """{"type":"counter","metric":"${condition.metric.name.lowercase()}","target":${condition.target}}"""
            }
            """{"type":"multi_condition","operator":"${requirement.operator.name}","conditions":[$conditionsJson]}"""
        }
    }
}
