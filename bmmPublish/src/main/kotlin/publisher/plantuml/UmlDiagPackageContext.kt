package org.splashform.publisher.plantuml

import org.splashform.bmmModel.metaModel.metaClass.BmmClass

object UmlDiagPackageContext {

    // this is a list of classes that are not part of the current package,
    // but need to be output in minimal form because they appear at the end of
    // some relationship.
    val extraClasses = mutableSetOf<BmmClass>()

    fun addExtraClass (aClass: BmmClass) = extraClasses.add(aClass)

    fun reset() {
        extraClasses.clear()
    }
}