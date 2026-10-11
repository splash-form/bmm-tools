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
import org.splashform.bmmModel.metaModel.type.BmmFunctionType
import org.splashform.bmmModel.metaModel.type.BmmProcedureType
import org.splashform.bmmModel.metaModel.type.BmmRoutineType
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
import org.splashform.bmmModel.metaModel.type.BmmContainerType
import org.splashform.bmmModel.metaModel.type.BmmEffectiveType
import org.splashform.bmmModel.metaModel.type.BmmGenericType
import org.splashform.bmmModel.metaModel.type.BmmIndexedContainerType
import org.splashform.bmmModel.metaModel.type.BmmParameterType
import org.splashform.bmmModel.metaModel.type.BmmPropertySignature
import org.splashform.bmmModel.metaModel.type.BmmSimpleType
import org.splashform.bmmModel.metaModel.type.BmmTupleType
import org.splashform.bmmModel.metaModel.type.BmmType
import org.splashform.bmmModel.metaModel.type.BmmUnitType
import org.splashform.bmmModel.metaModel.type.BmmUnitaryType
import elModel.visitor.ElExpressionIterator

/**
 * Iterator for traversing BmmClass structures using the visitor pattern.
 *
 * This iterator performs a depth-first traversal of the class structure,
 * calling enter methods before visiting children and exit methods after.
 *
 * When encountering ElExpression elements (e.g., in BmmAssignment), the iterator
 * uses an ElExpressionIterator with a visitor obtained from the BmmClassVisitor's
 * factory method.
 *
 * @param visitor The visitor to call for each element
 */
class BmmClassIterator(visitor: BmmClassVisitor) {

    private val visitor: BmmClassVisitor = visitor

    init {
        visitor.reset()
    }

    /**
     * Main entry point to iterate over a BmmClass.
     */
    fun iterate(bmmClass: BmmClass) {
        visitClass(bmmClass)
    }

    /**
     * Iterate over a single feature group.
     */
    fun iterateFeatureGroup(featureGroup: BmmFeatureGroup) {
        visitFeatureGroup(featureGroup)
    }

    /**
     * Iterate over a single feature.
     */
    fun iterateFeature(feature: BmmFeature) {
        visitFeature(feature)
    }

    /**
     * Iterate over a type.
     */
    fun iterateType(type: BmmType) {
        visitType(type)
    }

    // ============== Private visit methods ==============

    private fun visitClass(bmmClass: BmmClass) {
        visitor.enterBmmClass(bmmClass)

        // Dispatch to specific class type - most specific first
        when (bmmClass) {
            is BmmEnumerationInteger -> visitEnumerationInteger(bmmClass)
            is BmmEnumerationString -> visitEnumerationString(bmmClass)
            is BmmEnumeration -> visitEnumeration(bmmClass)
            is BmmGenericClass -> visitGenericClass(bmmClass)
            is BmmSimpleClass -> visitSimpleClass(bmmClass)
        }

        // Visit feature groups
        bmmClass.featureGroups.values.forEach { group ->
            visitFeatureGroup(group)
        }

        bmmClass.invariants.values.forEach { invariant ->
            visitInvariant (invariant)
        }

        visitor.exitBmmClass(bmmClass)
    }

    private fun visitSimpleClass(simpleClass: BmmSimpleClass) {
        visitor.enterBmmSimpleClass(simpleClass)

        visitor.exitBmmSimpleClass(simpleClass)
    }

    private fun visitGenericClass(genericClass: BmmGenericClass) {
        visitor.enterBmmGenericClass(genericClass)

        // Visit generic parameters
        genericClass.genericParameters.values.forEach { paramType ->
            visitParameterType(paramType)
        }

        visitor.exitBmmGenericClass(genericClass)
    }

    private fun visitEnumeration(enumeration: BmmEnumeration) {
        visitor.enterBmmEnumeration(enumeration)

        // Visit feature groups (enumerations can have feature groups too)
        enumeration.featureGroups.values.forEach { group ->
            visitFeatureGroup(group)
        }

        visitor.exitBmmEnumeration(enumeration)
    }

    private fun visitEnumerationInteger(enumInt: BmmEnumerationInteger) {
        visitor.enterBmmEnumerationInteger(enumInt)
        visitEnumeration(enumInt)
        visitor.exitBmmEnumerationInteger(enumInt)
    }

    private fun visitEnumerationString(enumStr: BmmEnumerationString) {
        visitor.enterBmmEnumerationString(enumStr)
        visitEnumeration(enumStr)
        visitor.exitBmmEnumerationString(enumStr)
    }

