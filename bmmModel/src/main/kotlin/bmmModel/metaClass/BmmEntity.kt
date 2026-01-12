package bmmModel.metaClass

import bmmModel.feature.BmmConstant
import bmmModel.feature.BmmProperty

/**
 * Abstract idea of specifying a type either by definition or by reference.
 *
 * Converted from Eiffel BMM_ENTITY class.
 */
interface BmmEntity {

    // ------------ Definition ------------

    companion object {
        const val ENTITY_METATYPE_SIMPLE = "simple_entity"
        const val ENTITY_METATYPE_RANGE_CONSTRAINED = "range_constrained_entity"
        const val ENTITY_METATYPE_ENUMERATION = "enumeration_entity"
        const val ENTITY_METATYPE_GENERIC = "generic_entity"
        const val ENTITY_METATYPE_GENERIC_PARAMETER = "generic_parameter_entity"
        const val ENTITY_METATYPE_CONTAINER = "container_entity"
        const val ENTITY_METATYPE_SIGNATURE = "signature_entity"
        const val ENTITY_METATYPE_TUPLE = "tuple_entity"

        const val ENTITY_CATEGORY_MODIFIER_ABSTRACT = "abstract"
        const val ENTITY_CATEGORY_MODIFIER_PRIMITIVE = "primitive"
        const val ENTITY_CATEGORY_MODIFIER_OVERRIDE = "override"

        const val ENTITY_CATEGORY_AXIS_DELIMITER = '-'

        const val ENTITY_CATEGORY_SIMPLE_ABSTRACT = "simple_entity_abstract"

        /**
         * Generate a multi-axial code-string that represents the meta-type of
         * a model definition entity.
         */
        fun entityCategoryGenerator(aMetatype: String, isAbstractFlag: Boolean, isPrimitiveFlag: Boolean): String {
            return buildString {
                append(aMetatype)
                if (isAbstractFlag) {
                    append(ENTITY_CATEGORY_AXIS_DELIMITER)
                    append(ENTITY_CATEGORY_MODIFIER_ABSTRACT)
                }
                if (isPrimitiveFlag) {
                    append(ENTITY_CATEGORY_AXIS_DELIMITER)
                    append(ENTITY_CATEGORY_MODIFIER_PRIMITIVE)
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
        get() = entityCategoryGenerator(entityMetatype, isAbstract, isBuiltin)

    /**
     * The meta-type of this entity
     */
    val entityMetatype: String

    /**
     * List of all properties defined by this entity, keyed by property name
     */
    val properties: Map<String, BmmProperty>

    /**
     * List of all constants defined by this entity, keyed by property name
     */
    val constants: Map<String, BmmConstant>

    /**
     * List of all properties of an instance of this entity, keyed by property name
     */
    val flatProperties: Map<String, BmmProperty>

    // ------------ Status Report ------------

    /**
     * Abstract status of this class or type
     */
    val isAbstract: Boolean

    /**
     * True if this class or type represents a builtin type
     */
    val isBuiltin: Boolean
}
