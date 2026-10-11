package org.splashform.bmmModel.metaModel.metaClass

import org.splashform.bmmModel.metaModel.feature.BmmFeature
import org.splashform.bmmModel.metaModel.feature.BmmProperty

/**
 * Grouping mechanism for features (i.e. properties, routines) defined in a class.
 * All features in a BMM class are in a feature group.
 */
class BmmFeatureGroup (name: String) {

    val name: String = name

    val features: MutableMap<String, BmmFeature> = mutableMapOf()

    internal fun add(feature: BmmFeature) {
        features[feature.name] = feature
    }

    internal fun remove(feature: BmmFeature) {
        features.remove(feature.name)
    }

    fun setFeatures(newFeatures: List<BmmFeature>) {
        features.clear()
        newFeatures.forEach { add(it) }
    }
}