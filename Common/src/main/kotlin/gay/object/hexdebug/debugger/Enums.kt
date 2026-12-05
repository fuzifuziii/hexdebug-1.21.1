package gay.`object`.hexdebug.debugger

enum class DebuggerState(val canPause: Boolean = false, val canResume: Boolean = false) {
    RUNNING(canPause = true),
    PAUSING(canPause = true),
    PAUSED(canResume = true),
    CAUGHT_MISHAP(canResume = true),
    TERMINATED,
}

enum class SourceBreakpointMode {
    EVALUATED,
    ESCAPED,
    ALL,
}

enum class ExceptionBreakpointType(val isDefault: Boolean) {
    UNCAUGHT_MISHAPS(true),
}
