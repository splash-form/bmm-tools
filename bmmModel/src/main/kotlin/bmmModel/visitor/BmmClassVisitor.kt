package org.splashform.bmmModel.visitor

import org.splashform.bmmModel.metaModel.feature.BmmConstant
import org.splashform.bmmModel.metaModel.feature.BmmContainerProperty
import org.splashform.bmmModel.metaModel.feature.BmmFeature
import org.splashform.bmmModel.metaModel.feature.BmmFunction
import org.splashform.bmmModel.metaModel.feature.BmmIndexedContainerProperty
import org.splashform.bmmModel.metaModel.feature.BmmLocal
import org.splashform.bmmModel.metaModel.feature.BmmParameter
import org.splashform.bmmModel.metaModel.feature.BmmProcedure
import org.splashform.bmmModel.metaModel.feature.BmmProperty
import org.splashform.bmmModel.metaModel.feature.BmmResult
import org.splashform.bmmModel.metaModel.feature.BmmRoutine
import org.splashform.bmmModel.metaModel.feature.BmmSingleton
import org.splashform.bmmModel.metaModel.feature.BmmTaggedExpression
import org.splashform.bmmModel.metaModel.feature.BmmUnitaryProperty
import org.splashform.bmmModel.metaModel.feature.BmmVariable
import org.splashform.bmmModel.metaModel.metaClass.BmmClass
import org.splashform.bmmModel.metaModel.metaClass.BmmEnumeration
import org.splashform.bmmModel.metaModel.metaClass.BmmEnumerationInteger
import org.splashform.bmmModel.metaModel.metaClass.BmmEnumerationString
import org.splashform.bmmModel.metaModel.metaClass.BmmFeatureGroup
import org.splashform.bmmModel.metaModel.metaClass.BmmGenericClass
import org.splashform.bmmModel.metaModel.metaClass.BmmSimpleClass
import org.splashform.bmmModel.metaModel.statement.BmmActionTable
import org.splashform.bmmModel.metaModel.statement.BmmAssertion
import org.splashform.bmmModel.metaModel.statement.BmmAssignment
import org.splashform.bmmModel.metaModel.statement.BmmConditionalAction
import org.splashform.bmmModel.metaModel.statement.BmmBuiltinRoutine
import org.splashform.bmmModel.metaModel.statement.BmmRoutineDefinition
import org.splashform.bmmModel.metaModel.statement.BmmRoutineSpecification
import org.splashform.bmmModel.metaModel.statement.BmmSimpleStatement
import org.splashform.bmmModel.metaModel.statement.BmmStatement
import org.splashform.bmmModel.metaModel.statement.BmmStatementBlock
import org.splashform.bmmModel.metaModel.statement.BmmStatementItem
import org.splashform.bmmModel.metaModel.type.BmmFunctionType
import org.splashform.bmmModel.metaModel.type.BmmProcedureType
import org.splashform.bmmModel.metaModel.type.BmmRoutineType
import org.splashform.bmmModel.metaModel.type.BmmContainerType
import org.splashform.bmmModel.metaModel.type.BmmEffectiveType
import org.splashform.bmmModel.metaModel.type.BmmGenericType
import org.splashform.bmmModel.metaModel.type.BmmIndexedContainerType
import org.splashform.bmmModel.metaModel.type.BmmModelType
import org.splashform.bmmModel.metaModel.type.BmmParameterType
import org.splashform.bmmModel.metaModel.type.BmmPropertySignature
import org.splashform.bmmModel.metaModel.type.BmmSimpleType
import org.splashform.bmmModel.metaModel.type.BmmTupleType
import org.splashform.bmmModel.metaModel.type.BmmType
import org.splashform.bmmModel.metaModel.type.BmmUnitType
import org.splashform.bmmModel.metaModel.type.BmmUnitaryType
import elModel.visitor.ElExpressionVisitor

/**
 * Abstract visitor for traversing BmmClass structures.
 *
 * This visitor provides enter/exit methods for each element type in the
 * BmmClass hierarchy. The enter method is called before visiting children,
 * and the exit method is called after all children have been visited.
 *
 * Subclasses should override the methods for the element types they are
 * interested in. The default implementations do nothing.
 *
 * When encountering ElExpression elements (e.g., in BmmAssignment), the visitor
 * delegates to an ElExpressionVisitor obtained via the factory method
 * [createElExpressionVisitor].
 */
