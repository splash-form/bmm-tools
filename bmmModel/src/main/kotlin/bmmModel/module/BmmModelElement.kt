package bmmModel.module

import java.io.Serializable

/**
 * Ancestor class of most BMM model elements.
 *
 */
abstract class BmmModelElement (name: String): Serializable {

    /**
     * Name of this element.
     */
    var name: String = name

    /**
     * Optional documentation of this element.
     */
    var documentation: String = ""
}
