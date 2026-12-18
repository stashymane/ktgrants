package dev.stashy.ktgrants.authorization.api

import dev.stashy.ktgrants.authorization.api.Actor.Companion.create
import dev.stashy.ktgrants.authorization.dsl.AuthorizeDsl
import dev.stashy.ktgrants.authorization.dsl.AuthorizerDsl
import dev.stashy.ktgrants.permissions.Permission
import dev.stashy.ktgrants.permissions.PermissionConfig
import dev.stashy.ktgrants.permissions.SubjectProvider

public interface AuthConfig : PermissionConfig, AuthorizerDsl, AuthorizeDsl {
    public fun actorOf(subject: SubjectProvider, permissions: Set<Permission>): Actor =
        create(policy, subject, permissions)
}

context(config: PermissionConfig)
public fun actorOf(subject: SubjectProvider, permissions: Set<Permission>): Actor =
    create(config.policy, subject, permissions)
