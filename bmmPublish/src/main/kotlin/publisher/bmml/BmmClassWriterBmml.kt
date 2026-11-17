package org.splashform.publisher.bmml

import org.splashform.bmmModel.metaModel.feature.BmmConstant
import org.splashform.bmmModel.metaModel.feature.BmmFeature
import org.splashform.bmmModel.metaModel.feature.BmmFunction
import org.splashform.bmmModel.metaModel.feature.BmmRoutine
import org.splashform.bmmModel.metaModel.feature.BmmTaggedExpression
import org.splashform.bmmModel.metaModel.metaClass.BmmClass
import org.splashform.bmmModel.metaModel.metaClass.BmmEnumeration
import org.splashform.bmmModel.metaModel.metaClass.BmmFeatureGroup
import org.splashform.bmmModel.definitions.BmmSyntaxDefinitions
import org.splashform.publisher.writer.BmmClassWriter

/**
 * Write out native Bmml syntax, including in flat form. This is written in a naive
 * way right now; it should be done using a template generator class.
 */
class BmmClassWriterBmml() : BmmClassWriter() {

    // Will be performed on all meta-class types
    override fun enterBmmClass(element: BmmClass) {
        val classDocSb: StringBuilder = StringBuilder()

        // output any import statements
        element.sourceDescriptor.imports.forEach { import ->
            classDocSb.append("${BmmSyntaxDefinitions.SYM_IMPORT} $import ${BmmSyntaxDefinitions.SYM_STMT_TERMINATOR}\n")
        }

        // output the documentation block above the class (not the top of file banner comment)
        classDocSb.append("\n")
        val classCmt = element.documentation.replace(
            BmmSyntaxDefinitions.BLOCK_COMMENT_MARKER,
            "${BmmSyntaxDefinitions.BLOCK_COMMENT_LEADER} "
        )
        classDocSb.append("$classCmt\n")

        classDocSb.append(if (element.isAbstract) "${BmmSyntaxDefinitions.SYM_ABSTRACT} " else "")
        classDocSb.append(if (element.isBuiltin) "${BmmSyntaxDefinitions.SYM_BUILTIN} " else "")
        classDocSb.append("${element.metaTypeName} ")
        classDocSb.append("${element.type.typeSignature}\n")

        if (element is BmmEnumeration) {
            classDocSb.append("${BmmSyntaxDefinitions.BMM_INDENT}${BmmSyntaxDefinitions.SYM_BASE_TYPE} ")
            classDocSb.append(element.inheritanceParents.keys.joinToString())
            classDocSb.append("\n")
        } else {
            if (element.hasAncestors()) {
                classDocSb.append("${BmmSyntaxDefinitions.BMM_INDENT}${BmmSyntaxDefinitions.SYM_INHERIT} ")
                classDocSb.append(element.inheritanceParents.keys.joinToString())
                classDocSb.append("\n")
            }
        }
        classDocSb.append ("\n")
        classStartDoc = classDocSb.toString()
    }

    //
    // Called after enterBmmClass, before enterBmmFeatureGroup
    //
    override fun enterBmmEnumeration(element: BmmEnumeration) {
        val enumDocSb: StringBuilder = StringBuilder()

        // output pseudo-feature_group("values"); this is not a real feature group,
        // so not picked up below
        enumDocSb.append("${BmmSyntaxDefinitions.SYM_FEATURE_GROUP} (\"${BmmSyntaxDefinitions.BMM_ENUM_VALUES_GROUP}\")\n\n")

        // We have to output the values here as well
        element.itemNames.forEachIndexed { index, name ->
            enumDocSb.append( element.itemDocs[index].replace(
                BmmSyntaxDefinitions.BLOCK_COMMENT_MARKER,
                "${BmmSyntaxDefinitions.BMM_INDENT}${BmmSyntaxDefinitions.BLOCK_COMMENT_LEADER} "))
            enumDocSb.append("${BmmSyntaxDefinitions.BMM_INDENT}$name (${element.itemValues[index]})${BmmSyntaxDefinitions.SYM_STMT_TERMINATOR}\n\n")
        }

        featureGroupsDoc[BmmSyntaxDefinitions.BMM_ENUM_VALUES_GROUP] = enumDocSb.toString()
    }

