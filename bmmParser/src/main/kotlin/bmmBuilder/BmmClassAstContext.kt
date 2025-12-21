package org.splashform.bmmBuilder

import bmmModel.metaClass.BmmClass
import org.splashform.bmmParser.generated.BmmlParser

data class BmmClassAstContext(
    val bmmClass: BmmClass,
    val ctx: BmmlParser.BmmClassDeclContext
)