package org.splashform.bmmWorkbench

import org.splashform.grammarUtils.LogLevel
import org.splashform.grammarUtils.Logger
import org.splashform.grammarUtils.LoggerSink
import org.splashform.workbenchUi.ConsoleLineKind
import org.splashform.workbenchUi.ConsoleLog

/**
 * Copy the output of [Logger] to [log] as well, at the levels enabled by [Logger.level]. This
 * only adds to whatever sink [Logger] was routed to already (e.g. by `LoggerConfig.autoDetect`:
 * the console, or IntelliJ's log), which still gets every message as before; so it is to be
 * called after that routing is set up. Returns the sink installed.
 */
fun teeLoggerTo(log: ConsoleLog): LoggerSink {
    val previous = Logger.sink
    val sink = LoggerSink { level, message ->
        // the message is built at most once, and only if needed
        val text by lazy(message)
        if (level != LogLevel.OFF && level.ordinal <= Logger.level.ordinal)
            log.append(consoleLineKind(level), "[${level.name}] $text")
        previous?.log(level) { text }
    }
    Logger.sink = sink
    return sink
}

private fun consoleLineKind(level: LogLevel): ConsoleLineKind =
    when (level) {
        LogLevel.ERROR -> ConsoleLineKind.ERROR
        LogLevel.WARN -> ConsoleLineKind.WARNING
        else -> ConsoleLineKind.INFO
    }
