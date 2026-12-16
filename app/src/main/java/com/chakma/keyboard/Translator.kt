package com.chakma.keyboard

import android.content.Context

class Translator(private val dict: Map<String, String>) {

    private val maxWords = dict.keys.maxOfOrNull { it.split(" ").size } ?: 1
    private val punct = setOf('।', ',', '?', '!', '.')

    private sealed class Tok {
        data class Word(val s: String) : Tok()
        data class Space(val s: String) : Tok()
        data class Punct(val c: Char) : Tok()
    }

    private fun tokenize(text: String): List<Tok> {
        val out = mutableListOf<Tok>()
        var i = 0
        while (i < text.length) {
            val c = text[i]
            when {
                c.isWhitespace() -> {
                    val st = i
                    while (i < text.length && text[i].isWhitespace()) i++
                    out.add(Tok.Space(text.substring(st, i)))
                }
                c in punct -> { out.add(Tok.Punct(c)); i++ }
                else -> {
                    val st = i
                    while (i < text.length && !text[i].isWhitespace() && text[i] !in punct) i++
                    out.add(Tok.Word(text.substring(st, i)))
                }
            }
        }
        return out
    }

    fun translate(text: String): String {
        val toks = tokenize(text)
        val sb = StringBuilder()
        var i = 0
        while (i < toks.size) {
            val t = toks[i]
            if (t is Tok.Word) {
                var matched = false
                for (n in maxWords downTo 1) {
                    val words = mutableListOf<String>()
                    var j = i
                    var end = i
                    while (j < toks.size && words.size < n) {
                        val x = toks[j]
                        if (x is Tok.Word) { words.add(x.s); end = j }
                        else if (x !is Tok.Space) break
                        j++
                    }
                    if (words.size == n) {
                        val hit = dict[words.joinToString(" ")]
                        if (hit != null) {
                            sb.append(hit)
                            i = end + 1
                            matched = true
                            break
                        }
                    }
                }
                if (!matched) { sb.append(t.s); i++ }
            } else {
                when (t) {
                    is Tok.Space -> sb.append(t.s)
                    is Tok.Punct -> sb.append(if (t.c == '।') '.' else t.c)
                    else -> {}
                }
                i++
            }
        }
        return sb.toString()
    }

    companion object {
        fun fromAssets(ctx: Context): Translator {
            val map = LinkedHashMap<String, String>()
            ctx.assets.open("dictionary.tsv").bufferedReader(Charsets.UTF_8).useLines { lines ->
                lines.forEach { raw ->
                    val line = raw.trim()
                    if (line.isEmpty() || line.startsWith("#")) return@forEach
                    val parts = line.split("|")
                    if (parts.size >= 2) {
                        map[parts[0].trim().replace(Regex("\\s+"), " ")] = parts[1].trim()
                    }
                }
            }
            return Translator(map)
        }
    }
}
