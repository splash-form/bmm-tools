package org.splashform.bmmModel.metaModel.type

import org.splashform.bmmModel.definitions.BmmSyntaxDefinitions
import org.splashform.bmmModel.metaModel.metaClass.BmmGenericClass
import org.splashform.bmmModel.metaModel.metaClass.BmmClass

/**
 * Meta-type based on a non-container generic class, e.g. `Packet<Header>`.
 */
class BmmGenericType(aClass: BmmGenericClass) : BmmModelType(aClass) {

    // ------------ Access ------------

    override val definingClass: BmmGenericClass = aClass

    /**
     * Generic parameters of the root_type in this type specifier.
     * The order must match the order of the owning class's formal generic parameter declarations.
     */
    val genericParameters: MutableList<BmmUnitaryType> = mutableListOf()

    // ------------ Identification ------------

    /**
     * Full name of the type including generic parameters
     */
    override val typeName: String
        get() = buildString {
            append(definingClass.name)
            append(BmmSyntaxDefinitions.GENERIC_LEFT_DELIM)
            append(genericParameters.joinToString(", ") { p -> p.typeName })
            append(BmmSyntaxDefinitions.GENERIC_RIGHT_DELIM)
        }

    /**
     * Signature form of the type, which for generics includes generic parameter constrainer types
     * E.g. "Interval<T:Ordered>"
     */
    override val typeSignature: String
        get() = buildString {
            append(definingClass.name)
            append(BmmSyntaxDefinitions.GENERIC_LEFT_DELIM)
            append(genericParameters.joinToString(", ") { p -> p.typeSignature })
            append(BmmSyntaxDefinitions.GENERIC_RIGHT_DELIM)
            append(valueConstraintSignature)
        }

    override fun typeSignatureAssociatedClass (formatterFunc: (BmmClass) -> String): String {
        return buildString {
            append(formatterFunc(definingClass))
            append(BmmSyntaxDefinitions.GENERIC_LEFT_DELIM)
            append(genericParameters.joinToString(", ") { p -> p.typeSignatureAssociatedClass (formatterFunc) })
            append(BmmSyntaxDefinitions.GENERIC_RIGHT_DELIM)
            append(valueConstraintSignature)
        }
    }

    // ------------ Access ------------

    /**
     * Completely flattened list of type names
     * e.g. "HASH_TABLE <LINKED_LIST <STRING>, STRING>" => <<"HASH_TABLE", "LINKED_LIST", "STRING", "STRING">>
     */
    override val flattenedTypeList: List<String>
        get() {
            val result = mutableListOf(definingClass.name)
            genericParameters.forEach { param ->
                result.addAll(param.flattenedTypeList)
            }
            return result
        }

    /**
     * The substitutions of the formal generic parameters of [definingClass], keyed by their names
     * ('T', 'U'): the actual parameters of this type, concrete types (`Interval<Integer>`) or
     * parameter types of an enclosing class (the `T` of `REFERENCE_RANGE<T: DV_ORDERED>` in its
     * `DV_INTERVAL<T>`), but not a class's own formal parameters (in the type of the class itself).
     */
    override val genericSubstitutions: Map<String, BmmUnitaryType>
        get() = definingClass.genericParameters.entries.zip(genericParameters)
            .filter { (formal, actual) -> actual !== formal.value }
            .associate { (formal, actual) -> formal.key to actual }

    // ------------ Status Report ------------

    override val isAbstract: Boolean
        get() = definingClass.isAbstract || genericParameters.any { it.isAbstract }

    override val hasSubtypes: Boolean
        get() = definingClass.hasDescendants() || genericParameters.any { it.hasSubtypes }

    /**
     * True if there is at least one substituted parameter in this type
     */
    val isPartiallyClosed: Boolean
        get() = genericParameters.any { it !is BmmParameterType }

    /**
     * True if all parameters are substituted in this type
     */
    val isClosed: Boolean
        get() = genericParameters.all { it !is BmmParameterType }

    /**
     * True if there is any occurrence of [aGenTypeName] in the type structure
     */
    override fun hasFormalGenericType(aGenTypeName: String): Boolean {
        return genericParameters.any { param ->
            (param is BmmParameterType && param.name == aGenTypeName) ||
                    param.hasFormalGenericType(aGenTypeName)
        }
    }

    // ------------ Factory ------------

    /**
     * Create a copy of this type object
     */
    override fun createDuplicate(): BmmGenericType {
        val result = BmmGenericType(definingClass)
        genericParameters.forEach { param ->
            result.addGenericParameter(param.createDuplicate() as BmmUnitaryType)
        }
        return result
    }

    // ------------ Modification ------------

    /**
     * Substitute any occurrence of [aGenTypeName] in the type structure with [aSubType]
     */
    override fun substituteFormalGenericType(aGenTypeName: String, aSubType: BmmType) {
        if (aSubType is BmmEffectiveType) {
            genericParameters.forEachIndexed { index, param ->
                if (param is BmmParameterType && param.name == aGenTypeName) {
                    genericParameters[index] = aSubType
                } else {
                    param.substituteFormalGenericType(aGenTypeName, aSubType)
                }
            }
        }
    }

    /**
     * Add a generic parameter
     */
    fun addGenericParameter(aGenParm: BmmUnitaryType) {
        genericParameters.add(aGenParm)
    }
}
