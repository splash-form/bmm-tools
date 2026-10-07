package org.splashform.bmmModel.definitions

import java.util.*
import java.util.regex.Pattern

object BasicDefinitions {
    const val NONE_TYPE_NAME: String = "None"
    const val ANY_TYPE_NAME: String = "Any"
    const val UNIT_TYPE_NAME: String = "Unit"

    const val TERMINOLOGY_SEPARATOR: String = "::"
    const val REGEX_ANY_PATTERN: String = ".*"

    const val CR: Char = '\r'
    const val LF: Char = '\n'
    const val DEFAULT_LANGUAGE: String = "en"
    const val DEFAULT_ENCODING: String = "utf-8"

    //UTF-8 files don't normally have a BOM (byte order marker) at the start as can be
    //required by UTF-16 files, but if the file has been converted from UTF-16 or UTF-32
    //then the BOM in a UTF-8 file will be 0xEF 0xBB 0xBF (dec equivalent: 239, 187, 191)
    val UTF8_BOM_CHAR_1: Char = 239.toChar()
    val UTF8_BOM_CHAR_2: Char = 187.toChar()
    val UTF8_BOM_CHAR_3: Char = 191.toChar()

    const val UTF8_BOM_LENGTH: Int = 3
    val UTF8_COPYRIGHT_CHAR: Char = 169.toChar()
    val timeEpoch: Date = Date(0)

    //Regex for 1, 2, or 3-part version string string of form N.M.P
    const val STANDARD_VERSION_REGEX: String = "[0-9]+(\\.[0-9]+){0,2}"
    val STANDARD_VERSION_REGEX_PATTERN: Pattern = Pattern.compile(STANDARD_VERSION_REGEX)

    //Regex for 1, 2, or 3-part version string string of form N.M.P
    const val FULL_VERSION_REGEX: String = "[0-9]+\\.[0-9]+\\.[0-9]+"
    val FULL_VERSION_REGEX_PATTERN: Pattern = Pattern.compile(FULL_VERSION_REGEX)


    /**
     * Is `lver'' logically earlier than `rver' in a standard scheme of dot-separated version numbers?
     *
     * @param lver
     * @param rver
     * @return
     */
    fun versionLessThan(lver: String, rver: String): Boolean {
        require(!(!validStandardVersion(lver) || !validStandardVersion(rver))) { "Invalid version argument " + lver + "," + rver }
        val lverString: Array<String?> = lver.split("\\.".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()
        val rverString: Array<String?> = rver.split("\\.".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()

        var retVal = false

        for (index in 0..3) {
            val lvalue = lverString[index]!!.toInt()
            val rvalue = rverString[index]!!.toInt()
            if (lvalue < rvalue) {
                retVal = true
                break
            } else if (lvalue != rvalue) {
                break
            }
        }
        return retVal
    }

    //True if `a_ver' fits the pattern of a 1, 2 or 3 part numeric version string
    //with '.' separators
    fun validStandardVersion(version: String): Boolean {
        return STANDARD_VERSION_REGEX_PATTERN.matcher(version).matches()
    }

    fun validFullVersion(version: String): Boolean {
        return FULL_VERSION_REGEX_PATTERN.matcher(version).matches()
    }
}
