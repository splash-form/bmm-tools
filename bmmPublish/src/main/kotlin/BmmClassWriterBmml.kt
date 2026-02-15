package org.splashform.app

import Formatter
import bmmModel.definitions.BmmDefinitions.TYPE_DELIMITER
import bmmModel.feature.BmmFeature
import bmmModel.feature.BmmFunction
import bmmModel.metaClass.BmmClass
import bmmModel.metaClass.BmmEnumeration
import bmmModel.metaClass.BmmEnumerationInteger
import bmmModel.metaClass.BmmEnumerationString
import bmmModel.metaClass.BmmFeatureGroup
import bmmModel.visitor.BmmClassVisitor
import bmmSerailiser.BmmSyntaxDefinitions
import bmmSerailiser.BmmSyntaxDefinitions.BLOCK_COMMENT_LEADER
import bmmSerailiser.BmmSyntaxDefinitions.BLOCK_COMMENT_MARKER
import bmmSerailiser.BmmSyntaxDefinitions.BMM_INDENT
import bmmSerailiser.BmmSyntaxDefinitions.BMM_INDENT2
import bmmSerailiser.BmmSyntaxDefinitions.BMM_INDENT3
import bmmSerailiser.BmmSyntaxDefinitions.SYM_ABSTRACT
import bmmSerailiser.BmmSyntaxDefinitions.SYM_ALIAS
import bmmSerailiser.BmmSyntaxDefinitions.SYM_BASE_TYPE
import bmmSerailiser.BmmSyntaxDefinitions.SYM_BUILTIN
import bmmSerailiser.BmmSyntaxDefinitions.SYM_CLASS
import bmmSerailiser.BmmSyntaxDefinitions.SYM_END
import bmmSerailiser.BmmSyntaxDefinitions.SYM_ENUMERATION
import bmmSerailiser.BmmSyntaxDefinitions.SYM_FEATURE_GROUP
import bmmSerailiser.BmmSyntaxDefinitions.SYM_INHERIT
import bmmSerailiser.BmmSyntaxDefinitions.SYM_STMT_TERMINATOR
import elModel.visitor.ElExpressionVisitor

/**
 * Naive implementation for now; replace with BMM visitor at some point
 */
class BmmClassWriterBmml(formatter: Formatter) : BmmClassVisitor() {

    /**
     * The output
     */
    var textDoc: String = ""

    var classStartDoc: String = ""

    val featureGroupsDoc: MutableMap<String, String> = mutableMapOf()

    val invariantsDoc: MutableMap<String, String> = mutableMapOf()

    var classEndDoc: String = "\n${SYM_END}\n"

    // Called after enterBmmClass, before enterBmmFeatureGroup
    override fun enterBmmEnumerationInteger(element: BmmEnumerationInteger) {
        val enumDocSb: StringBuilder = StringBuilder()
        element.itemNames.forEachIndexed { index, name ->
            enumDocSb.append("$BMM_INDENT2$name (${element.itemValues[index].value})\n\n")
        }
        featureGroupsDoc["values"] = enumDocSb.toString()
    }

    // Called after enterBmmClass, before enterBmmFeatureGroup
    override fun enterBmmEnumerationString(element: BmmEnumerationString) {
        val enumDocSb: StringBuilder = StringBuilder()
        element.itemNames.forEachIndexed { index, name ->
            enumDocSb.append("$BMM_INDENT2$name (${element.itemValues[index].value})\n\n")
        }
        featureGroupsDoc["values"] = enumDocSb.toString()
    }

    // Will be performed on all meta-class types
    override fun enterBmmClass(element: BmmClass) {
        val classDocSb: StringBuilder = StringBuilder()

        val classCmt = element.documentation.replace(
            BLOCK_COMMENT_MARKER,
            BLOCK_COMMENT_LEADER)
        classDocSb.append("$classCmt\n")

        if (element is BmmEnumeration) {
            classDocSb.append("${SYM_ENUMERATION} ")
            classDocSb.append("${element.name}\n")
            classDocSb.append("$BMM_INDENT$SYM_BASE_TYPE ")
            classDocSb.append(element.ancestors.keys.joinToString())
            classDocSb.append("\n")
        } else {
            classDocSb.append(if (element.isBuiltin) "${SYM_BUILTIN} " else "")
            classDocSb.append(if (element.isAbstract) "${SYM_ABSTRACT} " else "")
            classDocSb.append("${SYM_CLASS} ")
            classDocSb.append("${element.name}\n")

            if (element.hasAncestors()) {
                classDocSb.append("$BMM_INDENT$SYM_INHERIT ")
                classDocSb.append(element.ancestors.keys.joinToString())
                classDocSb.append("\n")
            }
        }
        classDocSb.append ("\n")
        classStartDoc = classDocSb.toString()
    }

    override fun exitBmmClass(element: BmmClass) {
        val sb: StringBuilder = StringBuilder()

        sb.append (classStartDoc)
        featureGroupsDoc.forEach { fgName, fgDoc ->
            sb.append (fgDoc)
        }

        // FIXME: invariants

        sb.append(classEndDoc)

        textDoc = sb.toString()
    }

    /**
     * A map of feature group names to a map of feature names to their documentation strings.
     */
    private var currentFgName: String = ""

    override fun enterBmmFeatureGroup(element: BmmFeatureGroup) {
        currentFgName = element.name
        featureGroupsDoc[currentFgName] = "${SYM_FEATURE_GROUP} (${currentFgName})\n\n"
    }

    override fun enterBmmFeature(element: BmmFeature) {
        // feature documentation block comment
        val featureDoc: StringBuilder = StringBuilder(featureGroupsDoc[currentFgName])
        featureDoc.append( element.documentation.replace(
            BLOCK_COMMENT_MARKER,
            "$BMM_INDENT$BLOCK_COMMENT_LEADER"))

        // 'prop', 'func' etc, then the signature
        featureDoc.append("${BMM_INDENT}${BmmSyntaxDefinitions.syntax_metaname(element)} ${element.signatureString}")

        // for functions, see if there are aliases
        if (element is BmmFunction && element.operatorDefinition != null) {
            featureDoc.append("\n${BMM_INDENT2}${SYM_ALIAS}\n${BMM_INDENT3}")
            featureDoc.append(element.operatorDefinition!!.symbols.joinToString())
            featureDoc.append(" ${SYM_STMT_TERMINATOR}\n${BMM_INDENT2}")
        }

        // for functions and procedures, output pre- and post-conditions

        // final line ';' and newline
        featureDoc.append("${SYM_STMT_TERMINATOR}\n\n")

        featureGroupsDoc[currentFgName] = featureDoc.toString()
    }

    override fun createElExpressionVisitor(): ElExpressionVisitor {
        return NullElExpressionVisitor()
    }

    /**
     * A recording visitor for ElExpression elements.
     */
    class NullElExpressionVisitor() : ElExpressionVisitor() {
    }
}