package org.splashform.bmmModel.metaModel.feature

import org.splashform.bmmModel.metaModel.type.BmmType

/**
 * Meta-type representing instantiable features, i.e. features that are created as value objects.
 */
abstract class BmmInstantiable(name: String, documentation: String, aBmmType: BmmType) :
    BmmFeature(name, documentation, aBmmType)
