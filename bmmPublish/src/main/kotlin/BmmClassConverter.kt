package org.splashform.app

import Formatter
import bmmModel.feature.BmmFunction
import bmmModel.metaClass.BmmClass
import bmmModel.metaClass.BmmEnumeration
import bmmSerailiser.BmmSyntaxDefinitions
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
 * Naive implementation for now; replace with visitor at some point
 */
class BmmClassConverter(bmmClass: BmmClass,formatter: Formatter, isFlat: Boolean) {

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
        classDoc += "${bmmClass.documentation}\n"

        // FIXME: just fake this for initial test
        if (bmmClass is BmmEnumeration) {
            classDoc += "${SYM_ENUMERATION} "
            classDoc += "${bmmClass.name}\n"
            inheritanceDoc += BMM_INDENT
            inheritanceDoc += "${SYM_BASE_TYPE} "
            inheritanceDoc += bmmClass.ancestors.keys.joinToString()
            inheritanceDoc += "\n"
        } else {
            classDoc += if (bmmClass.isBuiltin) "${SYM_BUILTIN} " else ""
            classDoc += if (bmmClass.isAbstract) "${SYM_ABSTRACT} " else ""
            classDoc += "${SYM_CLASS} "
            classDoc += "${bmmClass.name}\n"

            if (bmmClass.hasAncestors()) {
                inheritanceDoc += BMM_INDENT
                inheritanceDoc += SYM_INHERIT
                inheritanceDoc += bmmClass.ancestors.keys.joinToString()
                inheritanceDoc += "\n"
            }
        }

        // -------- features --------
        val featGroups = if (isFlat) bmmClass.flatFeatureGroups else bmmClass.featureGroups
        featGroups.forEach { fgName, fg ->
            val fgDoc: MutableMap<String, String> = mutableMapOf()
            fg.features.forEach { feature ->
                // documentation block comment
                fgDoc[feature.name] = feature.documentation

                // 'prop', 'func' etc, then the signature
                fgDoc[feature.name] += "${BMM_INDENT}${BmmSyntaxDefinitions.syntax_metaname(feature)} ${feature.signatureString}\n"

                // for functions, see if there are aliases
                if (feature is BmmFunction && feature.operatorDefinition != null) {
                    fgDoc[feature.name] += "${BMM_INDENT2}${SYM_ALIAS}\n${BMM_INDENT3}"
                    fgDoc[feature.name] += feature.operatorDefinition!!.symbols.joinToString()
                    fgDoc[feature.name] += " ${SYM_STMT_TERMINATOR}\n"
                }

                // final line ';'
                fgDoc[feature.name] += "${BMM_INDENT2}${SYM_STMT_TERMINATOR}\n"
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