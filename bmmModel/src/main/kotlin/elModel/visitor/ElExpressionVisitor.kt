package elModel.visitor

import elModel.ElFeatureRef
import elModel.ElFunctionCall
import elModel.ElPropertyRef
import elModel.ElStaticRef
import elModel.agent.ElAgent
import elModel.agent.ElFunctionAgent
import elModel.agent.ElProcedureAgent
import elModel.decision.ElCase
import elModel.decision.ElCaseTable
import elModel.decision.ElConditionChain
import elModel.decision.ElConditionalExpression
import elModel.decision.ElDecisionBranch
import elModel.decision.ElDecisionTable
import elModel.expression.ElAttached
import elModel.expression.ElBinaryOperator
import elModel.expression.ElBooleanExpression
import elModel.expression.ElConstrained
import elModel.expression.ElExpression
import elModel.expression.ElLiteral
import elModel.expression.ElOperator
import elModel.expression.ElPredicate
import elModel.expression.ElSimple
import elModel.expression.ElTerminal
import elModel.expression.ElTuple
import elModel.expression.ElTupleItem
import elModel.expression.ElUnaryOperator
import elModel.expression.ElValueGenerator
import elModel.reference.ElReadonlyVariableRef
import elModel.reference.ElTypeRef
import elModel.reference.ElVariableRef
import elModel.reference.ElWritableVariableRef

/**
 * Abstract visitor for traversing ElExpression structures.
 *
 * This visitor provides enter/exit methods for each element type in the
 * ElExpression hierarchy. The enter method is called before visiting children,
 * and the exit method is called after all children have been visited.
 *
 * Subclasses should override the methods for the element types they are
 * interested in. The default implementations do nothing.
 */
abstract class ElExpressionVisitor {

    // ============== ElExpression (root) ==============

    open fun enterElExpression(element: ElExpression) {}
    open fun exitElExpression(element: ElExpression) {}

    // ============== ElTerminal ==============

    open fun enterElTerminal(element: ElTerminal) {}
    open fun exitElTerminal(element: ElTerminal) {}

    // ============== ElSimple ==============

    open fun enterElSimple(element: ElSimple) {}
    open fun exitElSimple(element: ElSimple) {}

    // ============== ElLiteral ==============

    open fun enterElLiteral(element: ElLiteral) {}
    open fun exitElLiteral(element: ElLiteral) {}

    // ============== ElValueGenerator ==============

    open fun enterElValueGenerator(element: ElValueGenerator) {}
    open fun exitElValueGenerator(element: ElValueGenerator) {}

    // ============== ElFeatureRef ==============

    open fun enterElFeatureRef(element: ElFeatureRef) {}
    open fun exitElFeatureRef(element: ElFeatureRef) {}

    // ============== ElPropertyRef ==============

    open fun enterElPropertyRef(element: ElPropertyRef) {}
    open fun exitElPropertyRef(element: ElPropertyRef) {}

    // ============== ElFunctionCall ==============

    open fun enterElFunctionCall(element: ElFunctionCall) {}
    open fun exitElFunctionCall(element: ElFunctionCall) {}

    // ============== ElStaticRef ==============

    open fun enterElStaticRef(element: ElStaticRef) {}
    open fun exitElStaticRef(element: ElStaticRef) {}

    // ============== ElVariableRef ==============

    open fun enterElVariableRef(element: ElVariableRef) {}
    open fun exitElVariableRef(element: ElVariableRef) {}

    // ============== ElReadonlyVariableRef ==============

    open fun enterElReadonlyVariableRef(element: ElReadonlyVariableRef) {}
    open fun exitElReadonlyVariableRef(element: ElReadonlyVariableRef) {}

    // ============== ElWritableVariableRef ==============

    open fun enterElWritableVariableRef(element: ElWritableVariableRef) {}
    open fun exitElWritableVariableRef(element: ElWritableVariableRef) {}

    // ============== ElTypeRef ==============

    open fun enterElTypeRef(element: ElTypeRef) {}
    open fun exitElTypeRef(element: ElTypeRef) {}

    // ============== ElAgent ==============

    open fun enterElAgent(element: ElAgent) {}
    open fun exitElAgent(element: ElAgent) {}

    // ============== ElFunctionAgent ==============

    open fun enterElFunctionAgent(element: ElFunctionAgent) {}
    open fun exitElFunctionAgent(element: ElFunctionAgent) {}

    // ============== ElProcedureAgent ==============

    open fun enterElProcedureAgent(element: ElProcedureAgent) {}
    open fun exitElProcedureAgent(element: ElProcedureAgent) {}

    // ============== ElPredicate ==============

    open fun enterElPredicate(element: ElPredicate) {}
    open fun exitElPredicate(element: ElPredicate) {}

    // ============== ElAttached ==============

    open fun enterElAttached(element: ElAttached) {}
    open fun exitElAttached(element: ElAttached) {}

    // ============== ElOperator ==============

    open fun enterElOperator(element: ElOperator) {}
    open fun exitElOperator(element: ElOperator) {}

    // ============== ElUnaryOperator ==============

    open fun enterElUnaryOperator(element: ElUnaryOperator) {}
    open fun exitElUnaryOperator(element: ElUnaryOperator) {}

    // ============== ElBinaryOperator ==============

    open fun enterElBinaryOperator(element: ElBinaryOperator) {}
    open fun exitElBinaryOperator(element: ElBinaryOperator) {}

    // ============== ElConstrained ==============

    open fun enterElConstrained(element: ElConstrained) {}
    open fun exitElConstrained(element: ElConstrained) {}

    // ============== ElBooleanExpression ==============

    open fun enterElBooleanExpression(element: ElBooleanExpression) {}
    open fun exitElBooleanExpression(element: ElBooleanExpression) {}

    // ============== ElTuple ==============

    open fun enterElTuple(element: ElTuple) {}
    open fun exitElTuple(element: ElTuple) {}

    // ============== ElTupleItem ==============

    open fun enterElTupleItem(element: ElTupleItem) {}
    open fun exitElTupleItem(element: ElTupleItem) {}

    // ============== ElDecisionTable ==============

    open fun <T : ElTerminal> enterElDecisionTable(element: ElDecisionTable<T>) {}
    open fun <T : ElTerminal> exitElDecisionTable(element: ElDecisionTable<T>) {}

    // ============== ElConditionChain ==============

    open fun <T : ElTerminal> enterElConditionChain(element: ElConditionChain<T>) {}
    open fun <T : ElTerminal> exitElConditionChain(element: ElConditionChain<T>) {}

    // ============== ElCaseTable ==============

    open fun <T : ElTerminal> enterElCaseTable(element: ElCaseTable<T>) {}
    open fun <T : ElTerminal> exitElCaseTable(element: ElCaseTable<T>) {}

    // ============== ElDecisionBranch ==============

    open fun <T> enterElDecisionBranch(element: ElDecisionBranch<T>) {}
    open fun <T> exitElDecisionBranch(element: ElDecisionBranch<T>) {}

    // ============== ElConditionalExpression ==============

    open fun <T> enterElConditionalExpression(element: ElConditionalExpression<T>) {}
    open fun <T> exitElConditionalExpression(element: ElConditionalExpression<T>) {}

    // ============== ElCase ==============

    open fun <T : ElTerminal> enterElCase(element: ElCase<T>) {}
    open fun <T : ElTerminal> exitElCase(element: ElCase<T>) {}
}
