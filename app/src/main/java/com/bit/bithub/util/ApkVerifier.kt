package com.bit.bithub.util

import android.content.Context
import android.os.Build
import android.util.Log
import java.io.File

/**
 * Сверка скачанного APK с записью каталога перед установкой.
 * Значения ожидаемого пакета берутся из каталога (`apps.package_name`), поэтому при добавлении
 * нового приложения Hub обновлять не нужно.
 */
object ApkVerifier {
    private const val TAG = "bit_hub_updater"

    /** Чистая проверка без Android: пакет внутри APK должен точно совпасть с ожидаемым. Пустое ожидание = отказ. */
    fun packageMatches(actual: String?, expected: String?): Boolean {
        if (actual.isNullOrBlank() || expected.isNullOrBlank()) return false
        return actual == expected
    }

    fun archivePackageName(context: Context, file: File): String? {
        return try {
            val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.getPackageArchiveInfo(
                    file.absolutePath,
                    android.content.pm.PackageManager.PackageInfoFlags.of(0L),
                )
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getPackageArchiveInfo(file.absolutePath, 0)
            }
            info?.packageName
        } catch (e: Exception) {
            Log.e(TAG, "[Verifier] Failed to read package name: ${e.message}")
            null
        }
    }

    /** true — можно ставить. При несовпадении (или если пакет не читается) файл удаляется. */
    fun verifyOrDelete(context: Context, file: File, expectedPackage: String?): Boolean {
        val actual = archivePackageName(context, file)
        if (packageMatches(actual, expectedPackage)) return true
        Log.e(TAG, "[Verifier] Package mismatch: apk=$actual, catalog=$expectedPackage. File deleted.")
        file.delete()
        return false
    }
}
