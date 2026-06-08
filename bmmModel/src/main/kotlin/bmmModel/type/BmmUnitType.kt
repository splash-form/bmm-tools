package org.splashform.bmmModel.type

import org.splashform.bmmModel.feature.BmmFeature
import org.splashform.bmmModel.type.BmmBuiltinType

/**
 * BMM meta-type of the built-in 'unit' type, used to represent the return type
 * of procedures.
 */
class BmmUnitType : BmmBuiltinType() {

    // ------------ Identification ------------

    override val typeBaseName: String = "Unit"

    override val typeName: String
        get() = typeBaseName

    override val flattenedTypeList: List<String>
        get() = mutableListOf(typeBaseName)


    override val hasSubtypes: Boolean
        get() = false

    override val flatFeatures: Map<String, BmmFeature> = emptyMap()

    override fun createDuplicate(): BmmType {
        return this
    }

}