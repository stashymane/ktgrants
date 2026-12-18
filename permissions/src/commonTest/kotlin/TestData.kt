import dev.stashy.ktgrants.permissions.Grant
import dev.stashy.ktgrants.permissions.Subject
import dev.stashy.ktgrants.permissions.SubjectProvider
import dev.stashy.ktgrants.permissions.api.Permissible
import kotlinx.serialization.Serializable
import kotlin.jvm.JvmInline

@Serializable
@JvmInline
value class Id(val value: String) : SubjectProvider {
    override fun toSubject(): Subject = Subject(value)
}

@Serializable
data class Foo(
    val id: Id,
    val name: String
) : Permissible.Instance by Foo.withSubject(id) {
    companion object : Permissible.Scope by Permissible.Scope<Foo>()
}

@Serializable
data class Bar(
    val id: Id,
    val description: String
) : Permissible.Instance by Permissible.Instance(Bar, id) {
    companion object : Permissible.Scope by Permissible.Scope<Bar>()
}

@Serializable
object System : Permissible.Scope by Permissible.Scope<System>()

object Grants {
    val Access by Grant

    val Read by Grant
    val Write by Grant
    val Create by Grant
    val Delete by Grant

    val FullControl by Grant
    val Admin by Grant
    val Owner by Grant
}
