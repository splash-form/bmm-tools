package org.splashform.bmmModel.metaModel.feature

import org.splashform.bmmModel.metaModel.metaClass.BmmClass
import org.splashform.bmmModel.metaModel.metaClass.BmmEntity.Companion.ENTITY_CATEGORY_AXIS_DELIMITER
import org.splashform.bmmModel.metaModel.type.BmmType

/**
 * Meta-type representing instantiable features, i.e. features that are created as value objects.
 */
abstract class BmmInstantiable(name: String, documentation: String, aBmmType: BmmType) :
    BmmFeature(name, documentation, aBmmType) {

    /**
     * String name of pixmap for attribute
     */
    override val entityCategory: String
        get() = buildString {
            append("${this@BmmInstantiable::class.simpleName!!}$ENTITY_CATEGORY_AXIS_DELIMITER${objectMultiplicity.asQuantifierText()}")
        }

    }
