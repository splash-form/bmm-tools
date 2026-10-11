package org.splashform.adoc

import org.splashform.bmmModel.metaModel.feature.BmmConstant
import org.splashform.bmmModel.metaModel.feature.BmmContainerProperty
import org.splashform.bmmModel.metaModel.feature.BmmFeature
import org.splashform.bmmModel.metaModel.feature.BmmFunction
import org.splashform.bmmModel.metaModel.feature.BmmIndexedContainerProperty
import org.splashform.bmmModel.metaModel.feature.BmmProcedure
import org.splashform.bmmModel.metaModel.feature.BmmProperty
import org.splashform.bmmModel.metaModel.feature.BmmSingleton
import org.splashform.bmmModel.metaModel.feature.BmmTaggedExpression
import org.splashform.bmmModel.metaModel.feature.BmmUnitaryProperty
import org.splashform.bmmModel.metaModel.metaClass.BmmClass
import org.splashform.bmmModel.metaModel.metaClass.BmmEnumeration
import org.splashform.bmmModel.metaModel.metaClass.BmmFeatureGroup
import org.splashform.bmmModel.definitions.BmmSyntaxDefinitions
import org.splashform.publisher.BmmClassWriter
import org.splashform.splash.SplashPublishDefinitions

/**
 * Write out Asciidoc syntax, including in flat form
 */
class BmmClassWriterAdoc() : BmmClassWriter() {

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
            if (propertiesView) "" else element.documentation
                .replace(BmmSyntaxDefinitions.BLOCK_COMMENT_MARKER, "")
                .replace(AdocClassTemplate.ADOC_TABLE_SEP, AdocClassTemplate.ADOC_TABLE_SEP_QUOTED)
                .trim())
        )

        // class inheritance row
        if (!propertiesView && element.hasAncestors()) {
            inheritanceDoc = classTpl.makeClassInheritanceBlock(element.inheritanceParents
                .map { it -> SplashPublishDefinitions.adocLinkForClass(it.value.definingClass) }
                .toList())
        }

        classStartDoc = classDocSb.toString()
    }

    // Called after enterBmmClass, before enterBmmFeatureGroup
    override fun enterBmmEnumeration(element: BmmEnumeration) {
        val enumDocSb: StringBuilder = StringBuilder()
        enumDocSb.append(classTpl.makeFeatureGroup("values"))
        element.itemNames.forEachIndexed { index, name ->
            val itemDoc = element.itemDocs[index].replace(BmmSyntaxDefinitions.BLOCK_COMMENT_MARKER, "")

            enumDocSb.append(classTpl.makeEnumValue(name,
                element.itemValues[index].valueLiteral,
                itemDoc))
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

        if (invariantsDoc.isNotEmpty())
            sb.append(classTpl.makeInvariantSection(invariantsDoc))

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
        featureDoc = StringBuilder(featureGroupsDoc[currentFgName])

        featureCmt = element.documentation
            .replace(BmmSyntaxDefinitions.BLOCK_COMMENT_MARKER, "")
            .replace(AdocClassTemplate.ADOC_TABLE_SEP, AdocClassTemplate.ADOC_TABLE_SEP_QUOTED)
            .trim()

        // 'prop', 'func' etc, then the signature
        //featureDoc.append("${BmmSyntaxDefinitions.syntax_metaname(element)} ${element.signatureString}")
    }
    override fun exitBmmFeature(element: BmmFeature) {
        featureGroupsDoc[currentFgName] = featureDoc.toString()
    }

    override fun exitBmmProperty(element: BmmProperty) {
        exitInstantiableFeature(element)
    }

    override fun exitBmmUnitaryProperty(element: BmmUnitaryProperty) {
        exitInstantiableFeature(element)
    }

    override fun exitBmmContainerProperty(element: BmmContainerProperty) {
        exitInstantiableFeature(element)
    }

    override fun exitBmmIndexedContainerProperty(element: BmmIndexedContainerProperty) {
        exitInstantiableFeature(element)
    }

    override fun exitBmmConstant(element: BmmConstant) {
        // we do an adjustment on the element.generator, which might contain newlines; to make
        // it work in adoc, we need to inject asciidoc line continue markers (space+plus)
        featureDoc.append(classTpl.makeConstRow(
            BmmSyntaxDefinitions.syntaxFeatureMetaType(element),
            element.name,
            element.bmmType.typeSignatureAssociatedClass(SplashPublishDefinitions::adocLinkForClass),
            "",
            featureCmt,
            element.generator.toString().replace("\n", " +\n"))
        )
    }

    override fun exitBmmSingleton(element: BmmSingleton) {
        exitInstantiableFeature(element)
    }

    override fun exitBmmFunction(element: BmmFunction) {
        // for functions and procedures, output pre- and post-conditions
        featureDoc.append(classTpl.makeFunctionRow(
            element.override != null && !flatView,
            element.isAbstract,
            BmmSyntaxDefinitions.syntaxFeatureMetaType(element),
            element.name,
            element.parameters.values.map { p -> p.signatureTypeAssociatedClass(SplashPublishDefinitions::adocLinkForClass)}.toList(),
            element.bmmType.typeSignatureAssociatedClass(SplashPublishDefinitions::adocLinkForClass),
            featureCmt,
            element.preConditions.map { it -> it.toString() }.toList(),
            element.postConditions.map { it -> it.toString() }.toList(),
            if (element.operatorDefinition != null) element.operatorDefinition!!.symbols.joinToString(", ") else ""
            ))
    }

    override fun exitBmmProcedure(element: BmmProcedure) {
        // for functions and procedures, output pre- and post-conditions
        featureDoc.append(classTpl.makeProcedureRow(
            element.override != null && !flatView,
            element.isAbstract,
            BmmSyntaxDefinitions.syntaxFeatureMetaType(element),
            element.name,
            element.parameters.values.map { p -> p.signatureTypeAssociatedClass(SplashPublishDefinitions::adocLinkForClass)}.toList(),
            featureCmt,
            element.preConditions.map { it -> it.toString() }.toList(),
            element.postConditions.map { it -> it.toString() }.toList()
        ))
    }

    private fun exitInstantiableFeature(element:BmmFeature) {
        featureDoc.append(classTpl.makePropertyRow(
            element.override != null && !propertiesView && !flatView,
            if (!propertiesView) BmmSyntaxDefinitions.syntaxFeatureMetaType(element) else "",
            element.name,
            element.bmmType.typeSignatureAssociatedClass(SplashPublishDefinitions::adocLinkForClass),
            if (element is BmmProperty && element.isNullable)
                                "0..1"
                            else if (!propertiesView) "" else "1",
            featureCmt
        ))
    }

    private var featureDoc = StringBuilder()
    private var featureCmt =  ""

    override fun enterInvariant(inv: BmmTaggedExpression) {
        if (!propertiesView)
            invariantsDoc.add(classTpl.makeInvariant( inv.toString()))
    }

}