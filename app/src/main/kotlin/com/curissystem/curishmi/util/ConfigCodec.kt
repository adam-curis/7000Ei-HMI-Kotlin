package com.curissystem.curishmi.util

import com.curissystem.curishmi.model.Chamber
import com.google.gson.Gson
import java.security.MessageDigest
import java.util.Base64
import java.util.zip.GZIPInputStream

fun decodeChamberFromEncoded(encoded: String, gson: Gson = Gson()): Chamber? {
    if (encoded.isBlank()) return null
    return try {
        val decoded = Base64.getDecoder().decode(encoded)
        val json = GZIPInputStream(decoded.inputStream()).bufferedReader().readText()
        gson.fromJson(json, Chamber::class.java)
    } catch (_: Exception) {
        null
    }
}

fun sha256Hex(input: String): String {
    val digest = MessageDigest.getInstance("SHA-256")
    return digest.digest(input.toByteArray())
        .joinToString("") { "%02x".format(it) }
}