    private fun visitFeatureGroup(featureGroup: BmmFeatureGroup) {
        visitor.enterBmmFeatureGroup(featureGroup)

        // Visit features
        featureGroup.features.forEach { (_, feature) ->
            visitFeature(feature)
        }

        visitor.exitBmmFeatureGroup(featureGroup)
    }

    private fun visitFeature(feature: BmmFeature) {
        visitor.enterBmmFeature(feature)

        when (feature) {
            is BmmIndexedContainerProperty -> visitIndexedContainerProperty(feature)
            is BmmContainerProperty -> visitContainerProperty(feature)
            is BmmUnitaryProperty -> visitUnitaryProperty(feature)
            is BmmConstant -> visitConstant(feature)
            is BmmSingleton -> visitSingleton(feature)
            is BmmFunction -> visitFunction(feature)
            is BmmProcedure -> visitProcedure(feature)
        }

        visitor.exitBmmFeature(feature)
    }

    private fun visitProperty(property: BmmProperty) {
        visitor.enterBmmProperty(property)

        // Visit the property's type
        visitType(property.bmmType)

        visitor.exitBmmProperty(property)
    }

    private fun visitUnitaryProperty(unitaryProp: BmmUnitaryProperty) {
        visitor.enterBmmUnitaryProperty(unitaryProp)

        // Visit the property's type
        visitType(unitaryProp.bmmType)

        visitor.exitBmmUnitaryProperty(unitaryProp)
    }

    private fun visitContainerProperty(containerProp: BmmContainerProperty) {
        visitor.enterBmmContainerProperty(containerProp)

        // Visit the container type
        visitType(containerProp.containerBmmType)

        visitor.exitBmmContainerProperty(containerProp)
    }

    private fun visitIndexedContainerProperty(indexedProp: BmmIndexedContainerProperty) {
        visitor.enterBmmIndexedContainerProperty(indexedProp)

        // Visit the indexed container type
        visitType(indexedProp.bmmType)

        visitor.exitBmmIndexedContainerProperty(indexedProp)
    }

    private fun visitConstant(constant: BmmConstant) {
        visitor.enterBmmConstant(constant)

        // Visit the constant's type
        visitType(constant.bmmType)

        visitor.exitBmmConstant(constant)
    }

    private fun visitSingleton(singleton: BmmSingleton) {
        visitor.enterBmmSingleton(singleton)

        // Visit the singleton's type
        visitType(singleton.bmmType)

        visitor.exitBmmSingleton(singleton)
    }

    private fun visitRoutine(routine: BmmRoutine) {
        visitor.enterBmmRoutine(routine)

        // Visit parameters
        routine.parameters.values.forEach { param ->
            visitParameter(param)
        }

        // Visit locals
        routine.locals.values.forEach { local ->
            visitLocal(local)
        }

        // Visit specification if present
        routine.specification?.let { spec ->
            visitRoutineSpecification(spec)
        }

        visitor.exitBmmRoutine(routine)
    }

    private fun visitFunction(function: BmmFunction) {
        visitor.enterBmmFunction(function)

        visitRoutine(function)

        // TODO: Visit aliases

        // Visit result
        visitResult(function.result)

        // Visit return type
        visitType(function.bmmType)

        visitor.exitBmmFunction(function)
    }

    private fun visitProcedure(procedure: BmmProcedure) {
        visitor.enterBmmProcedure(procedure)

        visitRoutine(procedure)

        visitor.exitBmmProcedure(procedure)
    }

    private fun visitVariable(variable: BmmVariable) {
        visitor.enterBmmVariable(variable)

        // Visit the variable's type
        visitType(variable.bmmType)

        visitor.exitBmmVariable(variable)
    }

    private fun visitParameter(parameter: BmmParameter) {
        visitor.enterBmmParameter(parameter)

        // Visit the parameter's type
        visitType(parameter.bmmType)

        visitor.exitBmmParameter(parameter)
    }

    private fun visitLocal(local: BmmLocal) {
        visitor.enterBmmLocal(local)

        // Visit the local's type
        visitType(local.bmmType)

        visitor.exitBmmLocal(local)
    }

    private fun visitResult(result: BmmResult) {
        visitor.enterBmmResult(result)

        // Visit the result's type
        visitType(result.bmmType)

        visitor.exitBmmResult(result)
    }

