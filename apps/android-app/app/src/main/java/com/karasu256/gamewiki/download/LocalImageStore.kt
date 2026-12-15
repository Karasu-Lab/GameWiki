package com.karasu256.gamewiki.download

import android.content.Context
import java.io.File
import java.net.URI

class LocalImageStore private constructor(
    private val root: File,
) {
    fun existing(url: String): File? = fileFor(url)?.takeIf { it.isFile }

    fun write(url: String, bytes: ByteArray) {
        val target = checkNotNull(fileFor(url)) { "Unsupported url: $url" }
        target.parentFile?.mkdirs()
        val partial = File(target.parentFile, "${target.name}.part")
        partial.writeBytes(bytes)
        check(partial.renameTo(target)) { "Failed to store $url" }
    }

    private fun fileFor(url: String): File? {
        val uri = runCatching { URI(url) }.getOrNull() ?: return null
        val host = uri.host ?: return null
        val segments = uri.path.orEmpty().split('/').filter { it.isNotEmpty() }
        if (segments.isEmpty() || segments.any { it == "." || it == ".." }) return null
        return File(File(root, host), segments.joinToString(File.separator))
    }

    companion object {
        private const val DIRECTORY = "downloaded_images"

        @Volatile
        private var instance: LocalImageStore? = null

        fun of(context: Context): LocalImageStore = instance ?: synchronized(this) {
            instance ?: LocalImageStore(
                File(
                    context.applicationContext.filesDir,
                    DIRECTORY
                )
            ).also { instance = it }
        }
    }
}
