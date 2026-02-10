package org.splashform.app

import Formatter
import bmmModel.feature.BmmFunction
import bmmModel.metaClass.BmmClass
import bmmModel.metaClass.BmmEnumeration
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

/**
 * Naive implementation for now; replace with BMM visitor at some point
 */
class BmmClassWriterBmml(bmmClass: BmmClass, formatter: Formatter, isFlat: Boolean) {

    val bmmClass: BmmClass = bmmClass

    val isFlat = isFlat

    var classDoc: String = ""

    var inheritanceDoc: String = ""

    val featureGroupsDoc: MutableMap<String, Map<String, String>> = mutableMapOf()

    val invariantsDoc: MutableMap<String, String> = mutableMapOf()

    var textDoc: String = ""

    fun process() {
        build()
        generateText()
    }

    fun build() {
        // -------- class --------
        val classDocSb: StringBuilder = StringBuilder()
        val inhDocSb: StringBuilder = StringBuilder()

        val classCmt = bmmClass.documentation.replace(
            BLOCK_COMMENT_MARKER,
            BLOCK_COMMENT_LEADER)

        classDocSb.append("$classCmt\n")

        // FIXME: just fake this for initial test
        if (bmmClass is BmmEnumeration) {
            classDocSb.append("${SYM_ENUMERATION} ")
            classDocSb.append("${bmmClass.name}\n")
            inhDocSb.append("$BMM_INDENT$SYM_BASE_TYPE ")
            inhDocSb.append(bmmClass.ancestors.keys.joinToString())
            inhDocSb.append("\n")
        } else {
            classDocSb.append(if (bmmClass.isBuiltin) "${SYM_BUILTIN} " else "")
            classDocSb.append(if (bmmClass.isAbstract) "${SYM_ABSTRACT} " else "")
            classDocSb.append("${SYM_CLASS} ")
            classDocSb.append("${bmmClass.name}\n")

            if (bmmClass.hasAncestors()) {
                inhDocSb.append("$BMM_INDENT$SYM_INHERIT ")
                inhDocSb.append(bmmClass.ancestors.keys.joinToString())
                inhDocSb.append("\n")
            }
        }
        classDoc = classDocSb.toString()
        inheritanceDoc = inhDocSb.toString()

        // -------- features --------
        val featGroups = if (isFlat) bmmClass.flatFeatureGroups else bmmClass.featureGroups
        featGroups.forEach { fgName, fg ->
            val fgDoc: MutableMap<String, String> = mutableMapOf()
            fg.features.forEach { feature ->
                // documentation block comment
                val featureDoc: StringBuilder = StringBuilder()
                val featureComment = feature.documentation.replace(
                    BLOCK_COMMENT_MARKER,
                    "$BMM_INDENT$BLOCK_COMMENT_LEADER")
                featureDoc.append(featureComment)

                // 'prop', 'func' etc, then the signature
                featureDoc.append("${BMM_INDENT}${BmmSyntaxDefinitions.syntax_metaname(feature)} ${feature.signatureString}")

                // for functions, see if there are aliases
                if (feature is BmmFunction && feature.operatorDefinition != null) {
                    featureDoc.append("\n${BMM_INDENT2}${SYM_ALIAS}\n${BMM_INDENT3}")
                    featureDoc.append(feature.operatorDefinition!!.symbols.joinToString())
                    featureDoc.append(" ${SYM_STMT_TERMINATOR}\n${BMM_INDENT2}")
                }

                // for functions and procedures, output pre- and post-conditions

                // final line ';' and newline
                featureDoc.append("${SYM_STMT_TERMINATOR}\n")

                fgDoc[feature.name] = featureDoc.toString()

            }
            featureGroupsDoc[fg.name] = fgDoc
        }

        // -------- invariants --------
        // bmmClass

    }

    fun generateText() {
        val sb: StringBuilder = StringBuilder()

        sb.append("${classDoc}")

        sb.append("${inheritanceDoc}\n")

        featureGroupsDoc.forEach { fgName, fg ->
            // FIXME: just fake this for initial test
            sb.append("${SYM_FEATURE_GROUP} (${fgName})\n\n")

            fg.forEach { _, featureDoc ->
                sb.append("$featureDoc\n")
            }
        }

        // FIXME: invariants

        sb.append("\n${SYM_END}\n")

        textDoc = sb.toString()
    }
}