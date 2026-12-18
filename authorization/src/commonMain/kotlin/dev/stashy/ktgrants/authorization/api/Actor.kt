package dev.stashy.ktgrants.authorization.api

import dev.stashy.ktgrants.authorization.Action
import dev.stashy.ktgrants.authorization.Authorization
import dev.stashy.ktgrants.authorization.Authorization.Result
import dev.stashy.ktgrants.permissions.Permission
import dev.stashy.ktgrants.permissions.PermissionConfig
import dev.stashy.ktgrants.permissions.PermissionPolicy
import dev.stashy.ktgrants.permissions.SubjectProvider
import dev.stashy.ktgrants.permissions.api.PermissionHolder

public interface Actor : SubjectProvider, PermissionHolder {
    context(config: P)
    public fun <E, P> authorize(
        action: Action,
        entity: E,
    ): Result
            where E : Authorized<E, P>, P : PermissionConfig =
        entity.authorizer.verify(entity, this, action, Unit)

    context(config: P)
    public fun <E, P, C> authorize(
        action: Action,
        entity: E,
        context: C,
    ): Result
            where E : ContextuallyAuthorized<E, P, C>, P : PermissionConfig =
        entity.authorizer.verify(entity, this, action, context)

    context(config: P)
    public fun <E : Any, P> authorize(
        action: Action,
        entity: E,
        using: Authorizer<E, P>,
    ): Result where P : PermissionConfig =
        authorize(action, entity, Unit, using)

    context(config: P)
    public fun <E : Any, P, C> authorize(
        action: Action,
        entity: E,
        context: C,
        using: ContextualAuthorizer<E, P, C>,
    ): Result where P : PermissionConfig =
        using.verify(entity, this, action, context)

    public companion object {
        public fun create(
            policy: PermissionPolicy,
            subject: SubjectProvider,
            permissions: Set<Permission>
        ): Actor = Delegate(policy, subject, permissions)

        internal class Delegate(
            policy: PermissionPolicy,
            subject: SubjectProvider,
            permissions: Set<Permission>
        ) : Actor,
            PermissionHolder by PermissionHolder.create(policy, permissions),
            SubjectProvider by subject
    }
}

context(config: P)
public inline fun <E, P> Actor.authorize(
    builder: P.() -> Authorization<E>,
): Result
        where E : Authorized<E, P>, P : AuthConfig {
    val request = builder(config)
    return authorize(request.action, request.entity)
}

context(config: P)
public inline fun <E, P, C> Actor.authorize(
    context: C,
    builder: P.() -> Authorization<E>,
): Result
        where E : ContextuallyAuthorized<E, P, C>, P : AuthConfig {
    val request = builder(config)
    return authorize(request.action, request.entity, context)
}

context(config: P)
public inline fun <E : Any, P> Actor.authorize(
    using: Authorizer<E, P>,
    builder: P.() -> Authorization<E>,
): Result where P : AuthConfig {
    val request = builder(config)
    return authorize(request.action, request.entity, using)
}

context(config: P)
public inline fun <E : Any, P, C> Actor.authorize(
    using: ContextualAuthorizer<E, P, C>,
    context: C,
    builder: P.() -> Authorization<E>,
): Result where P : AuthConfig {
    val request = builder(config)
    return authorize(request.action, request.entity, context, using)
}
