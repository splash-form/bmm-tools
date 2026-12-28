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

    /**
     * Rename [feature] (one of [features]) to [newName], keeping its place among the features:
     * the map is keyed by name, so it is rebuilt in the same order with the new key.
     */
    internal fun rename(feature: BmmFeature, newName: String) {
        require(features[feature.name] === feature) { "Feature_valid" }
        require(newName == feature.name || !features.containsKey(newName)) { "New_name_valid" }

        val entries = features.values.toList()
        features.clear()
        feature.setName(newName)
        entries.forEach { it -> features[it.name] = it }
    }

    fun setFeatures(newFeatures: List<BmmFeature>) {
        features.clear()
        newFeatures.forEach { add(it) }
    }
}