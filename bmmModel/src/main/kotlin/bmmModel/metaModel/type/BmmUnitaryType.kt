package org.splashform.bmmModel.metaModel.type

import org.splashform.grammarUtils.model.MultiplicityInterval

/**
 * Parent of meta-types that may be used as the type of any instantiated
 * object that is not a container object.
 */
abstract class BmmUnitaryType : BmmType() {

    // ------------ Access ------------

    /**
     * Base type, excluding container - returns self for unitary types
     */
    override val unitaryType: BmmUnitaryType
        get() = this

    /**
     * Return the effective child object multiplicity of the type,
     * which is by default mandatory (i.e. non-void) for Bmm types
     * For BmmProperties, existence can be optional.
     */
    override val multiplicity: MultiplicityInterval
        get() = MultiplicityInterval.makeMandatory()
}
