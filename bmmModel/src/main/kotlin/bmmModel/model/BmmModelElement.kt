package bmmModel.model

import bmmModel.definitions.BmmDefinitions

/**
 * Ancestor type of all BMM model element types.
 *
 * Converted from Eiffel BMM_MODEL_ELEMENT class.
 * Uses delegation to BmmDefinitions instead of inheritance.
 */
abstract class BmmModelElement(name: String, documentation: String) {

    // ------------ Access ------------

    /**
     * Name of this model element.
     */
    open val name: String = name

    /**
     * Optional documentation of this element.
     */
    open var documentation: String = documentation

    // ------------ Delegation to BmmDefinitions ------------

    protected fun anyTypeName() = BmmDefinitions.ANY_TYPE_NAME
    protected fun noneTypeName() = BmmDefinitions.NONE_TYPE_NAME
    protected fun genericLeftDelim() = BmmDefinitions.GENERIC_LEFT_DELIM
    protected fun genericRightDelim() = BmmDefinitions.GENERIC_RIGHT_DELIM
    protected fun genericSeparator() = BmmDefinitions.GENERIC_SEPARATOR
    protected fun packageNameDelimiter() = BmmDefinitions.PACKAGE_NAME_DELIMITER
}