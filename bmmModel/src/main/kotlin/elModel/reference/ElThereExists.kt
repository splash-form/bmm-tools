package elModel.reference

import org.splashform.definitions.BmmSyntaxDefinitions
import org.splashform.definitions.ElDefinitions
import org.splashform.elModel.ElFunctionCall
import org.splashform.elModel.agent.ElFunctionAgent

class ElThereExists(agent: ElFunctionAgent): ElFunctionCall(ElDefinitions.SYM_THERE_EXISTS_TEXT, agent) {

    /**
     * Reference form of this function call.
     */
    override fun reference(): String {
        val sb = StringBuilder()

        sb.append("${ElDefinitions.SYM_THERE_EXISTS_SYMBOL} ")

        // output the open vars
        sb.append(agent.openArgs.joinToString(", "))

        // output the ':'
        sb.append(BmmSyntaxDefinitions.TYPE_DELIMITER)

        // output the scoper name i.e. xx in xx.for_all
        sb.append(if (scoper != null) scoper!!.reference() else "")

        sb.append(" ${ElDefinitions.SYM_BROKEN_BAR} ")

        sb.append (agent.closedArgs)

        return sb.toString()
    }
}