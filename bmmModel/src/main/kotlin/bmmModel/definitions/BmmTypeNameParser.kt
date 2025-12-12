package bmmModel.definitions

/**
 * Simple parser for BMM type name strings.
 * Parses type strings like "String", "List<T>", "Hash<String, Integer>", "T:Comparable"
 *
 * This is a simplified implementation of the Eiffel BMM_TYPE_NAME_PARSER.
 */
object BmmTypeNameParser {

    /**
     * Parse a type string and return a BmmTypeName, or null if invalid
     */
    fun execute(aTypeString: String): BmmTypeName? {
        if (aTypeString.isEmpty()) return null

        val trimmed = aTypeString.trim()
        if (trimmed.isEmpty()) return null

        return try {
            parseTypeName(trimmed)
        } catch (e: Exception) {
            null
        }
    }

    private fun parseTypeName(input: String): BmmTypeName? {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return null

        // Check for generic type: Name<...>
        val genericStart = trimmed.indexOf(BmmDefinitions.GENERIC_LEFT_DELIM)

        if (genericStart > 0) {
            // Generic type
            val name = trimmed.substring(0, genericStart).trim()
            if (name.isEmpty()) return null

            // Find matching closing delimiter
            val genericEnd = findMatchingDelimiter(trimmed, genericStart)
            if (genericEnd < 0) return null

            val paramsStr = trimmed.substring(genericStart + 1, genericEnd)
            val params = splitGenericParams(paramsStr)

            val typeName = if (name.length == 1) {
                BmmTypeName.makeFormalParameter(name)
            } else {
                BmmTypeName.makeSimple(name)
            }

            params.forEach { paramStr ->
                val param = parseTypeName(paramStr.trim())
                if (param != null) {
                    typeName.addGenericParameter(param)
                }
            }

            return typeName
        }

        // Check for constrained formal parameter: T:SomeType
        val constraintPos = trimmed.indexOf(BmmDefinitions.GENERIC_CONSTRAINT_DELIMITER)
        if (constraintPos > 0 && trimmed.substring(0, constraintPos).trim().length == 1) {
            val paramName = trimmed.substring(0, constraintPos).trim()
            val constrainerStr = trimmed.substring(constraintPos + 1).trim()
            val constrainer = parseTypeName(constrainerStr)

            return if (constrainer != null) {
                BmmTypeName.makeFormalParameterConstrained(paramName, constrainer)
            } else {
                BmmTypeName.makeFormalParameter(paramName)
            }
        }

        // Simple type or formal parameter
        return if (trimmed.length == 1) {
            BmmTypeName.makeFormalParameter(trimmed)
        } else {
            BmmTypeName.makeSimple(trimmed)
        }
    }

    /**
     * Find the matching closing delimiter for an opening delimiter at position [startPos]
     */
    private fun findMatchingDelimiter(input: String, startPos: Int): Int {
        var depth = 0
        for (i in startPos until input.length) {
            when (input[i]) {
                BmmDefinitions.GENERIC_LEFT_DELIM -> depth++
                BmmDefinitions.GENERIC_RIGHT_DELIM -> {
                    depth--
                    if (depth == 0) return i
                }
            }
        }
        return -1
    }

    /**
     * Split generic parameters by comma, respecting nested generics
     */
    private fun splitGenericParams(paramsStr: String): List<String> {
        val result = mutableListOf<String>()
        var depth = 0
        var currentStart = 0

        for (i in paramsStr.indices) {
            when (paramsStr[i]) {
                BmmDefinitions.GENERIC_LEFT_DELIM -> depth++
                BmmDefinitions.GENERIC_RIGHT_DELIM -> depth--
                BmmDefinitions.GENERIC_SEPARATOR -> {
                    if (depth == 0) {
                        result.add(paramsStr.substring(currentStart, i))
                        currentStart = i + 1
                    }
                }
            }
        }

        // Add the last parameter
        if (currentStart < paramsStr.length) {
            result.add(paramsStr.substring(currentStart))
        }

        return result
    }
}
