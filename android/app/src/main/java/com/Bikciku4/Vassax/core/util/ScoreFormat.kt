package com.Bikciku4.Vassax.core.util

import kotlin.math.roundToInt

object ScoreFormat {

    fun grouped(value: Int): String {
        val digits = value.toString()
        val builder = StringBuilder()
        var count = 0
        for (index in digits.lastIndex downTo 0) {
            builder.append(digits[index])
            count += 1
            if (count % 3 == 0 && index > 0) builder.append(',')
        }
        return builder.reverse().toString()
    }

    fun multiplier(value: Float): String {
        val scaled = (value * 100f).roundToInt()
        val whole = scaled / 100
        val fraction = scaled % 100
        val tail = if (fraction < 10) "0$fraction" else "$fraction"
        return "$whole.$tail"
    }
}
