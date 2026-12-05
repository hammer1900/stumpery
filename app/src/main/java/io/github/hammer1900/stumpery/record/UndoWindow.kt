package io.github.hammer1900.stumpery.record

/**
 * The undo window. Replay never reads a clock; this is the only place the window exists, and the
 * UI passes the persisted slip `ts` and its own wall clock.
 *
 * A backward clock change can reopen the window. That is accepted and documented.
 */
object UndoWindow {
    const val DURATION_MILLIS: Long = 60_000L

    fun isOpen(slipTs: Long, now: Long): Boolean =
        now < slipTs || now - slipTs < DURATION_MILLIS
}
