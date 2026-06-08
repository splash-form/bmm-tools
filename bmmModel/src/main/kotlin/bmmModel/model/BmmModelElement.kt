package org.splashform.bmmModel.model

/**
 * Ancestor type of all BMM model element types.
 *
 * Converted from Eiffel BMM_MODEL_ELEMENT class.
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

    // ------------ Lifecycle management ------------

    var _isBuilt: Boolean = false

    val isBuilt: Boolean
        get() = _isBuilt

    fun markIsBuilt() {
        _isBuilt = true
    }

    fun markNotBuilt() {
        _isBuilt = false
    }
}