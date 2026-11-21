package org.splashform.bmmCompiler

import org.splashform.bmmModel.metaModel.type.BmmType
import org.splashform.elModel.expression.ElExpression
import org.splashform.elModel.expression.ElLiteral
import org.splashform.elModel.expression.ElOperator
import org.splashform.elModel.expression.ElPredicate
import org.splashform.elModel.expression.ElValueGenerator

/**
 * The type of this expression, if known: if it is resolved (a reference or an operator), a
 * literal or a predicate (`Boolean`); null otherwise, e.g. a name not resolved, or an operator not
 * bound.
 */
internal fun ElExpression.knownType(): BmmType? = when (this) {
    is ElValueGenerator -> if (isResolved) evalType() else null
    is ElOperator -> if (isResolved) evalType() else null
    is ElLiteral, is ElPredicate -> evalType()
    else -> null
}
