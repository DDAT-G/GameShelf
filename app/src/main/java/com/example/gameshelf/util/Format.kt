package com.example.gameshelf.util
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
fun duration(minutes: Long): String = "${minutes / 60}시간 ${minutes % 60}분"
fun today(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
fun validDate(value: String): Boolean {
    if (!Regex("[0-9]{4}-[0-9]{2}-[0-9]{2}").matches(value)) return false
    return try { SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }.parse(value) != null } catch (_: Exception) { false }
}
fun percent(done: Int, all: Int): Int = if (all == 0) 0 else (done.toLong() * 100 / all).toInt()
