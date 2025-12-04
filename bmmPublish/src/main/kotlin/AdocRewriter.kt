package org.splashform.app

import org.splashform.bmmParser.generated.BmmlParser
import org.splashform.bmmParser.generated.BmmlParserBaseListener

public class AdocRewriter : BmmlParserBaseListener() {
        override fun enterBmmModuleDef(ctx: BmmlParser.BmmModuleDefContext) {}
        override fun exitBmmModuleDef(ctx: BmmlParser.BmmModuleDefContext) {}

    
    }