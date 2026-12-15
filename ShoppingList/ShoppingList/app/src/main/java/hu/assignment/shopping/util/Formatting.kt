package hu.assignment.shopping.util

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val hungarian: Locale = Locale.forLanguageTag("hu-HU")
private val numberFormat: NumberFormat = NumberFormat.getIntegerInstance(hungarian)

/** 12345 -> "12 345 Ft" */
fun Int.toForint(): String = "${numberFormat.format(this)} Ft"

/** Időbélyeg -> "2026. 12. 06." */
fun Long.toDateString(): String = SimpleDateFormat("yyyy. MM. dd.", hungarian).format(Date(this))
