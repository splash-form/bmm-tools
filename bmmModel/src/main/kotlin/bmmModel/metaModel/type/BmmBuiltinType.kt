package org.splashform.bmmModel.metaModel.type

import org.splashform.bmmModel.metaModel.feature.BmmFeature
import org.splashform.bmmModel.metaModel.metaClass.BmmClass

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