    override fun exitBmmClass(element: BmmClass) {
        val sb: StringBuilder = StringBuilder()

        sb.append (classStartDoc)
        featureGroupsDoc.forEach { fgName, fgDoc ->
            sb.append (fgDoc)
        }

        if (invariantsDoc.isNotEmpty()) {
            sb.append(BmmSyntaxDefinitions.SYM_INVARIANT)
            sb.append("\n")
            sb.append(invariantsDoc.joinToString("${BmmSyntaxDefinitions.SYM_STMT_TERMINATOR}\n${BmmSyntaxDefinitions.BMM_INDENT}",
                BmmSyntaxDefinitions.BMM_INDENT,
                BmmSyntaxDefinitions.SYM_STMT_TERMINATOR))
            sb.append("\n")
        }

        classEndDoc = "\n${BmmSyntaxDefinitions.SYM_END}\n"
        sb.append(classEndDoc)

        textDoc = sb.toString()
    }

    /**
     * A map of feature group names to a map of feature names to their documentation strings.
     */
    private var currentFgName: String = ""

    override fun enterBmmFeatureGroup(element: BmmFeatureGroup) {
        currentFgName = element.name
        featureGroupsDoc[currentFgName] = "${BmmSyntaxDefinitions.SYM_FEATURE_GROUP} (\"${currentFgName}\")\n\n"
    }

    override fun enterBmmFeature(element: BmmFeature) {
        // feature documentation block comment
        featureDoc = StringBuilder(featureGroupsDoc[currentFgName])
        featureDoc.append( element.documentation.replace(
            BmmSyntaxDefinitions.BLOCK_COMMENT_MARKER,
            "${BmmSyntaxDefinitions.BMM_INDENT}${BmmSyntaxDefinitions.BLOCK_COMMENT_LEADER} "))

        // 'prop', 'func' etc, then the signature
        featureDoc.append("${BmmSyntaxDefinitions.BMM_INDENT}${BmmSyntaxDefinitions.syntaxFeatureMetaType(element)} ${element.signatureString}")
    }

    override fun exitBmmFeature(element: BmmFeature) {
        // final line ';' and newline
        featureDoc.append("${BmmSyntaxDefinitions.SYM_STMT_TERMINATOR}\n\n")

        featureGroupsDoc[currentFgName] = featureDoc.toString()
    }

    override fun enterBmmFunction(element: BmmFunction) {
        featureDoc.append("\n")
        if (element.operatorDefinition != null) {
            featureDoc.append("${BmmSyntaxDefinitions.BMM_INDENT2}${BmmSyntaxDefinitions.SYM_ALIAS}\n${BmmSyntaxDefinitions.BMM_INDENT3}")
            featureDoc.append(element.operatorDefinition!!.symbols.joinToString{s -> "\"$s\""})
            featureDoc.append("${BmmSyntaxDefinitions.SYM_STMT_TERMINATOR}\n")
        }
    }

    /**
     * Called before exitBmmFunction() or exitBmmProcedure().
     */
    override fun exitBmmRoutine(element: BmmRoutine) {
        if (element.preConditions.isNotEmpty()) {
            featureDoc.append("${BmmSyntaxDefinitions.BMM_INDENT2}${BmmSyntaxDefinitions.SYM_PRECOND}\n")
            featureDoc.append(
                element.preConditions
                    .map { it -> it.toString() }
                    .toList()
                    .joinToString("${BmmSyntaxDefinitions.SYM_STMT_TERMINATOR}\n${BmmSyntaxDefinitions.BMM_INDENT3}",
                        BmmSyntaxDefinitions.BMM_INDENT3,
                        "${BmmSyntaxDefinitions.SYM_STMT_TERMINATOR}\n")
            )
        }
        if (element.postConditions.isNotEmpty()) {
            featureDoc.append("${BmmSyntaxDefinitions.BMM_INDENT2}${BmmSyntaxDefinitions.SYM_POSTCOND}\n")
            featureDoc.append(
                element.postConditions
                    .map { it -> it.toString() }
                    .toList()
                    .joinToString("${BmmSyntaxDefinitions.SYM_STMT_TERMINATOR}\n${BmmSyntaxDefinitions.BMM_INDENT3}",
                        BmmSyntaxDefinitions.BMM_INDENT3,
                        "${BmmSyntaxDefinitions.SYM_STMT_TERMINATOR}\n")
            )
        }
        featureDoc.append(BmmSyntaxDefinitions.BMM_INDENT2)
    }

    /**
     * Called prior to exitBmmFeature().
     */
    override fun exitBmmConstant(element: BmmConstant) {
        featureDoc.append(" ${BmmSyntaxDefinitions.SYM_CONSTANT_EQUAL} ")
        featureDoc.append(element.generator.toString().replace("\n", "\n${BmmSyntaxDefinitions.BMM_INDENT2}"))
    }

    override fun enterInvariant(inv: BmmTaggedExpression) {
        if (!propertiesView) {
            invariantsDoc.add(inv.toString())
        }
    }

    private var featureDoc = StringBuilder()

}