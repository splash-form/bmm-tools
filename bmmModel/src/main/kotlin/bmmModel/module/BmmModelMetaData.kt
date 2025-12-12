package bmmModel.module

import bmmModel.BmmDefinitions
import bmmModel.support.ModelLifecycleState
import java.io.Serializable

/**
 * Meta-data for a BmmModel.
 *
 */
class BmmModelMetaData() : Serializable {

    /**
     * Publisher of model expressed in the schema. Persisted attribute.
     */
    var publisher: String = "unknown"

    /**
     * Release of model expressed in the schema as a 3-part numeric, e.g. "3.1.0" . Persisted attribute.
     */
    var release: String = "0.0.1"

    /**
     * Persisted attribute.
     */
    var lifecycleState: ModelLifecycleState = ModelLifecycleState.UNMANAGED

    /**
     * Primary author of schema. Persisted attribute.
     */
    var author: String = "unknown <unknown@example.com>"

    /**
     * Contributing authors of model.
     */
    var contributors: MutableList<String> = ArrayList<String>()

    /**
     * Name of a parent class used within the schema to provide archetype capability, enabling filtering of
     * classes in RM visualisation. If empty, 'Any' is assumed. Persisted attribute.
     */
    var archetypeParentClass: String? = null

    /**
     * Name of a parent class of logical 'data types' used within the schema to provide archetype capability,
     * enabling filtering of classes in RM visualisation. If empty, 'Any' is assumed. Persisted attribute.
     */
    var archetypeDataValueParentClass: String? = null


    /**
     * If archetype_parent_class is not set, designate a class whose descendants should be made visible in
     * tree and grid renderings of the archetype definition. For openEHR and CEN this class is normally the
     * same as the archetype_parent_class, i.e. LOCATABLE and RECORD_COMPONENT respectively. It is typically
     * set for CEN, because archetype_parent_class may not be stated, due to demographic types not inheriting
     * from it.
     *
     * The effect of this attribute in visualisation is to generate the most natural tree or grid-based view
     * of an archetype definition, from the semantic viewpoint.
     *
     */
    var archetypeVisualizeDescendantsOf: String? = null


}