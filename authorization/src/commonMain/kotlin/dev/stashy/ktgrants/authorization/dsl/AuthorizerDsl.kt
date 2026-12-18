package dev.stashy.ktgrants.authorization.dsl

import dev.stashy.ktgrants.authorization.*
import dev.stashy.ktgrants.authorization.api.Actor

@AuthorizationDsl
public interface AuthorizerDsl {
    public companion object : AuthorizerDsl

    context(ctx: RequirementContext<E>)
    public val <E> action: Action get() = ctx.action

    context(ctx: RequirementContext<E>)
    public val <E> target: E get() = ctx.target

    context(ctx: RequirementContext<E>)
    public val <E> actor: Actor get() = ctx.actor

    context(ctx: RequirementContext<*>)
    public fun ensure(requirement: Requirement): Unit = ctx.ensure(requirement)

    context(ctx: RequirementContext<*>)
    public fun ensure(result: Requirement.Result): Unit = ctx.ensure { result }

    context(ctx: RequirementContext<*>)
    public fun ensure(check: Boolean): Unit = ensure(check.toResult())

    context(ctx: RequirementContext<*>)
    public fun allow(): Unit = ensure(true)

    context(ctx: RequirementContext<*>)
    public fun deny(reason: String? = null): Unit = ctx.deny(reason)

    context(ctx: RequirementContext<*>)
    public fun on(vararg actions: Action, run: () -> Unit): Unit = ctx.on(actions.toSet(), run)
}
