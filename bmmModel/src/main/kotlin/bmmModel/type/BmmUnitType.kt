package org.splashform.bmmModel.type

import org.splashform.bmmModel.feature.BmmFeature
import org.splashform.bmmModel.type.BmmBuiltinType

/**
 * BMM meta-type of the built-in 'unit' type, used to represent the return type
 * of procedures.
 */
class BmmUnitType : BmmBuiltinType() {

    override val typeBaseName: String
        get() = UNIT_META_TYPE_NAME

    override val typeName: String
        get() = UNIT_META_TYPE_NAME

    override val flattenedTypeList: List<String>
        get() = mutableListOf(UNIT_META_TYPE_NAME)


    override val hasSubtypes: Boolean
        get() = false

    override val flatFeatures: Map<String, BmmFeature> = emptyMap()

    override fun createDuplicate(): BmmType {
        return this
    }

    companion object {
        const val UNIT_META_TYPE_NAME = "Unit"
    }
}