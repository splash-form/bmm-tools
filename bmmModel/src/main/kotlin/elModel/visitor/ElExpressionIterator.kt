package elModel.visitor

import org.splashform.elModel.ElFeatureRef
import org.splashform.elModel.ElFunctionCall
import org.splashform.elModel.ElPropertyRef
import org.splashform.elModel.ElStaticRef
import org.splashform.elModel.agent.ElAgent
import org.splashform.elModel.agent.ElFunctionAgent
import org.splashform.elModel.agent.ElProcedureAgent
import org.splashform.elModel.decision.ElCase
import org.splashform.elModel.decision.ElCaseTable
import org.splashform.elModel.decision.ElConditionChain
import org.splashform.elModel.decision.ElConditionalExpression
import org.splashform.elModel.decision.ElDecisionBranch
import org.splashform.elModel.decision.ElDecisionTable
import org.splashform.elModel.expression.ElAttached
import org.splashform.elModel.expression.ElIsA
import org.splashform.elModel.expression.ElBinaryOperator
import org.splashform.elModel.expression.ElBooleanExpression
import org.splashform.elModel.expression.ElConstrained
import org.splashform.elModel.expression.ElExpression
import org.splashform.elModel.expression.ElLiteral
import org.splashform.elModel.expression.ElOperator
import org.splashform.elModel.expression.ElPredicate
import org.splashform.elModel.expression.ElSimple
import org.splashform.elModel.expression.ElTerminal
import org.splashform.elModel.expression.ElTuple
import org.splashform.elModel.expression.ElTupleItem
import org.splashform.elModel.expression.ElUnaryOperator
import org.splashform.elModel.expression.ElValueGenerator
import org.splashform.elModel.reference.ElLambdaCall
import org.splashform.elModel.reference.ElReadonlyVariableRef
import org.splashform.elModel.reference.ElTypeRef
import org.splashform.elModel.reference.ElVariableRef
import org.splashform.elModel.reference.ElWritableVariableRef

/**
 * Iterator for traversing ElExpression structures using the visitor pattern.
 *
 * This iterator performs a depth-first traversal of the expression tree,
 * calling enter methods before visiting children and exit methods after.
 *
 * @param visitor The visitor to call for each element
 */
class ElExpressionIterator(private val visitor: ElExpressionVisitor) {

    /**
     * Main entry point to iterate over an expression.
     */
    fun iterate(expression: ElExpression) {
        visitExpression(expression)
    }

    /**
     * Iterate over a tuple item.
     */
    fun iterateTupleItem(item: ElTupleItem) {
        visitTupleItem(item)
    }

    /**
     * Iterate over a decision branch.
     */
    fun <T> iterateDecisionBranch(branch: ElDecisionBranch<T>) {
        visitDecisionBranch(branch)
    }

    // ============== Private visit methods ==============

    private fun visitExpression(expr: ElExpression) {
        visitor.enterElExpression(expr)

        // Dispatch to specific type
        when (expr) {
            // Operators (must come before ElTerminal since ElOperator extends ElExpression directly)
            is ElBinaryOperator -> visitBinaryOperator(expr)
            is ElUnaryOperator -> visitUnaryOperator(expr)
            is ElOperator -> visitOperator(expr)

            // Constrained expressions
            is ElBooleanExpression -> visitBooleanExpression(expr)
            is ElConstrained -> visitConstrained(expr)

            // Tuple
            is ElTuple -> visitTuple(expr)

            // Decision tables (extend ElTerminal)
            is ElConditionChain<*> -> visitConditionChain(expr)
            is ElCaseTable<*> -> visitCaseTable(expr)
            is ElDecisionTable<*> -> visitDecisionTable(expr)

            // Terminals
            is ElTerminal -> visitTerminal(expr)
        }

        visitor.exitElExpression(expr)
    }

    private fun visitTerminal(terminal: ElTerminal) {
        visitor.enterElTerminal(terminal)

        when (terminal) {
            // Decision tables are handled in visitExpression
            is ElDecisionTable<*> -> { /* already handled */ }

            // Simple terminals
            is ElSimple -> visitSimple(terminal)
        }

        visitor.exitElTerminal(terminal)
    }

    private fun visitSimple(simple: ElSimple) {
        visitor.enterElSimple(simple)

        when (simple) {
            is ElLiteral -> visitLiteral(simple)
            is ElAttached -> visitAttached(simple)
            is ElIsA -> visitIsA(simple)
            is ElPredicate -> visitPredicate(simple)
            is ElValueGenerator -> visitValueGenerator(simple)
        }

        visitor.exitElSimple(simple)
    }

    private fun visitLiteral(literal: ElLiteral) {
        visitor.enterElLiteral(literal)
        // Literals are leaf nodes - no children to visit
        visitor.exitElLiteral(literal)
    }

