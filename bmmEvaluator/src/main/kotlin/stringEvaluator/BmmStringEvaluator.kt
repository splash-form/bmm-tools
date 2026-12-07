package org.splashform.stringEvaluator

import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import org.splashform.bmmModel.metaModel.feature.BmmConstant
import org.splashform.bmmModel.metaModel.feature.BmmFunction
import org.splashform.bmmModel.metaModel.feature.BmmProperty
import org.splashform.bmmModel.metaModel.metaClass.BmmClass
import org.splashform.bmmModel.metaModel.model.BmmModel
import org.splashform.bmmModel.metaModel.statement.BmmAssignment
import org.splashform.bmmModel.metaModel.statement.BmmFunctionExpression
import org.splashform.bmmModel.metaModel.statement.BmmRoutineDefinition
import org.splashform.bmmModel.metaModel.type.BmmModelType
import org.splashform.elModel.ElFeatureRef
import org.splashform.elModel.ElFunctionCall
import org.splashform.elModel.ElPropertyRef
import org.splashform.elModel.ElStaticRef
import org.splashform.elModel.expression.ElBinaryOperator
import org.splashform.elModel.expression.ElExpression
import org.splashform.elModel.expression.ElLiteral

/**
 * Evaluates the string function [AS_STRING_FUNCTION] defined in the BMM model [refModel] for a
 * class, over a value of the class as JSON (an object of the values of its properties, by name;
 * a primitive for an atomic value), e.g. `CODE_PHRASE.as_string` = `terminology_id.as_string +
 * Basic_definitions.Terminology_separator + code_string`. Only what such definitions use is
 * evaluated: references to properties and constants, calls of functions without arguments
 * (defined in the BMM, by an expression or by the assignment of `Result`), literals, and `+` of
 * strings; anything else gives no value (null).
 */
class BmmStringEvaluator(refModel: BmmModel) {

    companion object {
        /** The function giving the string form of a value. */
        const val AS_STRING_FUNCTION: String = "as_string"

        private const val RESULT_NAME: String = "Result"

        private const val PLUS_OPERATOR: String = "+"

        /** The deepest calls evaluated (against recursive definitions). */
        private const val MAX_DEPTH: Int = 16
    }

    val refModel: BmmModel = refModel

    private val flatClasses: MutableMap<String, BmmClass?> = mutableMapOf()

    /** The string form of [value] of the class [cls], by its [AS_STRING_FUNCTION]; null if it has none, or it cannot be evaluated. */
    fun asString(value: JsonElement, cls: BmmClass): String? =
        runCatching { call(Value(value, flatClass(cls.name)), AS_STRING_FUNCTION, 0)?.json as? JsonPrimitive }.getOrNull()?.content

    // ---- Evaluation ----

    /** A value, and its class, if known. */
    private class Value(json: JsonElement, cls: BmmClass?) {
        val json: JsonElement = json
        val cls: BmmClass? = cls
    }

    /** The result of the function [name] (without arguments) of [target]; null if it cannot be evaluated. */
    private fun call(target: Value, name: String, depth: Int): Value? {
        if (depth > MAX_DEPTH) return null
        val function = target.cls?.features?.get(name) as? BmmFunction
        val definition = function?.let { it -> runCatching { it.definition }.getOrNull() }
        return when (definition) {
            is BmmFunctionExpression -> evaluate(definition.body, target, depth + 1)
            is BmmRoutineDefinition -> definition.body.filterIsInstance<BmmAssignment>().lastOrNull { it -> it.target.name == RESULT_NAME }
                ?.let { it -> evaluate(it.source, target, depth + 1) }
            // the string form of an atomic value with no definition: its value
            else -> if (name == AS_STRING_FUNCTION && target.json is JsonPrimitive) Value(target.json, null) else null
        }
    }

    /** The value of [expression] for the object [self]; null if it cannot be evaluated. */
    private fun evaluate(expression: ElExpression, self: Value, depth: Int): Value? =
        when (expression) {
            is ElLiteral -> Value(JsonPrimitive(expression.value.value.toString()), null)
            is ElBinaryOperator -> {
                val left = evaluate(expression.leftOperand, self, depth)?.json as? JsonPrimitive
                val right = evaluate(expression.rightOperand, self, depth)?.json as? JsonPrimitive
                if (left != null && right != null && PLUS_OPERATOR in expression.operator.symbols && left.isString && right.isString)
                    Value(JsonPrimitive(left.content + right.content), null)
                else
                    null
            }
            is ElStaticRef -> constant(expression)?.let { it -> evaluate(it.generator, self, depth) }
            is ElFunctionCall -> scoperValue(expression, self, depth)?.let { it -> if (expression.agent.closedArgs.items.isEmpty()) call(it, expression.name, depth) else null }
            is ElPropertyRef -> scoperValue(expression, self, depth)?.let { it -> property(it, expression.name) }
            else -> null
        }

    /**
     * The constant [ref] refers to: its definition, else (not resolved by the BMM compiler, e.g.
     * `Basic_definitions.Terminology_separator`) that of the class named by its scoper; null if none.
     */
    private fun constant(ref: ElStaticRef): BmmConstant? =
        runCatching { ref.definition }.getOrNull() as? BmmConstant
            ?: (ref.scoper as? ElFeatureRef)?.name?.let { it -> classNamed(it) }?.features?.get(ref.name) as? BmmConstant

    /** The class named [name] (in any case), flattened; null if the model has none. */
    private fun classNamed(name: String): BmmClass? =
        flatClass(name) ?: flatClass(name.uppercase()) ?: refModel.classDefinitions.keys.firstOrNull { it -> it.equals(name, ignoreCase = true) }?.let { it -> flatClass(it) }

    /** The value [ref] is a feature of: that of its scoper, else [self]. */
    private fun scoperValue(ref: ElFeatureRef, self: Value, depth: Int): Value? =
        ref.scoper?.let { it -> evaluate(it, self, depth) } ?: self.takeIf { _ -> ref.scoper == null }

    /** The value of the property [name] of [target], with the class of the property's type; null if it has none. */
    private fun property(target: Value, name: String): Value? {
        val json = (target.json as? JsonObject)?.get(name) ?: return null
        val prop = target.cls?.features?.get(name) as? BmmProperty
        val cls = (prop?.bmmType?.unitaryType?.effectiveType as? BmmModelType)?.definingClass?.let { it -> flatClass(it.name) }
        return Value(json, cls)
    }

    /** The class [name], flattened (with its functions); null if the model has none. */
    private fun flatClass(name: String): BmmClass? =
        flatClasses.getOrPut(name) {
            if (refModel.hasClassDefinition(name)) runCatching { refModel.classDefinition(name).asFlat() }.getOrNull() else null
        }
}
