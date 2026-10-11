package org.splashform.bmmModel.metaModel.type

import org.splashform.bmmModel.definitions.BmmSyntaxDefinitions

/**
 * Structured representation of a type name, which may be generic.
 */
class BmmTypeName private constructor() {

    // ------------ Access ------------

    /**
     * Name of this segment
     */
    var name: String = ""
        private set

    /**
     * List of generic parameters
     */
    val genericParameters: MutableList<BmmTypeName> = mutableListOf()

    /**
     * Type constrainer for formal parameter type
     */
    var constrainerType: BmmTypeName? = null
        private set

    // ------------ Status Report ------------

    /**
     * True if this is a simple type name
     */
    val isSimple: Boolean
        get() = genericParameters.isEmpty() && !isFormalTypeParameter

    /**
     * True if this is a generic type name
     */
    val isGeneric: Boolean
        get() = genericParameters.isNotEmpty()

    /**
     * True if this is a formal type parameter
     */
    val isFormalTypeParameter: Boolean
        get() = name.length == 1

    /**
     * True if this is an open type
     */
    val isOpen: Boolean
        get() = isFormalTypeParameter || genericParameters.any { it.isOpen }

    /**
     * True if constrained
     */
    val isConstrained: Boolean
        get() = constrainerType != null

    /**
     * True if can be used as a generic class signature
     */
    val isGenericClassSignature: Boolean
        get() = isGeneric && genericParameters.all { it.isFormalTypeParameter }

    /**
     * True if can be used as a generic type, i.e. any amount of nesting, and no constrainers
     */
    val isGenericTypeSignature: Boolean
        get() = isGeneric && genericParameters.all { param ->
            param.isSimple ||
                    (param.isFormalTypeParameter && !param.isConstrained) ||
                    param.isGenericTypeSignature
        }

    /**
     * True if can be used as a type signature
     */
    val isTypeSignature: Boolean
        get() = isSimple ||
                (isFormalTypeParameter && !isConstrained) ||
                (isGeneric && genericParameters.all { param ->
                    param.isSimple ||
                            (param.isFormalTypeParameter && !param.isConstrained) ||
                            param.isGenericTypeSignature
                })

    /**
     * True if is one of, in order:
     * - a simple type name
     * - a type parameter name, with possible constraining
     * - a generic class name, which has no nesting in the parameters
     * - a generic type name, which may have open types, but no constrainers
     */
    val isValid: Boolean
        get() = isSimple || isFormalTypeParameter || isGenericClassSignature || isGenericTypeSignature

    // ------------ Modification ------------

    /**
     * Add a generic parameter
     */
    fun addGenericParameter(aParam: BmmTypeName) {
        genericParameters.add(aParam)
    }

    /**
     * Set generic parameters
     */
    fun setGenericParameters(aParams: List<BmmTypeName>) {
        require(aParams.isNotEmpty()) { "Params_not_empty" }
        genericParameters.clear()
        genericParameters.addAll(aParams)
    }

    /**
     * Set type constrainer
     */
    fun setTypeConstrainer(aConstrainer: BmmTypeName) {
        require(isFormalTypeParameter) { "is_formal_type_parameter" }
        constrainerType = aConstrainer
    }

    // ------------ Output ------------

    /**
     * Output in default string form (without spaces)
     */
    fun asString(): String = asTypeString(withSpaces = false)

    /**
     * Output in display string form (with spaces)
     */
    fun asDisplayString(): String = asTypeString(withSpaces = true)

    /**
     * Output in string form with or without spaces
     */
    fun asTypeString(withSpaces: Boolean): String {
        return buildString {
            append(name)
            if (isGeneric) {
                append(BmmSyntaxDefinitions.GENERIC_LEFT_DELIM)
                genericParameters.forEachIndexed { index, param ->
                    append(param.asTypeString(withSpaces))
                    if (index < genericParameters.size - 1) {
                        append(BmmSyntaxDefinitions.GENERIC_SEPARATOR)
                        if (withSpaces) append(' ')
                    }
                }
                append(BmmSyntaxDefinitions.GENERIC_RIGHT_DELIM)
            }
        }
    }

    /**
     * Output in string form as a type signature, which includes constrainer types
     */
    fun asTypeSignature(withSpaces: Boolean): String {
        return buildString {
            append(name)
            if (isGeneric) {
                append(BmmSyntaxDefinitions.GENERIC_LEFT_DELIM)
                genericParameters.forEachIndexed { index, param ->
                    append(param.asTypeSignature(withSpaces))
                    if (index < genericParameters.size - 1) {
                        append(BmmSyntaxDefinitions.GENERIC_SEPARATOR)
                        if (withSpaces) append(' ')
                    }
                }
                append(BmmSyntaxDefinitions.GENERIC_RIGHT_DELIM)
            } else {
                constrainerType?.let { constType ->
                    append(BmmSyntaxDefinitions.GENERIC_CONSTRAINT_DELIMITER)
                    if (withSpaces) append(' ')
                    append(constType.asTypeString(withSpaces))
                }
            }
        }
    }

    /**
     * Output type as a list of atomic type names
     */
    fun asStringList(): List<String> {
        val result = mutableListOf<String>()
        result.add(name)
        if (isGeneric) {
            genericParameters.forEach { param ->
                result.addAll(param.asStringList())
            }
        }
        return result
    }

    /**
     * For a generic type name, extract the parameter type name(s) (which could themselves be generic)
     * and put them into a list.
     * Example: for "Hash<List<String>, Integer>", return a list with contents:
     * "List<String>", "Integer"
     */
    fun genericParametersTypeList(): List<String> {
        require(isGeneric) { "is_generic" }
        return genericParameters.map { it.asString() }
    }

    override fun toString(): String = asString()

    companion object {
        /**
         * Make with no generic parameters (simple type)
         */
        fun makeSimple(aName: String): BmmTypeName {
            require(aName.length > 1) { "a_name.count > 1" }
            return BmmTypeName().apply {
                name = aName
            }
        }

        /**
         * Make representing a formal generic parameter, using a single-letter type name
         */
        fun makeFormalParameter(aName: String): BmmTypeName {
            require(aName.length == 1) { "a_name.count = 1" }
            return BmmTypeName().apply {
                name = aName
                check(isFormalTypeParameter) { "Correct_type" }
                check(isOpen) { "Is_open" }
            }
        }

        /**
         * Make representing a formal generic parameter with a constrainer type
         */
        fun makeFormalParameterConstrained(aName: String, aConstrainer: BmmTypeName): BmmTypeName {
            require(aName.length == 1) { "a_name.count = 1" }
            return BmmTypeName().apply {
                name = aName
                constrainerType = aConstrainer
                check(isFormalTypeParameter) { "Correct_type" }
                check(isOpen) { "Is_open" }
            }
        }
    }

    // Invariant: Formal_parameter_validity: not (is_formal_type_parameter and is_generic)
    init {
        // Invariant would be checked here
    }
}
