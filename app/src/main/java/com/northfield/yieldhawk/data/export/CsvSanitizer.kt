package com.northfield.yieldhawk.data.export

object CsvSanitizer {

    private val dangerousPrefixes = setOf('=', '+', '-', '@', '\t', '\r')

    fun sanitizeCell(raw: String): String {
        val cleaned = raw.replace("\n", " ").replace("\r", " ")
        val firstChar = cleaned.firstOrNull()
        val neutralized =
            if (firstChar != null && firstChar in dangerousPrefixes) {
                "'$cleaned"
            } else {
                cleaned
            }
        val escapedQuotes = neutralized.replace("\"", "\"\"")
        return "\"$escapedQuotes\""
    }

    fun sanitizeRow(cells: List<String>): String = cells.joinToString(",") { sanitizeCell(it) }
}