    private fun visitValueGenerator(valueGen: ElValueGenerator) {
        visitor.enterElValueGenerator(valueGen)

        when (valueGen) {
            is ElFunctionCall -> visitFunctionCall(valueGen)
            is ElLambdaCall -> visitLambdaCall(valueGen)
            is ElFunctionAgent -> visitFunctionAgent(valueGen)
            is ElProcedureAgent -> visitProcedureAgent(valueGen)
            is ElAgent -> visitAgent(valueGen)
            is ElPropertyRef -> visitPropertyRef(valueGen)
            is ElStaticRef -> visitStaticRef(valueGen)
            is ElFeatureRef -> visitFeatureRef(valueGen)
            is ElReadonlyVariableRef -> visitReadonlyVariableRef(valueGen)
            is ElWritableVariableRef -> visitWritableVariableRef(valueGen)
            is ElVariableRef -> visitVariableRef(valueGen)
            is ElTypeRef -> visitTypeRef(valueGen)
        }

        visitor.exitElValueGenerator(valueGen)
    }

    private fun visitFeatureRef(featureRef: ElFeatureRef) {
        visitor.enterElFeatureRef(featureRef)

        // Visit scoper if present
        featureRef.scoper?.let { it -> visitSimple(it) }

        visitor.exitElFeatureRef(featureRef)
    }

    private fun visitPropertyRef(propertyRef: ElPropertyRef) {
        visitor.enterElPropertyRef(propertyRef)

        // Visit scoper if present (inherited from ElFeatureRef)
        propertyRef.scoper?.let { it -> visitSimple(it) }

        visitor.exitElPropertyRef(propertyRef)
    }

    private fun visitFunctionCall(functionCall: ElFunctionCall) {
        visitor.enterElFunctionCall(functionCall)

        // Visit scoper if present
        functionCall.scoper?.let { it -> visitSimple(it) }

        // Visit the agent
        visitFunctionAgent(functionCall.agent)

        visitor.exitElFunctionCall(functionCall)
    }

    private fun visitLambdaCall(lambdaCall: ElLambdaCall) {
        visitor.enterElLambdaCall(lambdaCall)
        visitSimple(lambdaCall.variable)
        visitTuple(lambdaCall.args)
        visitor.exitElLambdaCall(lambdaCall)
    }

    private fun visitStaticRef(staticRef: ElStaticRef) {
        visitor.enterElStaticRef(staticRef)

        // Visit scoper if present
        staticRef.scoper?.let { it -> visitSimple(it) }

        visitor.exitElStaticRef(staticRef)
    }

    private fun visitVariableRef(variableRef: ElVariableRef) {
        visitor.enterElVariableRef(variableRef)
        // Variable refs are leaf nodes
        visitor.exitElVariableRef(variableRef)
    }

    private fun visitReadonlyVariableRef(readonlyVarRef: ElReadonlyVariableRef) {
        visitor.enterElReadonlyVariableRef(readonlyVarRef)
        // Leaf node
        visitor.exitElReadonlyVariableRef(readonlyVarRef)
    }

    private fun visitWritableVariableRef(writableVarRef: ElWritableVariableRef) {
        visitor.enterElWritableVariableRef(writableVarRef)
        // Leaf node
        visitor.exitElWritableVariableRef(writableVarRef)
    }

    private fun visitTypeRef(typeRef: ElTypeRef) {
        visitor.enterElTypeRef(typeRef)
        // Type refs are leaf nodes
        visitor.exitElTypeRef(typeRef)
    }

    private fun visitAgent(agent: ElAgent) {
        visitor.enterElAgent(agent)

        // Visit scoper if present
        agent.scoper?.let { it -> visitSimple(it) }

        // Visit closed arguments if present
        agent.closedArgs?.let { visitTuple(it) }

        visitor.exitElAgent(agent)
    }

    private fun visitFunctionAgent(functionAgent: ElFunctionAgent) {
        visitor.enterElFunctionAgent(functionAgent)

        // Visit scoper if present
        functionAgent.scoper?.let { it -> visitSimple(it) }

        // Visit closed arguments if present
        functionAgent.closedArgs?.let { visitTuple(it) }

        visitor.exitElFunctionAgent(functionAgent)
    }

    private fun visitProcedureAgent(procedureAgent: ElProcedureAgent) {
        visitor.enterElProcedureAgent(procedureAgent)

        // Visit scoper if present
        procedureAgent.scoper?.let { it -> visitSimple(it) }

        // Visit closed arguments if present
        procedureAgent.closedArgs?.let { visitTuple(it) }

        visitor.exitElProcedureAgent(procedureAgent)
    }

