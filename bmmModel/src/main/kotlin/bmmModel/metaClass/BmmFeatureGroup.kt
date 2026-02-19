package bmmModel.metaClass

import bmmModel.feature.BmmFeature
import bmmModel.feature.BmmProperty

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