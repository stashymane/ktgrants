package dev.stashy.ktgrants.permissions.api

import dev.stashy.ktgrants.permissions.Scope
import dev.stashy.ktgrants.permissions.ScopeProvider
import dev.stashy.ktgrants.permissions.Subject
import dev.stashy.ktgrants.permissions.SubjectProvider

public sealed interface Permissible {
    public interface Instance : Permissible, ScopeProvider, SubjectProvider {
        public val scope: dev.stashy.ktgrants.permissions.Scope
        public val subject: Subject

        override fun toScope(): dev.stashy.ktgrants.permissions.Scope = scope
        override fun toSubject(): Subject = subject

        private value class Snapshot(
            override val scope: dev.stashy.ktgrants.permissions.Scope,
            override val subject: Subject
        ) : Instance

        public companion object {
            public operator fun invoke(scopeProvider: ScopeProvider, subjectProvider: SubjectProvider): Instance =
                Snapshot(scopeProvider.toScope(), subjectProvider.toSubject())
        }
    }
    
    public interface Scope : Permissible, ScopeProvider {
        public val scope: dev.stashy.ktgrants.permissions.Scope

        public fun withSubject(subject: SubjectProvider): Instance = Instance(scope, subject.toSubject())

        override fun toScope(): dev.stashy.ktgrants.permissions.Scope = scope

        private value class Snapshot(override val scope: dev.stashy.ktgrants.permissions.Scope) : Permissible.Scope

        public companion object {
            public operator fun invoke(scope: dev.stashy.ktgrants.permissions.Scope): Permissible.Scope =
                Snapshot(scope)

            public inline operator fun <reified T> invoke(): Permissible.Scope =
                Scope(Scope(T::class))
        }
    }
}
