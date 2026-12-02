package community.flock.eco.workday.application.common.domain.model

object ImageContentType {
    /** What the bytes are, not what the upload claims: the image is served as this type. */
    fun of(data: ByteArray): String? {
        fun startsWith(vararg bytes: Int) = data.size >= bytes.size && bytes.indices.all { data[it] == bytes[it].toByte() }

        fun ascii(
            from: Int,
            text: String,
        ) = data.size >= from + text.length && String(data, from, text.length, Charsets.US_ASCII) == text
        return when {
            startsWith(0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A) -> "image/png"
            startsWith(0xFF, 0xD8, 0xFF) -> "image/jpeg"
            ascii(0, "GIF87a") || ascii(0, "GIF89a") -> "image/gif"
            ascii(0, "RIFF") && ascii(8, "WEBP") -> "image/webp"
            isSvg(data) -> "image/svg+xml"
            else -> null
        }
    }

    private fun isSvg(data: ByteArray): Boolean {
        val head = String(data, 0, minOf(data.size, 2048), Charsets.UTF_8).trimStart('\uFEFF', ' ', '\n', '\r', '\t')
        return head.startsWith("<") && Regex("<svg[\\s>]", RegexOption.IGNORE_CASE).containsMatchIn(head)
    }
}
