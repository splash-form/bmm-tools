package org.splashform.bmmModel.metaModel.type

import org.splashform.bmmModel.definitions.BmmSyntaxDefinitions
import org.splashform.bmmModel.metaModel.metaClass.BmmClass

/**
 * Parent of type meta-types that correspond to defined types, rather than formal type parameters.
 * Represents a tuple type.
 */
class BmmTupleType(aTypes: List<BmmType>) : BmmBuiltinType(), Iterable<BmmType> {

    // ------------ Access ------------

    /**
     * Types in the tuple type
     */
    val itemTypes: MutableList<BmmType> = aTypes.toMutableList()

    // ------------ Identification ------------

    /**
     * Output a type of the form 'Tuple<T1, T2, ...>'
     */
    override val typeName: String
        get() = buildString {
            append(typeBaseName)
            append(BmmSyntaxDefinitions.GENERIC_LEFT_DELIM)
            append(itemTypes.joinToString ( ", "){ bmmType -> bmmType.typeSignature })
            append(BmmSyntaxDefinitions.GENERIC_RIGHT_DELIM)
        }

    /**
     * As [typeName], calling [formatterFunc] on the classes of the item types.
     */
    override fun typeSignatureAssociatedClass (formatterFunc: (BmmClass) -> String): String =
        buildString {
            append(typeBaseName)
            append(BmmSyntaxDefinitions.GENERIC_LEFT_DELIM)
            append(itemTypes.joinToString(", ") { bmmType -> bmmType.typeSignatureAssociatedClass(formatterFunc) })
            append(BmmSyntaxDefinitions.GENERIC_RIGHT_DELIM)
        }

    // ------------ Access ------------

    /**
     * Name of base type
     */
    override val typeBaseName: String = "Tuple"

    /**
     * Completely flattened list of type names
     */
    override val flattenedTypeList: List<String>
        get() = itemTypes.map { it.typeName }

    // ------------ Status Report ------------

    override val hasSubtypes: Boolean
        get() = false

    // ------------ Iteration ------------

    override fun iterator(): Iterator<BmmType> = itemTypes.iterator()

    // ------------ Modification ------------

    fun addType(bmmType: BmmType) {
        itemTypes.add(bmmType)
    }

    // ------------ Factory ------------

    /**
     * Create a copy of this type object
     */
    override fun createDuplicate(): BmmTupleType {
        return BmmTupleType(itemTypes.map { it.createDuplicate() })
    }

}
