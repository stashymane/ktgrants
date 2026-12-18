package authorization

import Foo
import Id
import dev.stashy.ktgrants.authorization.api.Authorizer
import dev.stashy.ktgrants.authorization.ensureEquals
import dev.stashy.ktgrants.authorization.ensureFalse
import dev.stashy.ktgrants.authorization.ensurePermission
import dev.stashy.ktgrants.authorization.ensureTrue
import dev.stashy.ktgrants.permissions.dsl.GrantDsl.Companion.on
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class RequirementsTest {
    @Test
    fun `basic requirements evaluate eagerly and messages lazily`() {
        val foo = Foo(Id("foo"), "test")
        val config = AuthModel
        val actor = config.actorOf(foo, emptySet())
        var conditionEvaluations = 0
        var messageEvaluations = 0

        val authorizer = Authorizer<Foo, AuthModel> {
            on(Reading) {
                ensureTrue(run { conditionEvaluations++; true }) {
                    messageEvaluations++
                    "unused"
                }
                ensureFalse(false) { messageEvaluations++; "unused" }
                ensureEquals("test", target.name)
            }
            on(Writing) {
                ensureTrue(run { conditionEvaluations++; false }) {
                    messageEvaluations++
                    "failure"
                }
                ensureFalse(true) { messageEvaluations++; "failure" }
                ensureEquals("expected", target.name) { messageEvaluations++; "failure" }
            }
        }

        with(config) {
            assertTrue(authorizer.verify(foo, actor, Reading).isSuccess)
            assertEquals(1, conditionEvaluations)
            assertEquals(0, messageEvaluations)

            assertFalse(authorizer.verify(foo, actor, Writing).isSuccess)
            assertEquals(2, conditionEvaluations)
            assertEquals(3, messageEvaluations)
        }
    }

    @Test
    fun `ensure permission allows the required grant`() {
        val foo = Foo(Id("foo"), "test")
        val config = AuthModel
        val actor = config.actorOf(foo, setOf(config.Read on foo))
        val authorizer = permissionAuthorizer()

        with(config) {
            assertTrue(authorizer.verify(foo, actor, Reading).isSuccess)
        }
    }

    @Test
    fun `ensure permission rejects a different grant`() {
        val foo = Foo(Id("foo"), "test")
        val config = AuthModel
        val actor = config.actorOf(foo, setOf(config.Write on foo))
        val authorizer = permissionAuthorizer()

        with(config) {
            assertFalse(authorizer.verify(foo, actor, Reading).isSuccess)
        }
    }

    private fun permissionAuthorizer() = Authorizer<Foo, AuthModel> {
        on(Reading) {
            ensurePermission { Read on target }
        }
    }
}
