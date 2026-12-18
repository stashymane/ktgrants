package authorization

import Bar
import Foo
import Id
import dev.stashy.ktgrants.authorization.api.Authorizer
import dev.stashy.ktgrants.authorization.api.ContextualAuthorizer
import dev.stashy.ktgrants.authorization.api.authorize
import dev.stashy.ktgrants.authorization.otherwise
import dev.stashy.ktgrants.permissions.api.hasPermission
import dev.stashy.ktgrants.permissions.dsl.GrantDsl.Companion.on
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DslTest {
    private val foo = Foo(Id("foo"), "test")
    private val config = AuthModel

    @Test
    fun `authorizable verification`() {
        val authorizer = Authorizer<Foo, AuthModel> {
            on(Reading, Creating) {
                ensure(actor.hasPermission { Read on target })
            }
        }
        val actor = config.actorOf(foo, setOf(config.Read on foo))

        with(config) {
            assertTrue(authorizer.verify(foo, actor, Reading))
            assertTrue(authorizer.verify(foo, actor, Creating))
            assertFalse(authorizer.verify(foo, actor, Writing))
        }
    }

    @Test
    fun `ensure supports direct results and requirement lambdas`() {
        val authorizer = Authorizer<Foo, AuthModel> {
            on(Reading) {
                ensure(
                    actor.hasPermission { Read on target } otherwise { "Read permission required" }
                )
                ensure {
                    actor.hasPermission { Read on target } otherwise { "Read permission required" }
                }
            }
        }
        val allowedActor = config.actorOf(foo, setOf(config.Read on foo))
        val deniedActor = config.actorOf(foo, emptySet())

        with(config) {
            assertTrue(authorizer.verify(foo, allowedActor, Reading))
            assertFalse(authorizer.verify(foo, deniedActor, Reading))
        }
    }

    @Test
    fun `authorizer is usable as contextual authorizer with unit context`() {
        val authorizer: ContextualAuthorizer<Foo, AuthModel, Unit> = Authorizer<Foo, AuthModel> {
            on(Reading) {
                ensure(true)
            }
        }
        val actor = config.actorOf(foo, emptySet())

        with(config) {
            assertTrue(authorizer.verify(foo, actor, Reading, Unit))
            assertFalse(authorizer.verify(foo, actor, Writing, Unit))
        }
    }

    @Test
    fun `contextual authorize delegates to entity authorizer`() {
        val bar = Bar(Id("bar"), "test")
        val actor = config.actorOf(foo, emptySet())

        context(config) {
            assertTrue(actor.authorize(config.Writing, bar, "allowed"))
            assertFalse(actor.authorize(config.Writing, bar, "denied"))
        }
    }

    @Test
    fun `contextual authorizable verification`() {
        val authorizer =
            ContextualAuthorizer<Foo, AuthModel, String> { reason ->
                on(Writing) {
                    ensure(reason == "allowed")
                }
            }
        val actor = config.actorOf(foo, emptySet())

        with(config) {
            assertTrue(authorizer.verify(foo, actor, Writing, "allowed"))
            assertFalse(authorizer.verify(foo, actor, Writing, "denied"))
        }
    }

    @Test
    fun `authorize uses separate authorizer`() {
        val authorizer = Authorizer<String, AuthModel> {
            on(Reading) {
                ensure(target == "allowed")
            }
        }
        val actor = config.actorOf(foo, emptySet())

        context(config) {
            assertTrue(actor.authorize(using = authorizer) { Reading the "allowed" })
            assertFalse(actor.authorize(using = authorizer) { Reading the "denied" })
            assertFalse(actor.authorize(using = authorizer) { Writing the "allowed" })
        }
    }

    @Test
    fun `contextual authorize uses separate authorizer`() {
        val authorizer = ContextualAuthorizer<String, AuthModel, String> { reason ->
            on(Writing) {
                ensure(target == reason)
            }
        }
        val actor = config.actorOf(foo, emptySet())

        context(config) {
            assertTrue(
                actor.authorize(using = authorizer, context = "allowed") { Writing the "allowed" }
            )
            assertFalse(
                actor.authorize(using = authorizer, context = "denied") { Writing the "allowed" }
            )
        }
    }
}
