package bmmModel.feature

import bmmModel.type.BmmType

/**
 * Meta-type representing instantiable features, i.e. features that are created as value objects.
 *
 * Converted from Eiffel BMM_INSTANTIABLE class.
 */
abstract class BmmInstantiable(name: String, documentation: String, aBmmType: BmmType) :
    BmmFeature(name, documentation, aBmmType)
