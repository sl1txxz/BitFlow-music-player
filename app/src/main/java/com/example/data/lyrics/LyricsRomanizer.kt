package com.example.data.lyrics

/**
 * Zero-dependency offline lyric transliterator / romanizer supporting:
 * - Korean Hangul (Revised Romanization)
 * - Japanese Hiragana & Katakana (Hepburn)
 * - Cyrillic (standard Latin transliteration)
 * - Greek (standard Latin transliteration)
 * - Arabic (basic phonetic Latin transliteration)
 */
object LyricsRomanizer {

    private val HANGUL_INITIALS = arrayOf(
        "g", "kk", "n", "d", "tt", "r", "m", "b", "pp",
        "s", "ss", "", "j", "jj", "ch", "k", "t", "p", "h"
    )
    private val HANGUL_MEDIALS = arrayOf(
        "a", "ae", "ya", "yae", "eo", "e", "yeo", "ye", "o", "wa",
        "wae", "oe", "yo", "u", "wo", "we", "wi", "yu", "eu", "ui", "i"
    )
    private val HANGUL_FINALS = arrayOf(
        "", "k", "k", "ks", "n", "nj", "nh", "t", "l", "lk", "lm", "lb",
        "ls", "lt", "lp", "lh", "m", "p", "ps", "t", "t", "ng", "t", "t", "k", "t", "p", "h"
    )

    private val KANA_DIGRAPHS = mapOf(
        "きゃ" to "kya", "きゅ" to "kyu", "きょ" to "kyo",
        "ぎゃ" to "gya", "ぎゅ" to "gyu", "ぎょ" to "gyo",
        "しゃ" to "sha", "しゅ" to "shu", "しょ" to "sho",
        "じゃ" to "ja", "じゅ" to "ju", "じょ" to "jo",
        "ちゃ" to "cha", "ちゅ" to "chu", "ちょ" to "cho",
        "にゃ" to "nya", "にゅ" to "nyu", "にょ" to "nyo",
        "ひゃ" to "hya", "ひゅ" to "hyu", "ひょ" to "hyo",
        "びゃ" to "bya", "びゅ" to "byu", "びょ" to "byo",
        "ぴゃ" to "pya", "ぴゅ" to "pyu", "ぴょ" to "pyo",
        "みゃ" to "mya", "みゅ" to "myu", "みょ" to "myo",
        "りゃ" to "rya", "りゅ" to "ryu", "りょ" to "ryo",
        "ふぁ" to "fa", "ふぃ" to "fi", "ふぇ" to "fe", "ふぉ" to "fo",
        "てぃ" to "ti", "でぃ" to "di", "うぃ" to "wi", "うぇ" to "we", "うぉ" to "wo"
    )

    private val KANA_SINGLES = mapOf(
        'あ' to "a", 'い' to "i", 'う' to "u", 'え' to "e", 'お' to "o",
        'か' to "ka", 'き' to "ki", 'く' to "ku", 'け' to "ke", 'こ' to "ko",
        'が' to "ga", 'ぎ' to "gi", 'ぐ' to "gu", 'げ' to "ge", 'ご' to "go",
        'さ' to "sa", 'し' to "shi", 'す' to "su", 'せ' to "se", 'そ' to "so",
        'ざ' to "za", 'じ' to "ji", 'ず' to "zu", 'ぜ' to "ze", 'ぞ' to "zo",
        'た' to "ta", 'ち' to "chi", 'つ' to "tsu", 'て' to "te", 'と' to "to",
        'だ' to "da", 'ぢ' to "ji", 'づ' to "zu", 'で' to "de", 'ど' to "do",
        'な' to "na", 'に' to "ni", 'ぬ' to "nu", 'ね' to "ne", 'の' to "no",
        'は' to "ha", 'ひ' to "hi", 'ふ' to "fu", 'へ' to "he", 'ほ' to "ho",
        'ば' to "ba", 'び' to "bi", 'ぶ' to "bu", 'べ' to "be", 'ぼ' to "bo",
        'ぱ' to "pa", 'ぴ' to "pi", 'ぷ' to "pu", 'ぺ' to "pe", 'ぽ' to "po",
        'ま' to "ma", 'み' to "mi", 'む' to "mu", 'め' to "me", 'も' to "mo",
        'や' to "ya", 'ゆ' to "yu", 'よ' to "yo",
        'ら' to "ra", 'り' to "ri", 'る' to "ru", 'れ' to "re", 'ろ' to "ro",
        'わ' to "wa", 'を' to "wo", 'ん' to "n",
        'ぁ' to "a", 'ぃ' to "i", 'ぅ' to "u", 'ぇ' to "e", 'ぉ' to "o",
        'ゃ' to "ya", 'ゅ' to "yu", 'ょ' to "yo", 'ー' to "-",
        '。' to ".", '、' to ",", '！' to "!", '？' to "?"
    )

    private val CYRILLIC_MAP = mapOf(
        'а' to "a", 'б' to "b", 'в' to "v", 'г' to "g", 'д' to "d",
        'е' to "e", 'ё' to "yo", 'ж' to "zh", 'з' to "z", 'и' to "i",
        'й' to "y", 'к' to "k", 'л' to "l", 'м' to "m", 'н' to "n",
        'о' to "o", 'п' to "p", 'р' to "r", 'с' to "s", 'т' to "t",
        'у' to "u", 'ф' to "f", 'х' to "kh", 'ц' to "ts", 'ч' to "ch",
        'ш' to "sh", 'щ' to "shch", 'ъ' to "", 'ы' to "y", 'ь' to "",
        'э' to "e", 'ю' to "yu", 'я' to "ya", 'і' to "i", 'ї' to "yi", 'є' to "ye"
    )

