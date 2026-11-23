package org.splashform.bmmCompiler

import org.splashform.bmmModel.definitions.BasicDefinitions
import org.splashform.bmmModel.definitions.BmmBuiltins
import org.splashform.bmmModel.metaModel.metaClass.BmmClass
import org.splashform.bmmModel.metaModel.type.BmmType
import org.splashform.bmmParser.generated.BmmlParser
import org.splashform.grammarUtils.Logger

/**
 * Build context for the model named [modelName].
 */
class BmmModelBuildContext() {

    var bmmClassAsts: MutableMap<String, BmmClassBuildContext> = mutableMapOf()

    var bmmEnumAsts: MutableMap<String, BmmEnumerationBuildContext> = mutableMapOf()

    /**
     * The classes standing for source files that could not be parsed (see
     * [BmmModelBuilder.parseBmmFile]), by name: empty, not built from a parse tree, so that the
     * file is still in the model (e.g. shown, with its syntax errors, in the class tree of the
     * workbench), and that references to the class resolve.
     */
    val stubClasses: MutableMap<String, BmmClass> = mutableMapOf()

    //val errorReporter: BmmStatusReporter = BmmStatusReporter(modelName)

    /**
     * FIXME
     * BmmTypes table. Currently only used to store the Any type. Could be used to store
     * primitive type definitions provided from the library, which will replace the types
     * built-in to the BmmModelBuilder.
     */
    var bmmTypes: MutableMap<String, BmmType> = mutableMapOf()

    init {
        // add a default Any type to the types table
        bmmTypes[BasicDefinitions.ANY_TYPE_NAME] = BmmBuiltins.anyType
    }

    /**
     * Table of import path and Antlr parser context object for the import statement.
     * We also record the file path with it, for use in error-reporting. This will only
     * get the first file containing the import statement (which may be in many files),
     * but if it's wrong, that's what we need.
     */
    var bmmImports: MutableMap<String, Pair<String, BmmlParser.BmmModuleImportIdContext>> = mutableMapOf()

    /**
     * The operators valid on objects of any type, of the model's `Boolean` and `Any`: only
     * available once the classes are built (pass 2).
     */
    val builtinOperators: BmmBuiltinOperators by lazy { BmmBuiltinOperators { it -> bmmClass(it) } }

    fun bmmClassAstContext(className: String): BmmClassBuildContext? {
        if (bmmClassAsts.containsKey(className))
            return bmmClassAsts[className]
        else
            return null
    }

    fun bmmEnumAstContext(className: String): BmmEnumerationBuildContext? {
        if (bmmEnumAsts.containsKey(className))
            return bmmEnumAsts[className]
        else
            return null
    }

    fun bmmClass(className: String): BmmClass? {
        if (bmmClassAsts.containsKey(className))
            return bmmClassAsts[className]!!.bmmClass
        else if (bmmEnumAsts.containsKey(className))
            return bmmEnumAsts[className]!!.bmmEnumeration
        else
            return stubClasses[className]
    }

    fun hasBmmClass(className: String): Boolean {
        return bmmClassAsts.containsKey(className) || bmmEnumAsts.containsKey(className) || stubClasses.containsKey(className)
    }

    fun addType(type: BmmType) {
        if (!bmmTypes.containsKey(type.typeName)) {
            bmmTypes[type.typeName] = type
            Logger.debug {"Added type ${type.typeName}"}
        }
    }

    /**
     * Add an import in the form 'namespace', 'component', e.g.
     * 'org.splashform', 'foundation'
     */
    fun addImport(filePath: String, ctx: BmmlParser.BmmModuleImportIdContext) {
        val importPath: String = ctx.text
        if (!bmmImports.containsKey(importPath))
            bmmImports[importPath] = Pair(filePath, ctx)
    }
}