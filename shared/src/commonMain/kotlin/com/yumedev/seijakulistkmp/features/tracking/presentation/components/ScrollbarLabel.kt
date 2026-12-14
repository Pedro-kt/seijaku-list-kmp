package com.yumedev.seijakulistkmp.features.tracking.presentation.components

import androidx.compose.runtime.Composable
import com.yumedev.seijakulistkmp.core.domain.model.MediaType
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListEntry
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListSortOption
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.stringResource
import seijakulistkmp.shared.generated.resources.Res
import seijakulistkmp.shared.generated.resources.month_april
import seijakulistkmp.shared.generated.resources.month_august
import seijakulistkmp.shared.generated.resources.month_december
import seijakulistkmp.shared.generated.resources.month_february
import seijakulistkmp.shared.generated.resources.month_january
import seijakulistkmp.shared.generated.resources.month_july
import seijakulistkmp.shared.generated.resources.month_june
import seijakulistkmp.shared.generated.resources.month_march
import seijakulistkmp.shared.generated.resources.month_may
import seijakulistkmp.shared.generated.resources.month_november
import seijakulistkmp.shared.generated.resources.month_october
import seijakulistkmp.shared.generated.resources.month_september

private const val UNKNOWN_TOTAL = "?"
private const val NO_VALUE = "–"
private const val SHORT_MONTH_LENGTH = 3

fun scrollbarLabel(
    entry: MediaListEntry,
    sortOption: MediaListSortOption,
    monthNames: List<String>,
    timeZone: TimeZone = TimeZone.currentSystemDefault(),
): String = when (sortOption) {
    MediaListSortOption.TITLE -> titleInitial(entry.mediaInfo?.title)
    MediaListSortOption.SCORE -> formatScore(entry.score)
    MediaListSortOption.PROGRESS -> formatProgress(entry)
    MediaListSortOption.UPDATED_AT -> formatMonthYear(entry.updatedAt, monthNames, timeZone)
}

private fun titleInitial(title: String?): String {
    val initial = title?.trim()?.firstOrNull() ?: return NO_VALUE
    return if (initial.isLetter()) initial.uppercase() else "#"
}

private fun formatScore(score: Float?): String {
    if (score == null || score <= 0f) return NO_VALUE
    val tenths = kotlin.math.round(score * 10f).toInt()
    return if (tenths % 10 == 0) "${tenths / 10}" else "${tenths / 10}.${tenths % 10}"
}

private fun formatProgress(entry: MediaListEntry): String {
    val total = when (entry.mediaType) {
        MediaType.ANIME -> entry.mediaInfo?.totalEpisodes
        MediaType.MANGA -> entry.mediaInfo?.totalChapters
    }
    return "${entry.progress}/${total?.takeIf { it > 0 } ?: UNKNOWN_TOTAL}"
}

private fun formatMonthYear(epochMillis: Long, monthNames: List<String>, timeZone: TimeZone): String {
    val date = Instant.fromEpochMilliseconds(epochMillis).toLocalDateTime(timeZone).date
    val month = monthNames.getOrNull(date.monthNumber - 1)?.take(SHORT_MONTH_LENGTH) ?: date.monthNumber.toString()
    return "$month ${date.year}"
}

@Composable
fun rememberMonthNames(): List<String> = listOf(
    stringResource(Res.string.month_january),
    stringResource(Res.string.month_february),
    stringResource(Res.string.month_march),
    stringResource(Res.string.month_april),
    stringResource(Res.string.month_may),
    stringResource(Res.string.month_june),
    stringResource(Res.string.month_july),
    stringResource(Res.string.month_august),
    stringResource(Res.string.month_september),
    stringResource(Res.string.month_october),
    stringResource(Res.string.month_november),
    stringResource(Res.string.month_december),
)
