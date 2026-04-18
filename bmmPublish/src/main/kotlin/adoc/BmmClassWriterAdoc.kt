package adoc

import definitions.BmmDefinitions
import bmmModel.feature.BmmConstant
import bmmModel.feature.BmmContainerProperty
import bmmModel.feature.BmmFeature
import bmmModel.feature.BmmFunction
import bmmModel.feature.BmmIndexedContainerProperty
import bmmModel.feature.BmmProcedure
import bmmModel.feature.BmmProperty
import bmmModel.feature.BmmSingleton
import bmmModel.feature.BmmTaggedExpression
import bmmModel.feature.BmmUnitaryProperty
import bmmModel.metaClass.BmmClass
import bmmModel.metaClass.BmmEnumeration
import bmmModel.metaClass.BmmFeatureGroup
import bmmModel.type.BmmType
import bmmSerialiser.BmmSyntaxDefinitions
import org.splashform.app.BmmClassWriter
import splash.SplashDefinitions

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
                .map { it -> linkForClass(it.value.definingClass) }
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
        exitInstantiableFeature(element)
    }

    override fun exitBmmSingleton(element: BmmSingleton) {
        exitInstantiableFeature(element)
    }

    override fun exitBmmFunction(element: BmmFunction) {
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
            element.parameters.values.map { p -> p.signatureTypeAssociatedClass(::linkForClass)}.toList(),
            element.bmmType.typeSignatureAssociatedClass(::linkForClass),
            featureCmt,
            element.preConditions.map { it -> it.toString() }.toList(),
            element.postConditions.map { it -> it.toString() }.toList(),
            if (element.operatorDefinition != null) element.operatorDefinition!!.symbols.joinToString(", ") else ""
            ))
    }

    override fun exitBmmProcedure(element: BmmProcedure) {
        // for functions and procedures, output pre- and post-conditions
        featureDoc.append(classTpl.makeProcedureRow(
            element.isAbstract,
            BmmSyntaxDefinitions.syntaxFeatureMetaType(element),
            element.name,
            element.parameters.values.map { p -> p.signatureTypeAssociatedClass(::linkForClass)}.toList(),
            featureCmt,
            element.preConditions.map { it -> it.toString() }.toList(),
            element.postConditions.map { it -> it.toString() }.toList()
        ))
    }

    private fun exitInstantiableFeature(element:BmmFeature) {
        featureDoc.append(classTpl.makePropertyRow(
            BmmSyntaxDefinitions.syntaxFeatureMetaType(element),
            element.name,
            element.bmmType.typeSignatureAssociatedClass(::linkForClass),
            if (element is BmmProperty && element.isNullable) "0..1" else "",
            featureCmt
        ))
    }

    private var featureDoc = StringBuilder()
    private var featureCmt =  ""

    override fun enterInvariant(inv: BmmTaggedExpression) {
        invariantsDoc.add(classTpl.makeInvariant( inv.toString()))
    }

    /**
     * convert a type to a link pointing to the documentation of its class
     */
    private fun linkForClass (bmmClass: BmmClass): String {
        val pkgChain = bmmClass.packagePath.split(BmmDefinitions.PACKAGE_NAME_DELIMITER)
        val xrefTail = ".adoc#_class_${bmmClass.name.lowercase()}[${bmmClass.name}]"

        //
        // In the SPLASH system, the 'domain' level has top-level packages that are the names of
        // domains, e.g. 'healthcare'; the names of pages for this level follow the structure
        //   domain:domain-healthcare-care_record.adoc, where the first 'domain' is an Antora
        // component name.
        //
        // For other levels, the pattern is:
        //   foundation:foundation-social_entity.adoc
        //
        val xrefHead =
            if (pkgChain[0] == SplashDefinitions.DOMAIN_COMPONENT_NAME)
                "xref:${pkgChain[0]}:${pkgChain[0]}-${pkgChain[1]}-${pkgChain[2]}"
            else
                "xref:${pkgChain[0]}:${pkgChain[0]}-${pkgChain[1]}"

        return "$xrefHead$xrefTail"
    }
}