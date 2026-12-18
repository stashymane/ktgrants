package dev.stashy.ktgrants.authorization

import dev.stashy.ktgrants.authorization.Requirement.Result.Allowed
import dev.stashy.ktgrants.authorization.Requirement.Result.Denied
import dev.stashy.ktgrants.permissions.Permission
import dev.stashy.ktgrants.permissions.PermissionConfig
import dev.stashy.ktgrants.permissions.permission

/**
 * Ensures [actual] is `true`, evaluating [message] only when it is `false`.
 */
context(_: RequirementContext<*>)
public inline fun ensureTrue(actual: Boolean, crossinline message: () -> String? = { null }): Unit =
    ensureResult(actual, message)

/**
 * Ensures [actual] is `false`, evaluating [message] only when it is `true`.
 */
context(_: RequirementContext<*>)
public inline fun ensureFalse(actual: Boolean, crossinline message: () -> String? = { null }): Unit =
    ensureResult(!actual, message)

/**
 * Ensures [actual] equals [expected], evaluating [message] only when they differ.
 */
context(_: RequirementContext<*>)
public inline fun <T> ensureEquals(expected: T, actual: T, crossinline message: () -> String? = { null }): Unit =
    ensureResult(expected == actual, message)

/**
 * Ensures the actor is granted the permission defined by [builder].
 */
context(ctx: RequirementContext<*>, config: C)
public inline fun <C : PermissionConfig> ensurePermission(crossinline builder: C.() -> Permission) {
    val permission = permission(builder)
    ensureTrue(ctx.actor.hasPermission(permission)) { "Permission ${permission.asString()} missing" }
}

@PublishedApi
context(ctx: RequirementContext<*>)
internal inline fun ensureResult(condition: Boolean, crossinline message: () -> String? = { null }): Unit = ctx.ensure {
    if (condition) Allowed else Denied(message())
}