abstract class BmmClassVisitor {

    /**
     * reset visitor state, enabling re-entrant use
     */
    abstract fun reset()

    // ============== Factory ==============

    /**
     * Factory method to create an ElExpressionVisitor for traversing
     * expression trees encountered within BMM structures.
     */
    abstract fun createElExpressionVisitor(): ElExpressionVisitor

    // ============== BmmClass hierarchy ==============

    open fun enterBmmClass(element: BmmClass) {}
    open fun exitBmmClass(element: BmmClass) {}

    open fun enterBmmSimpleClass(element: BmmSimpleClass) {}
    open fun exitBmmSimpleClass(element: BmmSimpleClass) {}

    open fun enterBmmGenericClass(element: BmmGenericClass) {}
    open fun exitBmmGenericClass(element: BmmGenericClass) {}

    open fun enterBmmEnumeration(element: BmmEnumeration) {}
    open fun exitBmmEnumeration(element: BmmEnumeration) {}

    open fun enterBmmEnumerationInteger(element: BmmEnumerationInteger) {}
    open fun exitBmmEnumerationInteger(element: BmmEnumerationInteger) {}

    open fun enterBmmEnumerationString(element: BmmEnumerationString) {}
    open fun exitBmmEnumerationString(element: BmmEnumerationString) {}

    // ============== BmmFeatureGroup ==============

    open fun enterBmmFeatureGroup(element: BmmFeatureGroup) {}
    open fun exitBmmFeatureGroup(element: BmmFeatureGroup) {}

    /**
     * True if the iterator is to visit [group] of [bmmClass], with its features: all groups,
     * unless a visitor renders some itself (e.g. the values of an enumeration, in their short form).
     */
    open fun visitsFeatureGroup(bmmClass: BmmClass, group: BmmFeatureGroup): Boolean = true

    // ============== BmmFeature hierarchy ==============

    open fun enterBmmFeature(element: BmmFeature) {}
    open fun exitBmmFeature(element: BmmFeature) {}

    open fun enterBmmProperty(element: BmmProperty) {}
    open fun exitBmmProperty(element: BmmProperty) {}

    open fun enterBmmUnitaryProperty(element: BmmUnitaryProperty) {}
    open fun exitBmmUnitaryProperty(element: BmmUnitaryProperty) {}

    open fun enterBmmContainerProperty(element: BmmContainerProperty) {}
    open fun exitBmmContainerProperty(element: BmmContainerProperty) {}

    open fun enterBmmIndexedContainerProperty(element: BmmIndexedContainerProperty) {}
    open fun exitBmmIndexedContainerProperty(element: BmmIndexedContainerProperty) {}

    open fun enterBmmConstant(element: BmmConstant) {}
    open fun exitBmmConstant(element: BmmConstant) {}

    open fun enterBmmSingleton(element: BmmSingleton) {}
    open fun exitBmmSingleton(element: BmmSingleton) {}

    // ============== BmmRoutine hierarchy ==============

    open fun enterBmmRoutine(element: BmmRoutine) {}
    open fun exitBmmRoutine(element: BmmRoutine) {}

    open fun enterBmmFunction(element: BmmFunction) {}
    open fun exitBmmFunction(element: BmmFunction) {}

    open fun enterBmmProcedure(element: BmmProcedure) {}
    open fun exitBmmProcedure(element: BmmProcedure) {}


    open fun enterInvariant(inv: BmmTaggedExpression) {}
    open fun exitInvariant(inv: BmmTaggedExpression) {}

    // ============== BmmVariable hierarchy ==============

    open fun enterBmmVariable(element: BmmVariable) {}
    open fun exitBmmVariable(element: BmmVariable) {}

    open fun enterBmmParameter(element: BmmParameter) {}
    open fun exitBmmParameter(element: BmmParameter) {}

    open fun enterBmmLocal(element: BmmLocal) {}
    open fun exitBmmLocal(element: BmmLocal) {}

