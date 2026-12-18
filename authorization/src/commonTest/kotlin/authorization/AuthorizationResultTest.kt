package authorization

import Foo
import Id
import dev.stashy.ktgrants.authorization.*
import dev.stashy.ktgrants.authorization.Authorization.Result
import dev.stashy.ktgrants.authorization.Authorization.Result.Failure
import dev.stashy.ktgrants.authorization.Authorization.Result.Success
import dev.stashy.ktgrants.authorization.Requirement.Result.Allowed
import dev.stashy.ktgrants.authorization.Requirement.Result.Denied
import dev.stashy.ktgrants.authorization.api.Authorizer
import dev.stashy.ktgrants.authorization.api.authorize
import kotlin.test.*

class AuthorizationResultTest {
    @Test
    fun `success helpers only run successful branches`() {
        val result: Result = Success
        var successCalls = 0
        var failureCalls = 0

        assertTrue(result.isSuccess)
        assertFalse(result.isFailure)
        assertNull(result.failureOrNull())
        assertEquals("allowed", result.fold({ "allowed" }, { "denied" }))
        assertEquals(
            result,
            result.onSuccess { successCalls++ }.onFailure { failureCalls++ }
        )
        assertEquals(1, successCalls)
        assertEquals(0, failureCalls)
    }

    @Test
    fun `failure helpers expose results and only run failed branches`() {
        val results = listOf<Requirement.Result>(Denied(), Denied("denied"))
        val result: Result = Failure(results)
        var successCalls = 0
        var failureCalls = 0

        assertFalse(result.isSuccess)
        assertTrue(result.isFailure)
        assertEquals(results, result.failureOrNull()?.results)
        assertEquals(
            results,
            result.fold({ emptyList() }, { it.results })
        )
        assertEquals(
            result,
            result.onSuccess { successCalls++ }.onFailure {
                failureCalls++
                assertEquals(results, it.results)
            }
        )
        assertEquals(0, successCalls)
        assertEquals(1, failureCalls)
    }

    @Test
    fun `authorize reports every failed requirement result in evaluation order`() = context(AuthModel) {
        val foo = Foo(Id("foo"), "test")
        val actor = AuthModel.actorOf(foo, emptySet())
        var evaluations = 0
        val first = Denied("first")
        val second = Denied("second")
        val authorizer = Authorizer<Foo, AuthModel> {
            on(Reading) {
                ensure { evaluations++; first }
                ensure { evaluations++; Allowed }
                ensure { evaluations++; second }
            }
        }

        val result = actor.authorize(using = authorizer) { Reading the foo }

        assertEquals(listOf(first, second), assertIs<Failure>(result).results)
        assertEquals(3, evaluations)
    }

    @Test
    fun `authorization without requirements fails with an empty list`() = context(AuthModel) {
        val foo = Foo(Id("foo"), "test")
        val actor = AuthModel.actorOf(foo, emptySet())
        val authorizer = Authorizer<Foo, AuthModel> {
            on(Reading) { allow() }
        }

        val result = actor.authorize(using = authorizer) { Writing the foo }

        assertEquals(emptyList(), assertIs<Failure>(result).results)
    }
}
