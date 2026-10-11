package org.splashform.elModel.decision

import org.splashform.bmmModel.metaModel.type.BmmType
import org.splashform.elModel.expression.ElTerminal

/**
 * Generic decision table based on a chain of condition/result pairs,
 * i.e. an if/elseif/else structure. Example:
 *
 *     molecular_subtype: Terminology_term
 *         Result := choice in
 *             =======================================================
 *             er_positive and
 *             her2_negative and
 *             not ki67.in_range (#high):    #luminal_A,
 *             -------------------------------------------------------
 *             er_positive and
 *             her2_negative and
 *             ki67.in_range (#high):        #luminal_B_HER2_negative,
 *             -------------------------------------------------------
 *             er_positive and
 *             her2_positive:                #luminal_B_HER2_positive,
 *             -------------------------------------------------------
 *             er_negative and
 *             pr_negative and
 *             her2_positive and
 *             ki67.in_range (#high):        #HER2,
 *             -------------------------------------------------------
 *             er_negative and
 *             pr_negative and
 *             her2_negative and
 *             ki67.in_range (#high):        #triple_negative,
 *             -------------------------------------------------------
 *             *:                            #none
 *             =======================================================
 *         ;
 */
class ElConditionChain<T: ElTerminal>(items: List<ElConditionalExpression<T>>, elseResult:T) : ElDecisionTable<T>() {

    // ------------ Access ------------

    /**
     * The conditional expression branches (redefined from ElDecisionTable).
     */
    override val items: List<ElConditionalExpression<T>> = items

    /**
     * The result to use when no condition matches.
     */
    override val elseResult: T = elseResult

    /**
     * Effective type of this expression.
     * Note: requires type resolution from model context.
     */
    override fun evalType(): BmmType {
        throw UnsupportedOperationException("Requires type resolution from model context")
    }
}
