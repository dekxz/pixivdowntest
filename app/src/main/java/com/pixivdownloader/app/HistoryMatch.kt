package com.pixivdownloader.app

/**
 * Decides whether a history line is the same download as the one being requested.
 * Artworks are compared by id, so "/en/", a missing "www.", "?query" etc. don't matter.
 */
object HistoryMatch {

    /** Lines are "<url>|<identifier>", where the identifier may contain more "|" (e.g. "Image|JPEG|q95"). */
    private fun normalise(identifier: String) = identifier.split('|').joinToString("|") { it.trim().lowercase() }

    fun matches(line: String, url: String, identifier: String): Boolean {
        val entry = line.trim().removePrefix("\uFEFF")
        val wanted = Utils.extractArtworkId(url) ?: return false
        if (Utils.extractArtworkId(entry.substringBefore('|')) != wanted) return false
        // a bare URL with no format counts as downloaded
        return '|' !in entry || normalise(entry.substringAfter('|')) == normalise(identifier)
    }
}
