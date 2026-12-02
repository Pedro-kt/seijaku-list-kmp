package com.yumedev.seijakulistkmp.features.tracking.data.remote

class AniListRateLimitedException : Exception("AniList rate limit exceeded after retries")

class AniListNetworkException(cause: Throwable) : Exception(cause.message, cause)

class AniListLookupException(message: String) : Exception(message)
