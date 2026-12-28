package org.splashform.bmmModel.metaModel.model

/**
 * Ancestor type of all BMM model element types.
 */
abstract class BmmModelElement(name: String, documentation: String) {

    // ------------ Access ------------

    /**
     * Name of this model element.
     */
    open val name: String
        get() = _name

    /**
     * Optional documentation of this element.
     */
    open var documentation: String = documentation

    /**
     * Line in the source file on which this element is declared; 0 if unknown, e.g. for
     * built-in or synthesised elements.
     */
    var sourceLine: Int = 0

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

    // ------------ Modification ------------

    private var _name: String = name

    fun setName(name: String) {
        _name = name
    }

}