package org.splashform.app

import bmmModel.metaClass.BmmClass

class AdocBmmCLass(bmmClass: BmmClass) {

    val bmmClass: BmmClass = bmmClass

    val adocClass: String = bmmClass.documentation

    val adocFeatures: Map<String, String> = mapOf()

    val adocInvariants: Map<String, String> = mapOf()

}