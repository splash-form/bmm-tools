package org.splashform.app

import template.AdocModuleTemplate
import bmmModel.feature.BmmFeature
import bmmModel.feature.BmmFunction
import bmmModel.feature.BmmProperty
import bmmModel.metaClass.BmmClass
import bmmModel.metaClass.BmmEnumerationInteger
import bmmModel.metaClass.BmmEnumerationString
import bmmModel.metaClass.BmmFeatureGroup
import bmmModel.type.BmmGenericType
import bmmSerialiser.BmmSyntaxDefinitions
import bmmSerialiser.BmmSyntaxDefinitions.BLOCK_COMMENT_MARKER
import bmmSerialiser.BmmSyntaxDefinitions.SYM_ABSTRACT
import bmmSerialiser.BmmSyntaxDefinitions.SYM_BUILTIN


/**
 * Write out Asciidoc syntax, including in flat form
 */
class BmmClassWriterAdoc : BmmClassWriter() {

    val adocTemplate: AdocModuleTemplate = AdocModuleTemplate()

    // Will be performed on all meta-class types
    override fun enterBmmClass(element: BmmClass) {
        val classDocSb: StringBuilder = StringBuilder()

        // Fixed start of table
        classDocSb.append(adocTemplate.makeTableStart())

        // Class header section
        classDocSb.append(adocTemplate.makeModuleSectionBlock(
            if (element.isBuiltin) "${SYM_BUILTIN} " else "",
            if (element.isAbstract) "${SYM_ABSTRACT} " else "",
            element.name,
            element.metaTypeName,
            element.documentation
                .replace(BLOCK_COMMENT_MARKER, "")
                .replace(AdocModuleTemplate.ADOC_TABLE_SEP, AdocModuleTemplate.ADOC_TABLE_SEP_QUOTED)
                .trim())
        )

        // class inheritance row
        if (element.hasAncestors()) {
            classDocSb.append(adocTemplate.makeModuleInheritanceBlock(element.ancestors.keys.toList()))
        }

        classStartDoc = classDocSb.toString()
    }

    // Called after enterBmmClass, before enterBmmFeatureGroup
    override fun enterBmmEnumerationInteger(element: BmmEnumerationInteger) {
        val enumDocSb: StringBuilder = StringBuilder()
        enumDocSb.append(adocTemplate.makeFeatureGroupSectionRow("values"))
        element.itemNames.forEachIndexed { index, name ->
            enumDocSb.append(adocTemplate.makeEnumValueRow(name, element.itemValues[index].valueLiteral, ""))
        }
        featureGroupsDoc["values"] = enumDocSb.toString()
    }

    // Called after enterBmmClass, before enterBmmFeatureGroup
    override fun enterBmmEnumerationString(element: BmmEnumerationString) {
        val enumDocSb: StringBuilder = StringBuilder()
        enumDocSb.append(adocTemplate.makeFeatureGroupSectionRow("values"))
        element.itemNames.forEachIndexed { index, name ->
            enumDocSb.append(adocTemplate.makeEnumValueRow(name, element.itemValues[index].valueLiteral, ""))
        }
        featureGroupsDoc["values"] = enumDocSb.toString()
    }

    override fun exitBmmClass(element: BmmClass) {
        val sb: StringBuilder = StringBuilder()

        sb.append (classStartDoc)
        featureGroupsDoc.forEach { fgName, fgDoc ->
            sb.append (fgDoc)
        }

        // FIXME: invariants

        sb.append(adocTemplate.makeTableEnd())

        textDoc = sb.toString()
    }


    private var currentFgName: String = ""

    override fun enterBmmFeatureGroup(element: BmmFeatureGroup) {
        currentFgName = element.name
        featureGroupsDoc[currentFgName] = adocTemplate.makeFeatureGroupSectionRow(currentFgName)
    }

    override fun enterBmmFeature(element: BmmFeature) {
        // feature documentation block comment
        val featureDoc: StringBuilder = StringBuilder(featureGroupsDoc[currentFgName])

        val featureCmt =  element.documentation
            .replace(BLOCK_COMMENT_MARKER, "")
            .replace(AdocModuleTemplate.ADOC_TABLE_SEP, AdocModuleTemplate.ADOC_TABLE_SEP_QUOTED)
            .trim()

        val featureTypeGenerics = mutableListOf<String>()
        if (element.bmmType is BmmGenericType)
            featureTypeGenerics.addAll ((element.bmmType as BmmGenericType).genericParameters
            .map {it -> it.typeName}
            .toList())

        if (element is BmmFunction){
            // for functions, see if there are aliases
            if (element.operatorDefinition != null) {
//                featureDoc.append("\n${BMM_INDENT2}${SYM_ALIAS}\n${BMM_INDENT3}")
//                featureDoc.append(element.operatorDefinition!!.symbols.joinToString())
//                featureDoc.append(" ${SYM_STMT_TERMINATOR}\n${BMM_INDENT2}")
            }

            // for functions and procedures, output pre- and post-conditions
            featureDoc.append(adocTemplate.makeFunctionRow(
                element.isAbstract,
                BmmSyntaxDefinitions.syntaxFeatureMetaType(element),
                element.name,
                element.parameters
                    .map {it -> it.signatureString}
                    .toList(),
                "",
                element.bmmType.typeName,
                featureTypeGenerics,
                featureCmt
            ))
        } else {
            featureDoc.append(adocTemplate.makePropertyRow(
                BmmSyntaxDefinitions.syntaxFeatureMetaType(element),
                element.name,
                "",
                element.bmmType.typeName,
                featureTypeGenerics,
                if (element is BmmProperty && element.isNullable) "0..1" else "",
                featureCmt
            ))
        }

        // 'prop', 'func' etc, then the signature
        //featureDoc.append("${BmmSyntaxDefinitions.syntax_metaname(element)} ${element.signatureString}")

        featureGroupsDoc[currentFgName] = featureDoc.toString()
    }
}