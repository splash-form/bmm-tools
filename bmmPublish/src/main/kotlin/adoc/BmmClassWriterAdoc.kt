package adoc

import bmmModel.definitions.BmmDefinitions
import bmmModel.feature.BmmFeature
import bmmModel.feature.BmmFunction
import bmmModel.feature.BmmProperty
import bmmModel.metaClass.BmmClass
import bmmModel.metaClass.BmmEnumeration
import bmmModel.metaClass.BmmFeatureGroup
import bmmModel.type.BmmContainerType
import bmmModel.type.BmmGenericType
import bmmModel.type.BmmIndexedContainerType
import bmmModel.type.BmmModelType
import bmmModel.type.BmmParameterType
import bmmModel.type.BmmType
import bmmSerialiser.BmmSyntaxDefinitions
import org.splashform.app.BmmClassWriter

/**
 * Write out Asciidoc syntax, including in flat form
 */
class BmmClassWriterAdoc : BmmClassWriter() {

    val classTpl: AdocClassTemplate = AdocClassTemplate()

    // Will be performed on all meta-class types
    override fun enterBmmClass(element: BmmClass) {
        // save class name, for later use
        bmmClass = element

        val classDocSb: StringBuilder = StringBuilder()

        // Fixed start of table
        classDocSb.append(classTpl.makeClassPreamble())

        // Class header section
        classDocSb.append(classTpl.makeClassStart(
            if (element.isBuiltin) "${BmmSyntaxDefinitions.SYM_BUILTIN} " else "",
            if (element.isAbstract) "${BmmSyntaxDefinitions.SYM_ABSTRACT} " else "",
            element.type.typeSignature,
            element.metaTypeName,
            element.documentation
                .replace(BmmSyntaxDefinitions.BLOCK_COMMENT_MARKER, "")
                .replace(AdocClassTemplate.ADOC_TABLE_SEP, AdocClassTemplate.ADOC_TABLE_SEP_QUOTED)
                .trim())
        )

        // class inheritance row
        if (element.hasAncestors()) {
            inheritanceDoc = classTpl.makeClassInheritanceBlock(element.inheritanceParents
                .map { it -> it.value.definingClass }
                .toList())
        }

        classStartDoc = classDocSb.toString()
    }

    // Called after enterBmmClass, before enterBmmFeatureGroup
    override fun enterBmmEnumeration(element: BmmEnumeration) {
        val enumDocSb: StringBuilder = StringBuilder()
        enumDocSb.append(classTpl.makeFeatureGroup("values"))
        element.itemNames.forEachIndexed { index, name ->
            enumDocSb.append(classTpl.makeEnumValue(name, element.itemValues[index].valueLiteral, ""))
        }
        featureGroupsDoc["values"] = enumDocSb.toString()
    }

    override fun exitBmmClass(element: BmmClass) {
        val sb: StringBuilder = StringBuilder()

        sb.append (classStartDoc)
        sb.append(inheritanceDoc)

        featureGroupsDoc.forEach { fgName, fgDoc ->
            sb.append (fgDoc)
        }

        // FIXME: invariants

        sb.append(classTpl.makeClassEnd())

        textDoc = sb.toString()
    }


    private var currentFgName: String = ""

    override fun enterBmmFeatureGroup(element: BmmFeatureGroup) {
        currentFgName = element.name
        featureGroupsDoc[currentFgName] = classTpl.makeFeatureGroup(currentFgName)
    }

    override fun enterBmmFeature(element: BmmFeature) {
        // feature documentation block comment
        val featureDoc: StringBuilder = StringBuilder(featureGroupsDoc[currentFgName])

        val featureCmt =  element.documentation
            .replace(BmmSyntaxDefinitions.BLOCK_COMMENT_MARKER, "")
            .replace(AdocClassTemplate.ADOC_TABLE_SEP, AdocClassTemplate.ADOC_TABLE_SEP_QUOTED)
            .trim()

        // Have t do the generic parameters separately because we are adding links to them
        // TODO: replace with use of BMM visitor that wraps every class with a link text
        val featureTypeGenerics = mutableListOf<String>()
        when (element.bmmType) {
            is BmmGenericType ->
                featureTypeGenerics.addAll(
                    (element.bmmType as BmmGenericType).genericParameters
                    .map { it -> it.typeSignature }
                    .toList())

            is BmmIndexedContainerType -> {
                featureTypeGenerics.add((element.bmmType as BmmIndexedContainerType).indexType.typeSignature)
                featureTypeGenerics.add((element.bmmType as BmmIndexedContainerType).itemType.typeSignature)
            }

            is BmmContainerType ->
                featureTypeGenerics.add((element.bmmType as BmmContainerType).itemType.typeSignature)
        }

        if (element is BmmFunction){
            // for functions, see if there are aliases
            if (element.operatorDefinition != null) {
//                featureDoc.append("\n${BMM_INDENT2}${SYM_ALIAS}\n${BMM_INDENT3}")
//                featureDoc.append(element.operatorDefinition!!.symbols.joinToString())
//                featureDoc.append(" ${SYM_STMT_TERMINATOR}\n${BMM_INDENT2}")
            }

            // for functions and procedures, output pre- and post-conditions
            featureDoc.append(classTpl.makeFunctionRow(
                element.isAbstract,
                BmmSyntaxDefinitions.syntaxFeatureMetaType(element),
                element.name,
                element.parameters
                    .map {it -> it.signatureString}
                    .toList(),
                baseClassOfType(element.bmmType),
                featureTypeGenerics,
                featureCmt
            ))
        } else {
            featureDoc.append(classTpl.makePropertyRow(
                BmmSyntaxDefinitions.syntaxFeatureMetaType(element),
                element.name,
                baseClassOfType(element.bmmType),
                featureTypeGenerics,
                if (element is BmmProperty && element.isNullable) "0..1" else "",
                featureCmt
            ))
        }

        // 'prop', 'func' etc, then the signature
        //featureDoc.append("${BmmSyntaxDefinitions.syntax_metaname(element)} ${element.signatureString}")

        featureGroupsDoc[currentFgName] = featureDoc.toString()
    }

    /**
     * Generate a technical base class from a BmmType.
     * TODO: we don't need this when we replace the type link injection with a visitor
     */
    private fun baseClassOfType(bmmType: BmmType): BmmClass? {
        return when (bmmType) {
            is BmmModelType -> bmmType.definingClass
            is BmmIndexedContainerType -> bmmType.containerClass
            is BmmContainerType -> bmmType.containerClass
            else -> null
        }
    }
}