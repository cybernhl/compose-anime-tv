package com.seiko.tv.anime.util

// Pure-Kotlin percent encoding matching java.net.URLEncoder/URLDecoder
// (application/x-www-form-urlencoded) semantics used for navigation routes:
// alphanumerics and ".-_*" pass through, space becomes '+', everything else
// is UTF-8 percent-encoded.

private const val HEX = "0123456789ABCDEF"

fun String.encodeUrl(): String {
  val sb = StringBuilder()
  for (byte in encodeToByteArray()) {
    val c = byte.toInt().toChar()
    when {
      c in 'a'..'z' || c in 'A'..'Z' || c in '0'..'9' || c == '.' || c == '-' || c == '_' || c == '*' ->
        sb.append(c)
      c == ' ' -> sb.append('+')
      else -> {
        sb.append('%')
        sb.append(HEX[(byte.toInt() shr 4) and 0xF])
        sb.append(HEX[byte.toInt() and 0xF])
      }
    }
  }
  return sb.toString()
}

fun String.decodeUrl(): String {
  val bytes = mutableListOf<Byte>()
  var i = 0
  while (i < length) {
    when (val c = this[i]) {
      '+' -> {
        bytes.add(' '.code.toByte())
        i++
      }
      '%' -> {
        if (i + 2 < length) {
          val hi = HEX.indexOf(this[i + 1].uppercaseChar())
          val lo = HEX.indexOf(this[i + 2].uppercaseChar())
          if (hi >= 0 && lo >= 0) {
            bytes.add(((hi shl 4) or lo).toByte())
            i += 3
          } else {
            bytes.add(c.code.toByte())
            i++
          }
        } else {
          bytes.add(c.code.toByte())
          i++
        }
      }
      else -> {
        bytes.addAll(c.toString().encodeToByteArray().toList())
        i++
      }
    }
  }
  return bytes.toByteArray().decodeToString()
}
