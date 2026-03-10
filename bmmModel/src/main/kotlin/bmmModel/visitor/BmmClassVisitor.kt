package bmmModel.visitor

import bmmModel.feature.BmmConstant
import bmmModel.feature.BmmContainerProperty
import bmmModel.feature.BmmFeature
import bmmModel.feature.BmmFunction
import bmmModel.feature.BmmIndexedContainerProperty
import bmmModel.feature.BmmLocal
import bmmModel.feature.BmmParameter
import bmmModel.feature.BmmProcedure
import bmmModel.feature.BmmProperty
import bmmModel.feature.BmmResult
import bmmModel.feature.BmmRoutine
import bmmModel.feature.BmmSingleton
import bmmModel.feature.BmmTaggedExpression
import bmmModel.feature.BmmUnitaryProperty
import bmmModel.feature.BmmVariable
import bmmModel.metaClass.BmmClass
import bmmModel.metaClass.BmmEnumeration
import bmmModel.metaClass.BmmEnumerationInteger
import bmmModel.metaClass.BmmEnumerationString
import bmmModel.metaClass.BmmFeatureGroup
import bmmModel.metaClass.BmmGenericClass
import bmmModel.metaClass.BmmSimpleClass
import bmmModel.statement.BmmActionTable
import bmmModel.statement.BmmAssertion
import bmmModel.statement.BmmAssignment
import bmmModel.statement.BmmConditionalAction
import bmmModel.statement.BmmRoutineBuiltin
import bmmModel.statement.BmmRoutineDefinition
import bmmModel.statement.BmmRoutineSpecification
import bmmModel.statement.BmmSimpleStatement
import bmmModel.statement.BmmStatement
import bmmModel.statement.BmmStatementBlock
import bmmModel.statement.BmmStatementItem
import bmmModel.metaType.BmmFunctionType
import bmmModel.metaType.BmmProcedureType
import bmmModel.metaType.BmmRoutineType
import bmmModel.type.BmmContainerType
import bmmModel.type.BmmEffectiveType
import bmmModel.type.BmmGenericType
import bmmModel.type.BmmIndexedContainerType
import bmmModel.type.BmmModelType
import bmmModel.type.BmmParameterType
import bmmModel.type.BmmPropertySignature
import bmmModel.type.BmmSimpleType
import bmmModel.type.BmmTupleType
import bmmModel.type.BmmType
import bmmModel.type.BmmUnitType
import bmmModel.type.BmmUnitaryType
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

    open fun enterBmmRoutineBuiltin(element: BmmRoutineBuiltin) {}
    open fun exitBmmRoutineBuiltin(element: BmmRoutineBuiltin) {}
}
