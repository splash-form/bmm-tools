package bmmModel.flattener

import bmmModel.BasicDefinitions
import bmmModel.model.BmmModelElement
import bmmModel.definitions.BmmDefinitions
import bmmModel.feature.BmmConstant
import bmmModel.feature.BmmFeature
import bmmModel.feature.BmmFunction
import bmmModel.feature.BmmProcedure
import bmmModel.feature.BmmProperty
import bmmModel.feature.BmmSingleton
import bmmModel.metaClass.BmmClass
import bmmModel.metaClass.BmmEntity
import bmmModel.metaClass.BmmFeatureGroup
import bmmModel.model.BmmPackage
import bmmModel.type.BmmModelType
import java.io.File
import kotlin.collections.forEach
import kotlin.collections.set

/**
 * Generate the inheritance-flattened form of a BmmClass.
 */
class BmmClassFlattener(bmmClass: BmmClass)
{
    // ------------ Access ------------

    val bmmClass: BmmClass = bmmClass

    fun flatten(includeAny: Boolean = false): BmmClass {
        // make a shallow clone
        val result: BmmClass = bmmClass.clone()
        result.isFlat = true

        // flatten class level elements

        //
        // flatten featureGroups
        //
        result.ancestors.forEach { (ancName, ancType) ->
            if (!ancName.equals(BasicDefinitions.ANY_TYPE_NAME, ignoreCase = true) && !includeAny) {
                val flatAncBmmclass = ancType.definingClass.toFlat()
                flatAncBmmclass.featureGroups.forEach { (groupName, ancFeatgroup) ->
                    if (!result.featureGroups.containsKey(groupName))
                        result.addFeatureGroup(groupName)

                    ancFeatgroup.features.forEach { feature ->
                        result.featureGroups[groupName]!!.addFeature(feature)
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

        // flatten invariants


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
