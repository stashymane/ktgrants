package dev.stashy.ktgrants.authorization

import dev.stashy.ktgrants.authorization.Authorization.Result.Failure
import dev.stashy.ktgrants.authorization.Authorization.Result.Success

public value class Authorization<out E>(
    val action: Action,
    val entity: E,
) {
    public sealed interface Result {
        public val isSuccess: Boolean
        public val isFailure: Boolean
            get() = !isSuccess

        public value object Success : Result {
            override val isSuccess: Boolean
                get() = true
        }

        /**
         * @property results the denied requirement results, or empty if no requirements were evaluated.
         */
        public value class Failure(public val results: List<Requirement.Result.Denied>) : Result {
            override val isSuccess: Boolean
                get() = false
        }
    }
}

public fun Authorization.Result.failureOrNull(): Failure? = this as? Failure

public inline fun <R> Authorization.Result.fold(
    onSuccess: () -> R,
    onFailure: (Failure) -> R,
): R = when (this) {
    Success -> onSuccess()
    is Failure -> onFailure(this)
}

public inline fun Authorization.Result.onSuccess(action: () -> Unit): Authorization.Result {
    if (this == Success) action()
    return this
}

public inline fun Authorization.Result.onFailure(action: (Failure) -> Unit): Authorization.Result {
    if (this is Failure) action(this)
    return this
}
