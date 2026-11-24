package org.splashform.bmmModel.metaModel.metaClass

import org.splashform.bmmModel.metaModel.model.BmmModelElement

/**
 * A module of any kind.
 */
abstract class BmmModule(srcDesc: BmmSourceArtifact, name: String, documentation: String) :
    BmmModelElement(name, documentation) {

    /**
     * Source artifact descriptor.
     */
    val sourceDescriptor: BmmSourceArtifact = srcDesc

}
