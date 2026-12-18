# ktgrants

![Maven Central Version](https://img.shields.io/maven-central/v/dev.stashy.ktgrants/permissions?logo=apachemaven&label=central)
![Maven Snapshot](https://img.shields.io/maven-metadata/v?metadataUrl=https%3A%2F%2Fcentral.sonatype.com%2Frepository%2Fmaven-snapshots%2Fdev%2Fstashy%2Fktgrants%2Fpermissions%2Fmaven-metadata.xml&strategy=latestProperty&label=snapshot)

---
ergonomic permission and authorization library

> [!WARNING]
> Currently only available as a snapshot. Check the snapshot instructions below.  
> Full release depends on [Kotlin multi-field value class support][MFVC support].

## Setup

```toml
[versions]
ktgrants = "version"

[libs]
ktgrants-permissions = { module = "dev.stashy.ktgrants:permissions", version.ref = "ktgrants" }
ktgrants-authorization = { module = "dev.stashy.ktgrants:authorization", version.ref = "ktgrants" }
```

<details>
<summary>Snapshot versions</summary>

`settings.gradle.kts` or `build.gradle.kts`

```kotlin
repositories {
    maven("https://central.sonatype.com/repository/maven-snapshots/") {
        name = "Central Portal Snapshots"

        content {
            // only include specific libraries for snapshots here
            includeGroup("dev.stashy.ktgrants")
        }
    }
    mavenCentral()
}
```

</details>

## Example

> [!NOTE]
> For a full example, check out the sample submodule.

`versions.toml`

### Model

```kotlin
object PermissionModel : PermissionConfig, AuthConfig {
    val Read by Grant
    val Write by Grant
    val Create by Grant
    val Delete by Grant

    val Admin by Grant
    // ...

    val Reading by Action
    val Writing by Action
    val Creating by Action
    val Deleting by Action

    override val policy: PermissionPolicy = policyOf {
        grants {
            Admin provides setOf(Read, Write, Create, Delete)
        }
        wildcard {
            grant = true // enables matching grants against wildcard, e.g. `foo:subject:*` matching any grant
        }
    }
}
```

### Permissions

```kotlin
data class Foo(
    val id: Id,
    val content: String,
) : Permissible.Instance by Foo.withSubject(id) {
    companion object : Permissible.Scope by Permissible.Scope<Foo>()
}

context(PermissionModel) {
    // entity we want to authorize for
    val foo = Foo(id = Id("bar"), content = "baz")

    // pretend this is data fetched from the database
    val user = User(
        id = Id("user-1"), // `Id` implements `SubjectProvider`
        permissions = setOf(permission { Read any Foo }) // gives user "foo:*:read" permission
    )

    // user context expands permission entries based on the current model
    val userContext = UserContext(user)

    if (userContext.hasPermission { Read on foo }) { // checks if user has "foo:bar:read"
        // do things - succeeds since `user` has `foo:*:read` permission
    } else {
        throw IllegalArgumentException("User ${user.id} does not have permission to read ${foo.id}")
    }
}
```

### Authorization

```kotlin
// authorizers should preferably be constructed only once,
// therefore putting them inside of classes is discouraged
private object FooAuthorizer : Authorizer<Foo, PermissionModel> by Authorizer({
    on(Reading, Creating) {
        ensure(
            actor.hasPermission { Read on target } otherwise { "Read permission required" }
        )
        // additional checks if needed
    }
    on(Writing) {
        ensure(
            actor.hasPermission { Write on target } otherwise { "Write permission required" }
        )
    }
    on(Deleting) {
        deny("Deleting is not allowed")
    }
})

// updated Foo class from the Permissions example, now implementing Authorized<...>
data class Foo(
    val id: Id,
    val content: String,
) : Permissible.Instance by Foo.withSubject(id),
    Authorized<Foo, PermissionModel> by Authorized.by(FooAuthorizer) {
    companion object : Permissible.Scope by Permissible.Scope<Foo>()
}

context(PermissionModel) {
    // same setup as before
    val foo = Foo(id = Id("bar"), content = "baz")
    val user = User(
        id = Id("user-1"),
        permissions = setOf(permission { Read any Foo })
    )
    val userContext = UserContext(user)

    userContext.authorize { Reading the foo }.fold(
        onSuccess = {
            // read foo
        },
        onFailure = { failure ->
            val reasons = failure.results.mapNotNull { requirementResult ->
                (requirementResult as? Requirement.Result.Denied)?.reason
            }
            throw IllegalArgumentException(
                "User ${user.id} is not allowed to read ${foo.id}: ${reasons.joinToString()}"
            )
        }
    )
}
```

[MFVC support]: https://youtrack.jetbrains.com/issue/KT-77734
