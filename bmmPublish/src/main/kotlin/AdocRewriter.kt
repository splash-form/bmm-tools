package org.splashform.app

import org.antlr.v4.kotlinruntime.CommonTokenStream
import org.splashform.bmmParser.BmmlListener
import org.splashform.bmmParser.generated.BmmlParser

public class AdocRewriter: BmmlListener() {

    override fun enterBmmModuleDef(ctx: BmmlParser.BmmModuleDefContext) {}
    override fun exitBmmModuleDef(ctx: BmmlParser.BmmModuleDefContext) {}

    override fun enterBmmPropertyDecl(ctx: BmmlParser.BmmPropertyDeclContext) {
        val precedingComments = getCommentsBeforeNode(ctx)
        precedingComments?.forEach { token ->
            println("Doc comment for ${ctx.bmmNormalId().text}: ${token.text}")
        }
    }

    override fun enterBmmFunctionDecl(ctx: BmmlParser.BmmFunctionDeclContext) {
        val precedingComments = getCommentsBeforeNode(ctx)
        precedingComments?.forEach { token ->
            println("Doc comment for ${ctx.bmmNormalId().text}: ${token.text}")
        }
    }

}