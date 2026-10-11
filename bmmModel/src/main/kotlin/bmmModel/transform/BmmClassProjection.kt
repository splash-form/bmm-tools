package org.splashform.bmmModel.transform

import org.splashform.bmmModel.metaModel.feature.BmmFeature
import org.splashform.bmmModel.metaModel.feature.BmmProperty
import org.splashform.bmmModel.metaModel.metaClass.BmmClass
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
        // remove all non-properties, and also feature groups that end up
        // empty due to this operation
        //
        val featGroupRemoveList: MutableList<String> = mutableListOf()
        result.featureGroups.forEach { (groupName, featureGroup) ->
            val featRemoveList: MutableList<BmmFeature> = mutableListOf()
            featureGroup.features.forEach { (_, feature) ->
                if (feature !is BmmProperty)
                    featRemoveList.add(feature)
            }
            featRemoveList.forEach { feature -> result.removeFeature(groupName, feature) }
            if (featureGroup.features.isEmpty())
                featGroupRemoveList.add(groupName)
        }

        featGroupRemoveList.forEach { fgName ->
            result.removeFeatureGroup(fgName)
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
            "[iI]mplementation".toRegex(),
            "[cC]onversion".toRegex(),
            "[fF]actory".toRegex()
        )
    }
}
