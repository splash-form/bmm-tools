package org.splashform.bmmModel.transform

import org.splashform.bmmModel.definitions.BasicDefinitions
import org.splashform.bmmModel.metaModel.metaClass.BmmClass
import kotlin.collections.forEach

/**
 * Generate the inheritance-flattened form of a BmmClass.
 */
class BmmClassFlattener(bmmClass: BmmClass)
{
    // ------------ Access ------------

    val bmmClass: BmmClass = bmmClass

    fun flatten(includeAny: Boolean = true): BmmClass {
        // make a shallow clone; already contains a shallow clone of differential features
        val result: BmmClass = bmmClass.clone()
        result.isFlat = true
        result.markNotBuilt()

        // flatten class level elements

        //
        // flatten featureGroups
        //
        result.inheritanceParents.forEach { (ancName, ancType) ->
            if (includeAny || !ancName.equals(BasicDefinitions.ANY_TYPE_NAME, ignoreCase = true)) {
                val flatAncBmmclass = ancType.definingClass.asFlat(includeAny)
                flatAncBmmclass.featureGroups.forEach { (groupName, ancFeatgroup) ->
                    if (!result.featureGroups.containsKey(groupName))
                        result.addFeatureGroup(groupName)

                    ancFeatgroup.features.forEach { (_, feature) ->
                        // only add if not already there, since the clone from earlier contains the
                        // differential features of this class
                        if (!result.features.containsKey(feature.name))
                            result.addFeature(groupName, feature)
                    }
                }
            }
        }
        // now re-order this list using the standard order
        result.featureGroups.values.sortedWith(
            compareBy { group ->
                featureGroupOrderedNames.indexOfFirst { it ->
                    it.matches(group.name)
                }
            }
        )

        // TODO: flatten invariants

        result.markIsBuilt()
        return result
    }


    companion object {

        //
        // List of Regexes of feature group names to establish ordering in flattened output
        //
        val featureGroupOrderedNames: List<Regex> = listOf(
            "[iI]nitiali[sz]ation".toRegex(),
            "[iI]dentification".toRegex(),
            "[iI]nfrastructure".toRegex(),
            "[aA]ccess".toRegex(),
            "[sS]tatus".toRegex(),
            "[cC]omparison".toRegex(),
            "[mM]odification".toRegex(),
            "[sS]erialisation".toRegex(),
            "[iI]mplementation".toRegex()
        )
    }
}
