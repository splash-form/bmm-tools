package bmmModel.transform

import bmmModel.BasicDefinitions
import bmmModel.feature.BmmFeature
import bmmModel.feature.BmmProperty
import bmmModel.metaClass.BmmClass
import kotlin.collections.forEach

/**
 * Generate the inheritance-flattened form of a BmmClass.
 */
class BmmClassProjection(bmmClass: BmmClass)
{
    // ------------ Access ------------

    val bmmClass: BmmClass = bmmClass

    fun properties(includeAny: Boolean = false): BmmClass {
        // make a shallow clone
        val result: BmmClass = bmmClass.clone()
        result.markNotBuilt()

        //
        // remove all non-properties
        //
        result.featureGroups.forEach { (groupName, featureGroup) ->
            val removeList: MutableList<BmmFeature> = mutableListOf()
            featureGroup.features.forEach { (_, feature) ->
                if (feature !is BmmProperty)
                    removeList.add(feature)
            }
            removeList.forEach { feature -> result.removeFeature(groupName, feature) }
        }

        // now re-order this list using the standard order
        result.featureGroups.values.sortedWith(
            compareBy { group ->
                featureGroupOrderedNames.indexOfFirst { it ->
                    it.matches(group.name)
                }
            }
        )

        // flatten invariants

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
