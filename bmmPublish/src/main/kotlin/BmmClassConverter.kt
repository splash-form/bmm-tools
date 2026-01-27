package org.splashform.app

import Formatter
import bmmModel.metaClass.BmmClass
import bmmModel.metaClass.BmmEnumeration
import bmmSerailiser.BmmSyntaxDefinitions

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
            classDoc += "${BmmSyntaxDefinitions.SYM_ENUMERATION} "
            classDoc += "${bmmClass.name}\n"
            inheritanceDoc += BmmSyntaxDefinitions.BMM_INDENT
            inheritanceDoc += "${BmmSyntaxDefinitions.SYM_BASE_TYPE} "
            inheritanceDoc += bmmClass.ancestors.keys.joinToString()
            inheritanceDoc += "\n"
        } else {
            classDoc += if (bmmClass.isBuiltin) "${BmmSyntaxDefinitions.SYM_BUILTIN} " else ""
            classDoc += if (bmmClass.isAbstract) "${BmmSyntaxDefinitions.SYM_ABSTRACT} " else ""
            classDoc += "${BmmSyntaxDefinitions.SYM_CLASS} "
            classDoc += "${bmmClass.name}\n"

            if (bmmClass.hasAncestors()) {
                inheritanceDoc += BmmSyntaxDefinitions.BMM_INDENT
                inheritanceDoc += "${BmmSyntaxDefinitions.SYM_INHERIT} "
                inheritanceDoc += bmmClass.ancestors.keys.joinToString()
                inheritanceDoc += "\n"
            }
        }

        // -------- features --------
        val featGroups = if (isFlat) bmmClass.flatFeatureGroups else bmmClass.featureGroups
        featGroups.forEach { fgName, fg ->
            val fgDoc: MutableMap<String, String> = mutableMapOf()
            fg.features.forEach { feature ->
                fgDoc[feature.name] = "${feature.documentation}"
                fgDoc[feature.name] += "${BmmSyntaxDefinitions.BMM_INDENT}${feature.signatureString};\n"
            }
            featureGroupsDoc[fg.name] = fgDoc
        }

        // -------- invariants --------
        // bmmClass

    }

    fun generateText() {
        val sb: StringBuilder = StringBuilder()

        sb.append("${classDoc}\n")

        sb.append("${inheritanceDoc}\n")

        featureGroupsDoc.forEach { fgName, fg ->
            val fgDoc: MutableMap<String, String> = mutableMapOf()
            // FIXME: just fake this for initial test
            sb.append("${BmmSyntaxDefinitions.SYM_FEATURE_GROUP} (${fgName})\n\n")

            fg.forEach { _, featureDoc ->
                sb.append("$featureDoc\n\n")
            }
        }

        // FIXME: invariants

        sb.append("\n${BmmSyntaxDefinitions.SYM_END}\n")

        textDoc = sb.toString()
    }
}