    private val GREEK_MAP = mapOf(
        'α' to "a", 'β' to "v", 'γ' to "g", 'δ' to "d", 'ε' to "e", 'ζ' to "z",
        'η' to "i", 'θ' to "th", 'ι' to "i", 'κ' to "k", 'λ' to "l", 'μ' to "m",
        'ν' to "n", 'ξ' to "x", 'ο' to "o", 'π' to "p", 'ρ' to "r", 'σ' to "s",
        'ς' to "s", 'τ' to "t", 'υ' to "y", 'φ' to "f", 'χ' to "ch", 'ψ' to "ps", 'ω' to "o"
    )

    private val ARABIC_MAP = mapOf(
        'ا' to "a", 'أ' to "a", 'إ' to "i", 'آ' to "aa", 'ب' to "b", 'ت' to "t",
        'ث' to "th", 'ج' to "j", 'ح' to "h", 'خ' to "kh", 'د' to "d", 'ذ' to "dh",
        'ر' to "r", 'ز' to "z", 'س' to "s", 'ش' to "sh", 'ص' to "s", 'ض' to "d",
        'ط' to "t", 'ظ' to "z", 'ع' to "a", 'غ' to "gh", 'ف' to "f", 'ق' to "q",
        'ك' to "k", 'ل' to "l", 'م' to "m", 'ن' to "n", 'ه' to "h", 'ة' to "a",
        'و' to "w", 'ي' to "y", 'ى' to "a", 'ء' to "'", 'َ' to "a", 'ُ' to "u", 'ِ' to "i"
    )

    fun hasNonLatinScript(text: String): Boolean {
        return text.any { ch ->
            ch.code in 0xAC00..0xD7A3 || // Hangul syllables
                ch.code in 0x3040..0x30FF || // Hiragana & Katakana
                ch.code in 0x0400..0x04FF || // Cyrillic
                ch.code in 0x0370..0x03FF || // Greek
                ch.code in 0x0600..0x06FF    // Arabic
        }
    }

    /**
     * Returns a romanized version of [text], or null if the line contains only Latin/punctuation characters
     * (so English lines remain uncluttered when auto-romanization is enabled).
     */
    fun romanizeOrNull(text: String): String? {
        if (!hasNonLatinScript(text)) return null
        val out = StringBuilder(text.length * 2)
        var i = 0
        var doubleNextConsonant = false

        while (i < text.length) {
            val ch = text[i]
            val hira = katakanaToHiragana(ch)

            // Hangul syllable decomposition
            if (ch.code in 0xAC00..0xD7A3) {
                val sIndex = ch.code - 0xAC00
                val l = sIndex / (21 * 28)
                val v = (sIndex % (21 * 28)) / 28
                val t = sIndex % 28
                out.append(HANGUL_INITIALS[l])
                out.append(HANGUL_MEDIALS[v])
                out.append(HANGUL_FINALS[t])
                i++
                continue
            }

            // Japanese small tsu (っ / ッ) gemination
            if (hira == 'っ') {
                doubleNextConsonant = true
                i++
                continue
            }

            // Japanese digraphs (きゃ, しゃ, etc.)
            if (i + 1 < text.length && hira.code in 0x3040..0x309F) {
                val nextHira = katakanaToHiragana(text[i + 1])
                val pair = "$hira$nextHira"
                val digraph = KANA_DIGRAPHS[pair]
                if (digraph != null) {
                    if (doubleNextConsonant && digraph.isNotEmpty() && digraph[0] !in "aeiou") {
                        out.append(digraph[0])
                    }
                    doubleNextConsonant = false
                    out.append(digraph)
                    i += 2
                    continue
                }
            }

            // Single Hiragana / Katakana
            val singleKana = KANA_SINGLES[hira]
            if (singleKana != null) {
                if (hira == 'ー' && out.isNotEmpty()) {
                    val last = out.last()
                    if (last in "aeiou") {
                        out.append(last)
                        i++
                        continue
                    }
                }
                if (doubleNextConsonant && singleKana.isNotEmpty() && singleKana[0] !in "aeiou") {
                    out.append(singleKana[0])
                }
                doubleNextConsonant = false
                out.append(singleKana)
                i++
                continue
            }

            doubleNextConsonant = false

            // Cyrillic
            val lower = ch.lowercaseChar()
            val cyr = CYRILLIC_MAP[lower]
            if (cyr != null) {
                out.append(if (ch.isUpperCase() && cyr.isNotEmpty()) cyr.replaceFirstChar { it.uppercase() } else cyr)
                i++
                continue
            }

            // Greek
            val grk = GREEK_MAP[lower]
            if (grk != null) {
                out.append(if (ch.isUpperCase() && grk.isNotEmpty()) grk.replaceFirstChar { it.uppercase() } else grk)
                i++
                continue
            }

            // Arabic
            val arb = ARABIC_MAP[ch]
            if (arb != null) {
                out.append(arb)
                i++
                continue
            }

            out.append(ch)
            i++
        }

        val cleaned = out.toString().replace(Regex("\\s+"), " ").trim()
        return cleaned.takeIf { it.isNotBlank() && !it.equals(text.trim(), ignoreCase = true) }
    }

    private fun katakanaToHiragana(ch: Char): Char {
        return if (ch.code in 0x30A1..0x30F6) (ch.code - 0x60).toChar() else ch
    }
}
