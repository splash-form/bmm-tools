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

    // ============== ElLambdaCall ==============

    open fun enterElLambdaCall(element: ElLambdaCall) {}
    open fun exitElLambdaCall(element: ElLambdaCall) {}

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

    // ============== ElIsA ==============

    open fun enterElIsA(element: ElIsA) {}
    open fun exitElIsA(element: ElIsA) {}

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