    open fun enterBmmResult(element: BmmResult) {}
    open fun exitBmmResult(element: BmmResult) {}

    // ============== BmmType hierarchy ==============

    open fun enterBmmType(element: BmmType) {}
    open fun exitBmmType(element: BmmType) {}

    open fun enterBmmUnitaryType(element: BmmUnitaryType) {}
    open fun exitBmmUnitaryType(element: BmmUnitaryType) {}

    open fun enterBmmParameterType(element: BmmParameterType) {}
    open fun exitBmmParameterType(element: BmmParameterType) {}

    open fun enterBmmEffectiveType(element: BmmEffectiveType) {}
    open fun exitBmmEffectiveType(element: BmmEffectiveType) {}

    open fun enterBmmSimpleType(element: BmmSimpleType) {}
    open fun exitBmmSimpleType(element: BmmSimpleType) {}

    open fun enterBmmGenericType(element: BmmGenericType) {}
    open fun exitBmmGenericType(element: BmmGenericType) {}

    open fun enterBmmContainerType(element: BmmContainerType) {}
    open fun exitBmmContainerType(element: BmmContainerType) {}

    open fun enterBmmIndexedContainerType(element: BmmIndexedContainerType) {}
    open fun exitBmmIndexedContainerType(element: BmmIndexedContainerType) {}

    open fun enterBmmUnitType(element: BmmUnitType) {}
    open fun exitBmmUnitType(element: BmmUnitType) {}

    open fun enterBmmTupleType(element: BmmTupleType) {}
    open fun exitBmmTupleType(element: BmmTupleType) {}

    open fun enterBmmPropertySignature(element: BmmPropertySignature) {}
    open fun exitBmmPropertySignature(element: BmmPropertySignature) {}

    open fun enterBmmRoutineType(element: BmmRoutineType) {}
    open fun exitBmmRoutineType(element: BmmRoutineType) {}

    open fun enterBmmFunctionType(element: BmmFunctionType) {}
    open fun exitBmmFunctionType(element: BmmFunctionType) {}

    open fun enterBmmProcedureType(element: BmmProcedureType) {}
    open fun exitBmmProcedureType(element: BmmProcedureType) {}

    open fun enterBmmModelType(element: BmmModelType) {}
    open fun exitBmmModelType(element: BmmModelType) {}

    // ============== BmmStatement hierarchy ==============

    open fun enterBmmStatementItem(element: BmmStatementItem) {}
    open fun exitBmmStatementItem(element: BmmStatementItem) {}

    open fun enterBmmStatementBlock(element: BmmStatementBlock) {}
    open fun exitBmmStatementBlock(element: BmmStatementBlock) {}

    open fun enterBmmStatement(element: BmmStatement) {}
    open fun exitBmmStatement(element: BmmStatement) {}

    open fun enterBmmSimpleStatement(element: BmmSimpleStatement) {}
    open fun exitBmmSimpleStatement(element: BmmSimpleStatement) {}

    open fun enterBmmAssignment(element: BmmAssignment) {}
    open fun exitBmmAssignment(element: BmmAssignment) {}

    open fun enterBmmAssertion(element: BmmAssertion) {}
    open fun exitBmmAssertion(element: BmmAssertion) {}

    open fun enterBmmActionTable(element: BmmActionTable) {}
    open fun exitBmmActionTable(element: BmmActionTable) {}

    open fun enterBmmConditionalAction(element: BmmConditionalAction) {}
    open fun exitBmmConditionalAction(element: BmmConditionalAction) {}

    // ============== BmmRoutineSpecification hierarchy ==============

    open fun enterBmmRoutineSpecification(element: BmmRoutineSpecification) {}
    open fun exitBmmRoutineSpecification(element: BmmRoutineSpecification) {}

    open fun enterBmmRoutineDefinition(element: BmmRoutineDefinition) {}
    open fun exitBmmRoutineDefinition(element: BmmRoutineDefinition) {}

    open fun enterBmmBuiltinRoutine(element: BmmBuiltinRoutine) {}
    open fun exitBmmBuiltinRoutine(element: BmmBuiltinRoutine) {}
}
