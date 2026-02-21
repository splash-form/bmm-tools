package bmml

import bmmModel.feature.BmmFeature
import bmmModel.feature.BmmFunction
import bmmModel.metaClass.BmmClass
import bmmModel.metaClass.BmmEnumeration
import bmmModel.metaClass.BmmEnumerationInteger
import bmmModel.metaClass.BmmEnumerationString
import bmmModel.metaClass.BmmFeatureGroup
import bmmSerialiser.BmmSyntaxDefinitions
import org.splashform.app.BmmClassWriter

/**
 * Write out native Bmml syntax, including in flat form
 */
class BmmClassWriterBmml() : BmmClassWriter() {

    // Will be performed on all meta-class types
    override fun enterBmmClass(element: BmmClass) {
        val classDocSb: StringBuilder = StringBuilder()

        val classCmt = element.documentation.replace(
            BmmSyntaxDefinitions.BLOCK_COMMENT_MARKER,
            "${BmmSyntaxDefinitions.BLOCK_COMMENT_LEADER} "
        )
        classDocSb.append("$classCmt\n")

        classDocSb.append(if (element.isBuiltin) "${BmmSyntaxDefinitions.SYM_BUILTIN} " else "")
        classDocSb.append(if (element.isAbstract) "${BmmSyntaxDefinitions.SYM_ABSTRACT} " else "")
        classDocSb.append("${element.metaTypeName} ")
        classDocSb.append("${element.name}\n")

        if (element is BmmEnumeration) {
            classDocSb.append("${BmmSyntaxDefinitions.BMM_INDENT}${BmmSyntaxDefinitions.SYM_BASE_TYPE} ")
            classDocSb.append(element.ancestors.keys.joinToString())
            classDocSb.append("\n")
        } else {
            if (element.hasAncestors()) {
                classDocSb.append("${BmmSyntaxDefinitions.BMM_INDENT}${BmmSyntaxDefinitions.SYM_INHERIT} ")
                classDocSb.append(element.ancestors.keys.joinToString())
                classDocSb.append("\n")
            }
        }
        classDocSb.append ("\n")
        classStartDoc = classDocSb.toString()
    }

    // Called after enterBmmClass, before enterBmmFeatureGroup
    override fun enterBmmEnumerationInteger(element: BmmEnumerationInteger) {
        val enumDocSb: StringBuilder = StringBuilder()
        element.itemNames.forEachIndexed { index, name ->
            enumDocSb.append("${BmmSyntaxDefinitions.BMM_INDENT2}$name (${element.itemValues[index].value})\n\n")
        }
        featureGroupsDoc["values"] = enumDocSb.toString()
    }

    // Called after enterBmmClass, before enterBmmFeatureGroup
    override fun enterBmmEnumerationString(element: BmmEnumerationString) {
        val enumDocSb: StringBuilder = StringBuilder()
        element.itemNames.forEachIndexed { index, name ->
            enumDocSb.append("${BmmSyntaxDefinitions.BMM_INDENT2}$name (\"${element.itemValues[index].value}\")\n\n")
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
        val featureDoc: StringBuilder = StringBuilder(featureGroupsDoc[currentFgName])
        featureDoc.append( element.documentation.replace(
            BmmSyntaxDefinitions.BLOCK_COMMENT_MARKER,
            "${BmmSyntaxDefinitions.BMM_INDENT}${BmmSyntaxDefinitions.BLOCK_COMMENT_LEADER} "))

        // 'prop', 'func' etc, then the signature
        featureDoc.append("${BmmSyntaxDefinitions.BMM_INDENT}${BmmSyntaxDefinitions.syntaxFeatureMetaType(element)} ${element.signatureString}")

        // for functions, see if there are aliases
        if (element is BmmFunction && element.operatorDefinition != null) {
            featureDoc.append("\n${BmmSyntaxDefinitions.BMM_INDENT2}${BmmSyntaxDefinitions.SYM_ALIAS}\n${BmmSyntaxDefinitions.BMM_INDENT3}")
            featureDoc.append(element.operatorDefinition!!.symbols.joinToString())
            featureDoc.append(" ${BmmSyntaxDefinitions.SYM_STMT_TERMINATOR}\n${BmmSyntaxDefinitions.BMM_INDENT2}")
        }

        // for functions and procedures, output pre- and post-conditions

        // final line ';' and newline
        featureDoc.append("${BmmSyntaxDefinitions.SYM_STMT_TERMINATOR}\n\n")

        featureGroupsDoc[currentFgName] = featureDoc.toString()
    }
}