    private fun visitInvariant (inv: BmmTaggedExpression) {
        visitor.enterInvariant(inv)
        visitor.exitInvariant(inv)
    }

    private fun visitType(type: BmmType) {
        visitor.enterBmmType(type)

        when (type) {
            // BmmUnitaryType subtypes
            is BmmParameterType -> visitParameterType(type)

            // BmmEffectiveType subtypes
            is BmmSimpleType -> visitSimpleType(type)
            is BmmGenericType -> visitGenericType(type)

            // BmmBuiltinType subtypes
            is BmmUnitType -> visitUnitType(type)
            is BmmTupleType -> visitTupleType(type)
            is BmmPropertySignature -> visitPropertySignature(type)
            is BmmFunctionType -> visitFunctionType(type)
            is BmmProcedureType -> visitProcedureType(type)
            is BmmRoutineType -> visitRoutineType(type)

            // Container types
            is BmmIndexedContainerType -> visitIndexedContainerType(type)
            is BmmContainerType -> visitContainerType(type)

            // Abstract intermediate types - for completeness
            is BmmEffectiveType -> visitEffectiveType(type)
            is BmmUnitaryType -> visitUnitaryType(type)
        }

        visitor.exitBmmType(type)
    }

    private fun visitUnitaryType(unitaryType: BmmUnitaryType) {
        visitor.enterBmmUnitaryType(unitaryType)
        // Abstract type - no specific children
        visitor.exitBmmUnitaryType(unitaryType)
    }

    private fun visitParameterType(paramType: BmmParameterType) {
        visitor.enterBmmParameterType(paramType)

        // Visit the constraint type if present
        paramType.typeConstraint?.let { constraint ->
            visitType(constraint)
        }

        visitor.exitBmmParameterType(paramType)
    }

    private fun visitEffectiveType(effectiveType: BmmEffectiveType) {
        visitor.enterBmmEffectiveType(effectiveType)
        // Abstract type - no specific children
        visitor.exitBmmEffectiveType(effectiveType)
    }

    private fun visitSimpleType(simpleType: BmmSimpleType) {
        visitor.enterBmmSimpleType(simpleType)
        // Simple types are leaf nodes - they reference a class but don't traverse it
        visitor.exitBmmSimpleType(simpleType)
    }

    private fun visitGenericType(genericType: BmmGenericType) {
        visitor.enterBmmGenericType(genericType)

        // Visit generic parameter bindings
        genericType.genericParameters.forEach { paramType ->
            visitType(paramType)
        }

        visitor.exitBmmGenericType(genericType)
    }

    private fun visitContainerType(containerType: BmmContainerType) {
        visitor.enterBmmContainerType(containerType)

        // Visit the container type
        visitType(containerType.containerClass.type)

        // Visit the item type
        visitType(containerType.itemType)

        visitor.exitBmmContainerType(containerType)
    }

    private fun visitIndexedContainerType(indexedType: BmmIndexedContainerType) {
        visitor.enterBmmIndexedContainerType(indexedType)

        // Visit the container type
        visitType(indexedType.containerClass.type)

        // Visit the index type
        visitType(indexedType.indexType)

        // Visit the item type
        visitType(indexedType.itemType)

        visitor.exitBmmIndexedContainerType(indexedType)
    }

    private fun visitUnitType(unitType: BmmUnitType) {
        visitor.enterBmmUnitType(unitType)
        // Unit type is a leaf node
        visitor.exitBmmUnitType(unitType)
    }

    private fun visitTupleType(tupleType: BmmTupleType) {
        visitor.enterBmmTupleType(tupleType)

        // Visit each type in the tuple
        tupleType.itemTypes.forEach { itemType ->
            visitType(itemType)
        }

        visitor.exitBmmTupleType(tupleType)
    }

    private fun visitPropertySignature(propSig: BmmPropertySignature) {
        visitor.enterBmmPropertySignature(propSig)

        // Visit the result type
        visitType(propSig.resultType)

        visitor.exitBmmPropertySignature(propSig)
    }

    private fun visitRoutineType(routineType: BmmRoutineType) {
        visitor.enterBmmRoutineType(routineType)

        // Visit argument types if present
        routineType.argumentTypes?.let { argTypes ->
            visitTupleType(argTypes)
        }

        // Visit result type
        visitType(routineType.resultType)

        visitor.exitBmmRoutineType(routineType)
    }

