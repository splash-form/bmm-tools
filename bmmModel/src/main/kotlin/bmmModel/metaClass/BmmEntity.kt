package org.splashform.bmmModel.metaClass

import org.splashform.bmmModel.feature.BmmConstant
import org.splashform.bmmModel.feature.BmmFeature
import org.splashform.bmmModel.feature.BmmFunction
import org.splashform.bmmModel.feature.BmmProperty
import kotlin.collections.component1

/**
 * Abstract idea of specifying a type either by definition or by reference.
 */
interface BmmEntity {

    // ------------ Definition ------------

    companion object {
        const val ENTITY_CATEGORY_MODIFIER_ABSTRACT = "abstract"
        const val ENTITY_CATEGORY_MODIFIER_BUILTIN = "builtin"
        const val ENTITY_CATEGORY_AXIS_DELIMITER = '-'
        /**
         * Generate a multi-axial code-string that represents the meta-type of
         * a model definition entity; useful for UI
         */
        fun entityCategoryGenerator(aMetatype: String, isAbstractFlag: Boolean, isBuiltinFlag: Boolean): String {
            return buildString {
                append(aMetatype)
                if (isAbstractFlag) {
                    append(ENTITY_CATEGORY_AXIS_DELIMITER)
                    append(ENTITY_CATEGORY_MODIFIER_ABSTRACT)
                }
                if (isBuiltinFlag) {
                    append(ENTITY_CATEGORY_AXIS_DELIMITER)
                    append(ENTITY_CATEGORY_MODIFIER_BUILTIN)
                }
            }
        }
    }

    // ------------ Access ------------

    /**
     * Generate a multi-axial code-string that represents the meta-type of
     * this model definition entity. Of the form: String { '-' String }*
     * e.g. "simple", "generic-abstract", "container-primitive" etc.
     */
    val entityCategory: String
        get() = entityCategoryGenerator(this::class.simpleName!!, isAbstract, isBuiltin)

    /**
     * Abstract status of this type
     */
    val isAbstract: Boolean

    /**
     * Builtin status of this type
     */
    val isBuiltin: Boolean

    /**
     * List of all features defined by this entity, keyed by name
     */
    val features: Map<String, BmmFeature>

    /**
     * List of all properties defined by this entity, keyed by name
     */
    fun properties(): Map<String, BmmProperty> {
        val result = mutableMapOf<String, BmmProperty>()
        features
            .filterValues { it is BmmProperty }
            .forEach { (key, value) -> result[key] = value as BmmProperty }
        return result
    }

}
