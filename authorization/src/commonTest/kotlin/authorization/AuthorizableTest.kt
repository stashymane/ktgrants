package authorization

import Foo
import Id
import dev.stashy.ktgrants.authorization.api.actorOf
import dev.stashy.ktgrants.authorization.api.authorize
import dev.stashy.ktgrants.permissions.dsl.GrantDsl.Companion.on
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AuthorizableTest {
    private val foo = Foo(Id("foo"), "test")
    private val config = AuthModel

    @Test
    fun `authorize delegates to entity authorizer`() = context(config) {
        val actor = actorOf(foo, setOf(config.Read on foo))

        assertTrue(actor.authorize { Reading the foo }.isSuccess)
        assertTrue(actor.authorize { Creating the foo }.isSuccess)
        assertFalse(actor.authorize { Writing the foo }.isSuccess)
    }
}