    private fun visitFunctionType(funcType: BmmFunctionType) {
        visitor.enterBmmFunctionType(funcType)

        // Visit argument types if present
        funcType.argumentTypes?.let { argTypes ->
            visitTupleType(argTypes)
        }

        // Visit result type
        visitType(funcType.resultType)

        visitor.exitBmmFunctionType(funcType)
    }

    private fun visitProcedureType(procType: BmmProcedureType) {
        visitor.enterBmmProcedureType(procType)

        // Visit argument types if present
        procType.argumentTypes?.let { argTypes ->
            visitTupleType(argTypes)
        }

        // Visit result type (should be Unit)
        visitType(procType.resultType)

        visitor.exitBmmProcedureType(procType)
    }

    // ============== Statement visitors ==============

    private fun visitRoutineSpecification(spec: BmmRoutineSpecification) {
        visitor.enterBmmRoutineSpecification(spec)

        when (spec) {
            is BmmRoutineDefinition -> visitRoutineDefinition(spec)
            is BmmBuiltinRoutine -> visitBuiltinRoutine(spec)
        }

        visitor.exitBmmRoutineSpecification(spec)
    }

    private fun visitRoutineDefinition(routineDef: BmmRoutineDefinition) {
        visitor.enterBmmRoutineDefinition(routineDef)

        // Visit each statement in the body
        routineDef.body.forEach { statement ->
            visitStatement(statement)
        }

        visitor.exitBmmRoutineDefinition(routineDef)
    }

    private fun visitBuiltinRoutine(builtin: BmmBuiltinRoutine) {
        visitor.enterBmmBuiltinRoutine(builtin)
        // Builtin routines are leaf nodes
        visitor.exitBmmBuiltinRoutine(builtin)
    }

    private fun visitStatementItem(item: BmmStatementItem) {
        visitor.enterBmmStatementItem(item)

        when (item) {
            is BmmStatementBlock -> visitStatementBlock(item)
            is BmmStatement -> visitStatement(item)
        }

        visitor.exitBmmStatementItem(item)
    }

    private fun visitStatementBlock(block: BmmStatementBlock) {
        visitor.enterBmmStatementBlock(block)

        // Visit each item in the block
        block.items.forEach { item ->
            visitStatementItem(item)
        }

        visitor.exitBmmStatementBlock(block)
    }

    private fun visitStatement(statement: BmmStatement) {
        visitor.enterBmmStatement(statement)

        when (statement) {
            is BmmAssignment -> visitAssignment(statement)
            is BmmAssertion -> visitAssertion(statement)
            is BmmSimpleStatement -> visitSimpleStatement(statement)
            is BmmActionTable -> visitActionTable(statement)
        }

        visitor.exitBmmStatement(statement)
    }

    private fun visitSimpleStatement(simpleStmt: BmmSimpleStatement) {
        visitor.enterBmmSimpleStatement(simpleStmt)
        // Simple statement is abstract - concrete types handled above
        visitor.exitBmmSimpleStatement(simpleStmt)
    }

    private fun visitAssignment(assignment: BmmAssignment) {
        visitor.enterBmmAssignment(assignment)

        // Delegate to ElExpressionIterator for target and source
        val elVisitor = visitor.createElExpressionVisitor()
        val elIterator = ElExpressionIterator(elVisitor)

        // Visit target (writable value generator)
        elIterator.iterate(assignment.target)

        // Visit source expression
        elIterator.iterate(assignment.source)

        visitor.exitBmmAssignment(assignment)
    }

    private fun visitAssertion(assertion: BmmAssertion) {
        visitor.enterBmmAssertion(assertion)

        // Visit the assertion's function definition
        visitFunction(assertion.definition)

        visitor.exitBmmAssertion(assertion)
    }

    private fun visitActionTable(actionTable: BmmActionTable) {
        visitor.enterBmmActionTable(actionTable)

        // Visit each conditional action
        actionTable.items.forEach { item ->
            visitConditionalAction(item)
        }

        // Visit else statement if present
        actionTable.elseStatement?.let { elseStmt ->
            visitStatementItem(elseStmt)
        }

        visitor.exitBmmActionTable(actionTable)
    }

    private fun visitConditionalAction(condAction: BmmConditionalAction) {
        visitor.enterBmmConditionalAction(condAction)

        // Visit the condition (ElBooleanExpression)
        val elVisitor = visitor.createElExpressionVisitor()
        val elIterator = ElExpressionIterator(elVisitor)
        elIterator.iterate(condAction.condition)

        // Visit the statement
        visitStatementItem(condAction.statement)

        visitor.exitBmmConditionalAction(condAction)
    }
}
