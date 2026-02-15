package bmmModel.metaClass

import bmmModel.feature.BmmFeature
import bmmModel.feature.BmmProperty

class BmmFeatureGroup (name: String) {

    val name: String = name

    val features: MutableList<BmmFeature> = mutableListOf()

    fun addFeature(feature: BmmFeature) {
        features.add(feature)
    }

    fun setFeatures(newFeatures: List<BmmFeature>) {
        features.clear()
        features.addAll(newFeatures)
    }
}