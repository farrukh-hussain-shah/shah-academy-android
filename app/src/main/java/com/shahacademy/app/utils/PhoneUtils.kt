package com.shahacademy.app.utils

object PhoneUtils {

    fun digits(raw: CharSequence?): String = raw?.filter { it.isDigit() }?.toString().orEmpty().take(10)

    fun format(digits: String): String =
        if (digits.length > 3) digits.substring(0, 3) + " " + digits.substring(3) else digits

    fun isValid(digits: String) = digits.length == 10 && digits.startsWith("3")

    fun display(digits: String) = "+92 " + format(digits)

    fun e164(digits: String) = "+92$digits"
}