    private fun visitPredicate(predicate: ElPredicate) {
        visitor.enterElPredicate(predicate)

        // Visit the operand
        visitValueGenerator(predicate.operand)

        visitor.exitElPredicate(predicate)
    }

    private fun visitIsA(isA: ElIsA) {
        visitor.enterElIsA(isA)
        visitValueGenerator(isA.operand)
        visitor.exitElIsA(isA)
    }

    private fun visitAttached(attached: ElAttached) {
        visitor.enterElAttached(attached)

        // Visit the operand (inherited from ElPredicate)
        visitValueGenerator(attached.operand)

        visitor.exitElAttached(attached)
    }

    /**
     * The operands of an operator are visited, not its equivalent call ([ElOperator.call]), whose
     * arguments are the same operands, and which is not set if the operator is not resolved.
     */
    private fun visitOperator(operator: ElOperator) {
        visitor.enterElOperator(operator)
        visitor.exitElOperator(operator)
    }

    private fun visitUnaryOperator(unaryOp: ElUnaryOperator) {
        visitor.enterElUnaryOperator(unaryOp)

        // Visit the operand
        visitExpression(unaryOp.operand)

        visitor.exitElUnaryOperator(unaryOp)
    }

    private fun visitBinaryOperator(binaryOp: ElBinaryOperator) {
        visitor.enterElBinaryOperator(binaryOp)

        // Visit left operand
        visitExpression(binaryOp.leftOperand)

        // Visit right operand
        visitExpression(binaryOp.rightOperand)

        visitor.exitElBinaryOperator(binaryOp)
    }

    private fun visitConstrained(constrained: ElConstrained) {
        visitor.enterElConstrained(constrained)

        // Visit the base expression
        visitExpression(constrained.baseExpression)

        visitor.exitElConstrained(constrained)
    }

    private fun visitBooleanExpression(boolExpr: ElBooleanExpression) {
        visitor.enterElBooleanExpression(boolExpr)

        // Visit the base expression (inherited from ElConstrained)
        visitExpression(boolExpr.baseExpression)

        visitor.exitElBooleanExpression(boolExpr)
    }

    private fun visitTuple(tuple: ElTuple) {
        visitor.enterElTuple(tuple)

        // Visit each tuple item
        tuple.items?.forEach { item ->
            visitTupleItem(item)
        }

        visitor.exitElTuple(tuple)
    }

    private fun visitTupleItem(item: ElTupleItem) {
        visitor.enterElTupleItem(item)

        // Visit the item's expression if present
        item.item?.let { visitExpression(it) }

        visitor.exitElTupleItem(item)
    }

    @Suppress("UNCHECKED_CAST")
    private fun <T : ElTerminal> visitDecisionTable(table: ElDecisionTable<T>) {
        visitor.enterElDecisionTable(table)

        // Visit each branch
        table.items.forEach { branch ->
            visitDecisionBranch(branch)
        }

        // Visit the else result
        visitExpression(table.elseResult)

        visitor.exitElDecisionTable(table)
    }

    @Suppress("UNCHECKED_CAST")
    private fun <T : ElTerminal> visitConditionChain(chain: ElConditionChain<T>) {
        visitor.enterElConditionChain(chain)

        // Visit each conditional expression
        chain.items.forEach { condExpr ->
            visitConditionalExpression(condExpr)
        }

        // Visit the else result
        visitExpression(chain.elseResult)

        visitor.exitElConditionChain(chain)
    }

    @Suppress("UNCHECKED_CAST")
    private fun <T : ElTerminal> visitCaseTable(table: ElCaseTable<T>) {
        visitor.enterElCaseTable(table)

        // Visit the test value
        visitValueGenerator(table.testValue)

        // Visit each case
        table.items.forEach { case ->
            visitCase(case)
        }

        // Visit the else result
        visitExpression(table.elseResult)

        visitor.exitElCaseTable(table)
    }

    private fun <T> visitDecisionBranch(branch: ElDecisionBranch<T>) {
        visitor.enterElDecisionBranch(branch)

        // Visit the result if it's an expression
        val result = branch.result
        if (result is ElExpression) {
            visitExpression(result)
        }

        visitor.exitElDecisionBranch(branch)
    }

    private fun <T> visitConditionalExpression(condExpr: ElConditionalExpression<T>) {
        visitor.enterElConditionalExpression(condExpr)

        // Visit the condition
        visitExpression(condExpr.condition)

        // Visit the result if it's an expression
        val result = condExpr.result
        if (result is ElExpression) {
            visitExpression(result)
        }

        visitor.exitElConditionalExpression(condExpr)
    }

    @Suppress("UNCHECKED_CAST")
    private fun <T : ElTerminal> visitCase(case: ElCase<T>) {
        visitor.enterElCase(case)

        // Visit the result
        visitExpression(case.result)

        visitor.exitElCase(case)
    }
}
