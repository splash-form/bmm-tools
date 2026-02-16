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
 * Write out native Bmml syntax, including in flat form
 */
abstract class BmmClassWriter() : BmmClassVisitor() {

    /**
     * The output
     */
    var textDoc: String = ""

    var classStartDoc: String = ""

    val featureGroupsDoc: MutableMap<String, String> = mutableMapOf()

    val invariantsDoc: MutableMap<String, String> = mutableMapOf()

    var classEndDoc: String = ""

    override fun createElExpressionVisitor(): ElExpressionVisitor {
        return NullElExpressionVisitor()
    }

    override fun reset() {
        textDoc = ""
        classStartDoc = ""
        featureGroupsDoc.clear()
        invariantsDoc.clear()
        classEndDoc = ""
    }

    /**
     * A recording visitor for ElExpression elements.
     */
    class NullElExpressionVisitor() : ElExpressionVisitor() {
    }
}