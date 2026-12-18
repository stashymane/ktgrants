package dev.stashy.ktgrants.authorization.api

import dev.stashy.ktgrants.authorization.Action
import dev.stashy.ktgrants.authorization.Authorization
import dev.stashy.ktgrants.authorization.RequirementContext
import dev.stashy.ktgrants.permissions.PermissionConfig

public typealias ContextualRequirementBuilder<E, P, C> = context(RequirementContext<E>) P.(C) -> Unit
public typealias RequirementBuilder<E, P> = ContextualRequirementBuilder<E, P, Unit>

public interface ContextualAuthorizer<E : Any, P : PermissionConfig, C> {
    context(config: P)
    public fun verify(entity: E, actor: Actor, action: Action, context: C): Authorization.Result

    public companion object {
        public operator fun <E : Any, P : PermissionConfig, C> invoke(
            builder: ContextualRequirementBuilder<E, P, C>
        ): ContextualAuthorizer<E, P, C> = Delegate(builder)

        internal class Delegate<E : Any, P : PermissionConfig, C>(
            private val builder: ContextualRequirementBuilder<E, P, C>
        ) : ContextualAuthorizer<E, P, C> {
            context(config: P)
            override fun verify(entity: E, actor: Actor, action: Action, context: C): Authorization.Result =
                RequirementContext.of(action, entity, actor).apply {
                    builder.invoke(this, config, context)
                }.result()
        }
    }
}

public interface Authorizer<E : Any, P : PermissionConfig> : ContextualAuthorizer<E, P, Unit> {
    context(config: P)
    public fun verify(entity: E, actor: Actor, action: Action): Authorization.Result =
        verify(entity, actor, action, Unit)

    public companion object {
        public operator fun <E : Any, P : PermissionConfig> invoke(
            builder: RequirementBuilder<E, P>
        ): Authorizer<E, P> = Adapter(builder)

        /**
         * Adapts a [ContextualAuthorizer] to an [Authorizer] using [Unit] as the context.
         */
        internal class Adapter<E : Any, P : PermissionConfig>(
            builder: RequirementBuilder<E, P>
        ) : Authorizer<E, P>, ContextualAuthorizer<E, P, Unit> by ContextualAuthorizer(builder)
    }
}
