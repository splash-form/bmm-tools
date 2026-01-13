package bmmModel.metaClass

import bmmModel.feature.BmmConstant
import bmmModel.feature.BmmFeature
import bmmModel.feature.BmmFunction
import bmmModel.feature.BmmProperty
import kotlin.collections.component1

/**
 * Abstract idea of specifying a type either by definition or by reference.
 *
 * Converted from Eiffel BMM_ENTITY class.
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
     * List of all features of an instance of this entity, keyed by name
     */
    val flatFeatures: Map<String, BmmFeature>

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

    /**
     * List of all properties of an instance of this entity, keyed by name
     */
    fun flatProperties(): Map<String, BmmProperty> {
        val result = mutableMapOf<String, BmmProperty>()
        flatFeatures
            .filterValues { it is BmmProperty }
            .forEach { (key, value) -> result[key] = value as BmmProperty }
        return result
    }

}
