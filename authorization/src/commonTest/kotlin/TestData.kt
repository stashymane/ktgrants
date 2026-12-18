import authorization.AuthModel
import dev.stashy.ktgrants.authorization.api.Authorized
import dev.stashy.ktgrants.authorization.api.Authorizer
import dev.stashy.ktgrants.authorization.api.ContextualAuthorizer
import dev.stashy.ktgrants.authorization.api.ContextuallyAuthorized
import dev.stashy.ktgrants.authorization.ensureEquals
import dev.stashy.ktgrants.permissions.Subject
import dev.stashy.ktgrants.permissions.SubjectProvider
import dev.stashy.ktgrants.permissions.api.Permissible
import dev.stashy.ktgrants.permissions.api.hasPermission
import kotlinx.serialization.Serializable
import kotlin.jvm.JvmInline

@Serializable
@JvmInline
value class Id(val value: String) : SubjectProvider {
    override fun toSubject(): Subject = Subject(value)
}

@Serializable
object System : Permissible.Scope by Permissible.Scope<System>()

@Serializable
data class Foo(
    val id: Id,
    val name: String
) : Permissible.Instance by Foo.withSubject(id),
    Authorized<Foo, AuthModel> by Authorized.by(FooAuthorizer) {
    companion object : Permissible.Scope by Permissible.Scope<Foo>()
}

@Serializable
data class Bar(
    val id: Id,
    val description: String
) : Permissible.Instance by Bar.withSubject(id),
    ContextuallyAuthorized<Bar, AuthModel, String> by Authorized.by(BarAuthorizer) {
    companion object : Permissible.Scope by Permissible.Scope<Bar>()
}

private object FooAuthorizer : Authorizer<Foo, AuthModel> by Authorizer({
    on(Reading, Creating) {
        ensure(actor.hasPermission { Read on target })
        ensure(actor.hasPermission { Read on target })
        ensure(actor.hasPermission { Read on target })
    }
})

private object BarAuthorizer : ContextualAuthorizer<Bar, AuthModel, String> by ContextualAuthorizer({ reason ->
    on(Writing) {
        ensureEquals("allowed", reason)
    }
})
