package com.controlederotas2.app.data.remote

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.Locale

object RodaCoopHtmlParser {

    private const val TABLE_ID = "ContentMain_gridPrefaturaRodacoop"
    private val tableIdRegex = Regex("""id\s*=\s*["']$TABLE_ID["']""", RegexOption.IGNORE_CASE)
    private val tableStartRegex = Regex("""<table\b[^>]*>""", RegexOption.IGNORE_CASE)
    private val tableEndRegex = Regex("""</table\s*>""", RegexOption.IGNORE_CASE)
    private val rowRegex = Regex(
        """<tr\b[^>]*class\s*=\s*["'][^"']*\brows\b[^"']*["'][^>]*>(.*?)</tr\s*>""",
        setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
    )
    private val cellRegex = Regex(
        """<td\b[^>]*>(.*?)</td\s*>""",
        setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
    )
    private val tagRegex = Regex("""<[^>]*>""", RegexOption.DOT_MATCHES_ALL)
    private val inputTagRegex = Regex("""<input\b[^>]*>""", RegexOption.IGNORE_CASE)
    private val attributeRegex = Regex(
        """([a-zA-Z_:][-a-zA-Z0-9_:.]*)\s*=\s*(?:"([^"]*)"|'([^']*)'|([^\s"'>]+))"""
    )
    private val approveHandleRegex = Regex(
        """AprovaViagemFaturamento\s*\(\s*(\d+)\s*,\s*(\d+)\s*\)"""
    )
    private val viewHandleRegex = Regex(
        """VisualizarViagemFaturamento\s*\(\s*(\d+)\s*\)"""
    )
    private val entityRegex = Regex("""&(#x[0-9a-fA-F]+|#\d+|[a-zA-Z]+);""")
    private val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.US)

    private val namedEntities = mapOf(
        "nbsp" to " ",
        "amp" to "&",
        "lt" to "<",
        "gt" to ">",
        "quot" to "\"",
        "apos" to "'",
        "ordm" to "º",
        "ordf" to "ª",
        "deg" to "°",
        "ccedil" to "ç",
        "Ccedil" to "Ç",
        "atilde" to "ã",
        "Atilde" to "Ã",
        "otilde" to "õ",
        "Otilde" to "Õ",
        "aacute" to "á",
        "Aacute" to "Á",
        "agrave" to "à",
        "Agrave" to "À",
        "acirc" to "â",
        "Acirc" to "Â",
        "eacute" to "é",
        "Eacute" to "É",
        "ecirc" to "ê",
        "Ecirc" to "Ê",
        "iacute" to "í",
        "Iacute" to "Í",
        "oacute" to "ó",
        "Oacute" to "Ó",
        "ocirc" to "ô",
        "Ocirc" to "Ô",
        "uacute" to "ú",
        "Uacute" to "Ú",
        "uuml" to "ü",
        "Uuml" to "Ü"
    )

    fun parseTrips(html: String): List<PortalTrip> {
        val table = extractTable(html) ?: return emptyList()
        return rowRegex.findAll(table).mapNotNull { match ->
            parseRow(match.groupValues[1])
        }.toList()
    }

    fun parseHiddenInputs(html: String): Map<String, String> {
        val result = LinkedHashMap<String, String>()
        inputTagRegex.findAll(html).forEach { match ->
            val attrs = parseAttributes(match.value)
            val type = attrs["type"]?.trim()?.lowercase(Locale.US)
            if (type == "hidden") {
                val name = attrs["name"]?.takeIf { it.isNotBlank() } ?: return@forEach
                val value = decodeEntities(attrs["value"] ?: "")
                result[name] = value
            }
        }
        return result
    }

    private fun extractTable(html: String): String? {
        val startMatch = tableStartRegex.findAll(html).firstOrNull { tag ->
            tableIdRegex.containsMatchIn(tag.value)
        } ?: return null
        val contentStart = startMatch.range.last + 1
        val end = tableEndRegex.find(html, contentStart) ?: return html.substring(contentStart)
        return html.substring(contentStart, end.range.first)
    }

    private fun parseRow(rowHtml: String): PortalTrip? {
        val cells = cellRegex.findAll(rowHtml).map { it.groupValues[1] }.toList()
        if (cells.size < 34) return null

        val actionCell = cells[0]
        val portalHandle = approveHandleRegex.find(actionCell)?.groupValues?.get(1)?.toLongOrNull()
            ?: viewHandleRegex.find(actionCell)?.groupValues?.get(1)?.toLongOrNull()
            ?: approveHandleRegex.find(rowHtml)?.groupValues?.get(1)?.toLongOrNull()
            ?: viewHandleRegex.find(rowHtml)?.groupValues?.get(1)?.toLongOrNull()
            ?: return null

        val date = parseDate(cellText(cells[10])) ?: return null
        val routeNumber = cellText(cells[9])
        val situacao = cellText(cells[2])
        val kilometers = parseNumber(cellText(cells[17])) ?: return null
        val stopsValue = parseNumber(cellText(cells[18])) ?: return null
        val stops = stopsValue.toInt().takeIf { it.toDouble() == stopsValue } ?: return null
        val total = parseNumber(cellText(cells[33])) ?: return null
        val domFeriado = parseNumber(cellText(cells[25]))
        val incentive = parseNumber(cellText(cells[26]))

        return PortalTrip(
            date = date,
            routeNumber = routeNumber,
            portalHandle = portalHandle,
            situacao = situacao,
            kilometers = kilometers,
            stops = stops,
            total = total,
            domFeriado = domFeriado,
            incentive = incentive,
            quinzena = cellText(cells[3]).ifEmpty { null },
            operacao = cellText(cells[4]).ifEmpty { null },
            tipoViagem = cellText(cells[11]).ifEmpty { null },
            apuradoEm = cellText(cells[16]).ifEmpty { null }
        )
    }

    private fun cellText(rawCell: String): String {
        val withoutTags = tagRegex.replace(rawCell, " ")
        return decodeEntities(withoutTags)
            .replace('\u00A0', ' ')
            .replace(Regex("""\s+"""), " ")
            .trim()
    }

    private fun parseAttributes(tag: String): Map<String, String> {
        val attrs = HashMap<String, String>()
        attributeRegex.findAll(tag).forEach { match ->
            val name = match.groupValues[1].lowercase(Locale.US)
            val value = match.groupValues[2]
                .ifEmpty { match.groupValues[3] }
                .ifEmpty { match.groupValues[4] }
            if (!attrs.containsKey(name)) {
                attrs[name] = value
            }
        }
        return attrs
    }

    internal fun parseNumber(raw: String): Double? {
        val cleaned = raw.replace("\u00A0", " ").trim()
        if (cleaned.isEmpty() || cleaned == "-") return null
        val value = cleaned.replace("R$", "").replace(" ", "")
        val sign = when {
            value.startsWith("-") -> "-"
            value.startsWith("+") -> "+"
            else -> ""
        }
        val unsigned = value.removePrefix("-").removePrefix("+")
        if (unsigned.isEmpty()) return null
        val normalized = when {
            unsigned.contains(',') -> {
                if (!BRAZILIAN_DECIMAL_REGEX.matches(unsigned)) return null
                unsigned.replace(".", "").replace(",", ".")
            }
            unsigned.contains('.') -> {
                if (!BRAZILIAN_THOUSANDS_REGEX.matches(unsigned)) return null
                unsigned.replace(".", "")
            }
            else -> {
                if (!PLAIN_DIGITS_REGEX.matches(unsigned)) return null
                unsigned
            }
        }
        return (sign + normalized).toDoubleOrNull()
    }

    private val PLAIN_DIGITS_REGEX = Regex("""\d+""")
    private val BRAZILIAN_THOUSANDS_REGEX = Regex("""\d{1,3}(\.\d{3})+""")
    private val BRAZILIAN_DECIMAL_REGEX = Regex("""(\d{1,3}(\.\d{3})+|\d+),\d+""")

    private fun parseDate(raw: String): LocalDate? {
        val text = raw.trim().substringBefore(' ')
        return try {
            LocalDate.parse(text, dateFormatter)
        } catch (e: DateTimeParseException) {
            null
        }
    }

    internal fun decodeEntities(value: String): String =
        entityRegex.replace(value) { match ->
            val token = match.groupValues[1]
            when {
                token.startsWith("#x", ignoreCase = true) -> {
                    token.removePrefix("#x").removePrefix("#X").toIntOrNull(16)
                        ?.let { String(Character.toChars(it)) }
                        ?: match.value
                }
                token.startsWith("#") -> {
                    token.removePrefix("#").toIntOrNull()
                        ?.let { String(Character.toChars(it)) }
                        ?: match.value
                }
                else -> namedEntities[token] ?: match.value
            }
        }
}
