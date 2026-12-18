package dev.stashy.ktgrants.authorization

import dev.stashy.ktgrants.authorization.Requirement.Result.Denied
import kotlin.jvm.JvmInline

public fun interface Requirement {
    public fun evaluate(): Result

    public sealed interface Result {
        public value object Allowed : Result

        @JvmInline
        public value class Denied(public val reason: String? = null) : Result
    }
}

/**
 * Defines the failure [reason] of a [Result][Requirement.Result] if the result is [Denied].
 *
 * @param reason the reason why this condition failed.
 */
public inline infix fun Requirement.Result.otherwise(reason: () -> String): Requirement.Result = when (this) {
    Allowed -> Allowed
    is Denied -> Denied(reason())
}
