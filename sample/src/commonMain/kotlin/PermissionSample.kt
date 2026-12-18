import dev.stashy.ktgrants.permissions.Permission
import dev.stashy.ktgrants.permissions.Subject
import dev.stashy.ktgrants.permissions.api.Permissible
import dev.stashy.ktgrants.permissions.api.hasPermission
import dev.stashy.ktgrants.permissions.permission
import model.*
import model.PermissionModel.on

// some example data
object System : Permissible.Scope by Permissible.Scope<System>()

val user = User(
    id = Id("user-1"),
    permissions = setOf(
        PermissionModel.permission { Read any Foo }
    )
)

// DSL via context
context(_: PermissionModel)
fun contextService() {
    val foo = Foo(id = Id("bar"), content = "baz")
    val userContext = UserContext(user)

    if (userContext.hasPermission { Read on foo }) {
        // do things
    } else {
        throw IllegalArgumentException("User ${user.id} does not have permission to read ${foo.id}")
    }
}

// without context or using lambdas
fun simpleService() {
    val systemId = Subject("dev1")
    val actor = PermissionModel.actorOf(
        Id("actor"),
        setOf(PermissionModel.Role.Admin on System.withSubject(systemId))
    )
    val permission = Permission(System, systemId, PermissionModel.Write)

    if (actor.hasPermission(permission)) {
        // write
    } else {
        throw IllegalArgumentException("Permission ${permission.asString()} missing")
    }
}
