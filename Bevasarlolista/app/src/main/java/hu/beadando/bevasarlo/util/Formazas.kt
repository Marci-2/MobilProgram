package hu.beadando.bevasarlo.util

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val magyar: Locale = Locale.forLanguageTag("hu-HU")
private val szamFormatum: NumberFormat = NumberFormat.getIntegerInstance(magyar)

/** 12345 -> "12 345 Ft" */
fun Int.forint(): String = "${szamFormatum.format(this)} Ft"

/** Időbélyeg -> "2026. 12. 06." */
fun Long.datum(): String = SimpleDateFormat("yyyy. MM. dd.", magyar).format(Date(this))
