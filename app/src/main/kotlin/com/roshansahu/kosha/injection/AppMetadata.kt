package com.roshansahu.kosha.injection

/** Real application metadata from the build config, provided by [AppModule]. */
data class AppMetadata(
    val appName: String,
    val versionCode: Int,
)
