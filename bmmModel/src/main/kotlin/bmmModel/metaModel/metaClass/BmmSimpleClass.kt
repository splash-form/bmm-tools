package org.splashform.bmmModel.metaModel.metaClass

import org.splashform.bmmModel.metaModel.type.BmmSimpleType

/**
 * BMM meta-type for the definition of a simple (non-generic) class in an object model.
 */
open class BmmSimpleClass(srcDesc: BmmSourceArtifact, name: String, documentation: String, abstractFlag: Boolean) :
    BmmClass(srcDesc, name, documentation, abstractFlag) {

    // ------------ Factory ------------

    /**
     * Type related to this class
     */
    override val type: BmmSimpleType by lazy {
        BmmSimpleType(this)
    }
}
