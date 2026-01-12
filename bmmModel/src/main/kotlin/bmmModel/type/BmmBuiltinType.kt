package bmmModel.metaType

import bmmModel.feature.BmmConstant
import bmmModel.feature.BmmProperty
import bmmModel.type.BmmEffectiveType

abstract class BmmBuiltinType(): BmmEffectiveType() {

    // ------------ Access ------------

    /**
     * List of all properties defined by this entity
     */
    override val properties: Map<String, BmmProperty>
        get() = emptyMap()

    override val constants: Map<String, BmmConstant>
        get() = emptyMap()

    /**
     * List of all properties of an instance of this entity
     */
    override val flatProperties: Map<String, BmmProperty>
        get() = emptyMap()

    // ------------ Status Report ------------

    override val isAbstract: Boolean
        get() = false

    override val isBuiltin: Boolean
        get() = false


}