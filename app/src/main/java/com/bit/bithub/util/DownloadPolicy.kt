package com.bit.bithub.util

import java.net.URI
import java.net.URISyntaxException

/**
 * Какие ссылки на APK Hub вообще согласен скачивать.
 *
 * Каталог (Supabase) — данные, а не доверенный источник: кто получил запись в `app_releases`,
 * может подставить любой `download_url`. Поэтому качаем только релизы репозиториев организации
 * `bit-Tecnologies` на GitHub. Новое приложение, выложенное в репозиторий организации, подходит
 * под правило автоматически — обновлять Hub при добавлении приложения не нужно.
 */
object DownloadPolicy {
    private const val HOST = "github.com"

    // /bit-Tecnologies/<repo>/releases/download/<tag>/<file>.apk — по одному сегменту, без «..» и %-кодов.
    private val pathRegex = Regex(
        """^/bit-Tecnologies/[A-Za-z0-9._-]+/releases/download/[A-Za-z0-9._+-]+/[A-Za-z0-9._+-]+\.apk$""",
        RegexOption.IGNORE_CASE,
    )

    fun isTrustedApkUrl(url: String?): Boolean {
        if (url.isNullOrBlank()) return false
        val uri = try {
            URI(url)
        } catch (_: URISyntaxException) {
            return false
        }
        if (!"https".equals(uri.scheme, ignoreCase = true)) return false
        if (uri.rawUserInfo != null) return false
        if (uri.port != -1) return false
        if (!HOST.equals(uri.host, ignoreCase = true)) return false
        if (uri.rawQuery != null || uri.rawFragment != null) return false
        val path = uri.rawPath ?: return false
        if (path.split('/').any { it == "." || it == ".." }) return false
        return pathRegex.matches(path)
    }
}
