package org.splashform.bmmModel.type

import org.splashform.bmmModel.feature.BmmConstant
import org.splashform.bmmModel.feature.BmmFeature
import org.splashform.bmmModel.feature.BmmProperty
import org.splashform.bmmModel.metaClass.BmmClass
import org.splashform.bmmModel.type.BmmEffectiveType

/**
 * Abstract meta-type of meta-types representing built-in types, such as of
 * lambdas (signatures) etc.
 */
abstract class BmmBuiltinType(): BmmEffectiveType() {

    // ------------ Access ------------

    /**
     * List of all properties defined by this entity
     */
    override val features: Map<String, BmmFeature> = emptyMap()

    override val flatFeatures: Map<String, BmmFeature> = emptyMap()

    override fun typeSignatureAssociatedClass (formatterFunc: (BmmClass) -> String): String {
        return typeSignature
    }

    // ------------ Status Report ------------

    override val isAbstract: Boolean
        get() = false

    override val isBuiltin: Boolean
        get() = true

}