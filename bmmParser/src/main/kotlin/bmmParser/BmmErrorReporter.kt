package org.splashform.bmmParser

import org.splashform.bmmModel.metaClass.BmmClass
import org.splashform.util.BmmBuilderException
import org.splashform.bmmUtils.Logger

data class CallSite(val className: String, val methodName: String)

class BmmErrorReporter {

    /**
     * Error table, keyed by source context (i.e. class) package path. This sorts the errors on a per-class basis.
     */
    val errors: MutableMap<String, MutableList<BmmError>> = mutableMapOf()

    private fun addError(err: BmmError) {
        val clPath = err.sourceContext.classPath
        if (errors.containsKey(clPath))
            errors[clPath]?.add(err)
        else
            errors[clPath] = mutableListOf(err)
    }

    fun clearErrors() {
        errors.clear()
    }

    /**
     * Report an error for class 'context' - it will be added to the errors for that class.
     */
    fun reportError (sourceContext: BmmClass, contextLine: Int, msg: String) {
        val callSite = StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE).walk { frames ->
            frames.skip(2).limit(1).findFirst().map { frame ->
                CallSite(
                    className  = frame.declaringClass.simpleName,
                    methodName = frame.methodName
                )
            }.orElse(CallSite("unknown", "unknown"))
        }
        addError(BmmError("${callSite.className}.${callSite.methodName}", sourceContext, contextLine, msg))

        throw BmmBuilderException("Fatal error")
    }

    fun logErrors() {
        errors.forEach { (clPath, errs) ->
            Logger.error{"---------- $clPath ----------"}
            errs.forEach { err ->
                Logger.error{"  $err"}
            }
        }
    }
}