package org.splashform.bmmParser

import org.splashform.bmmModel.metaClass.BmmClass
import org.splashform.util.BmmBuilderException
import org.splashform.bmmUtils.Logger

data class CallSite(val className: String, val methodName: String)

/**
 * Error reporter for one model, named [modelName].
 */
class BmmErrorReporter(modelName: String) {

    /**
     * Name of the model whose errors are reported here; the same class may be included in, and
     * therefore reported by, more than one model.
     */
    val modelName: String = modelName

    /**
     * Error table, keyed by source context (i.e. class) package path. This sorts the errors on a per-class basis.
     */
    val statuses: MutableMap<String, MutableList<BmmError>> = mutableMapOf()

    /**
     * True if there are any messages that are not warnings.
     */
    fun hasErrors(): Boolean {
        return statuses.values.any { errList ->
            errList.any { it -> !it.isWarning }
        }
    }

    private fun addStatus(err: BmmError) {
        val clPath = err.sourceContext.classPath
        if (statuses.containsKey(clPath))
            statuses[clPath]?.add(err)
        else
            statuses[clPath] = mutableListOf(err)
    }

    fun clear () {
        statuses.clear()
    }

    /**
     * Report an error for class 'context' - it will be added to the errors for that class.
     */
    fun reportStatus (sourceContext: BmmClass, contextLine: Int, msg: String) {
        doReportError (false, sourceContext, contextLine, msg)
        throw BmmBuilderException("Fatal error")
    }

    /**
     * Report an error for class 'context' - it will be added to the errors for that class.
     */
    fun reportWarning (sourceContext: BmmClass, contextLine: Int, msg: String) {
        doReportError (true, sourceContext, contextLine, msg)
    }

    /**
     * Create the error object.
     */
    fun doReportError (isWarning: Boolean, sourceContext: BmmClass, contextLine: Int, msg: String) {
        val callSite = StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE).walk { frames ->
            frames.skip(2).limit(1).findFirst().map { frame ->
                CallSite(
                    className  = frame.declaringClass.simpleName,
                    methodName = frame.methodName
                )
            }.orElse(CallSite("unknown", "unknown"))
        }
        addStatus(BmmError(isWarning, "${callSite.className}.${callSite.methodName}", sourceContext, contextLine, msg))
    }

    /**
     * Log all errors, grouped by class, with each group headed by the model name and class path.
     */
    fun logErrors() {
        statuses.forEach { (clPath, errs) ->
            Logger.error{"---------- model: $modelName / $clPath ----------"}
            errs.forEach { err ->
                when (err.isWarning) {
                    true -> {
                        Logger.warn{"  $err"}
                    }
                    false -> {
                        Logger.error{"  $err"}
                    }
                }
            }
        }
    }
}