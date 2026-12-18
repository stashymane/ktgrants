package dev.stashy.ktgrants.authorization

import dev.stashy.ktgrants.authorization.Requirement.Result.Denied
import dev.stashy.ktgrants.authorization.api.Actor

public sealed interface RequirementContext<E> {
    public val action: Action
    public val target: E
    public val actor: Actor

    public fun ensure(requirement: Requirement)
    public fun deny(reason: String? = null): Unit = ensure { Denied(reason) }
    
    public fun on(actions: Set<Action>, run: () -> Unit) {
        if (this.action in actions) run()
    }

    public companion object {
        internal fun <E> of(action: Action, target: E, actor: Actor): Delegate<E> =
            Delegate(action, target, actor)

        internal value class Delegate<E>(
            override val action: Action,
            override val target: E,
            override val actor: Actor,
            private val results: MutableList<Requirement.Result> = mutableListOf()
        ) : RequirementContext<E> {
            override fun ensure(requirement: Requirement) {
                results.add(requirement.evaluate())
            }

            internal fun result(): Authorization.Result {
                val failures = results.filterIsInstance<Denied>()
                return if (results.isNotEmpty() && failures.isEmpty()) {
                    Authorization.Result.Success
                } else {
                    Authorization.Result.Failure(failures)
                }
            }
        }
    }
}

/**
 * Returns a [Result][Requirement.Result] based on whether the condition is `true` or `false`.
 *
 * The failure message is evaluated only when the condition is `false`.
 * If a failure reason message is not needed, use [toResult] instead.
 *
 * @param reason the reason why this condition failed.
 */
context(_: RequirementContext<*>)
public inline infix fun Boolean.otherwise(reason: () -> String): Requirement.Result = when (this) {
    true -> Allowed
    false -> Denied(reason())
}

/**
 * Returns a [Result][Requirement.Result] based on whether the condition is `true` or `false`.
 *
 * If a failure reason message is needed, use [otherwise] instead.
 */
context(_: RequirementContext<*>)
public fun Boolean.toResult(): Requirement.Result = when (this) {
    true -> Allowed
    false -> Denied()
}
