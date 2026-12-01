// Architecture rules, checked on the compiled classes by the byterails Maven plugin (app/pom.xml).
// Names are relative to the base package community.flock.eco.workday. Byterails is a whitelist:
// a package that is not declared here may not exist.
byterails {
    kotlin()

    // Generated from the wirespec contracts
    pkg("api") { allowAnything() }
    pkg("application") {
        flat()
        allowAnything()
    }
    pkg("application.config") { allowAnything() }
    pkg("application.migrations") { allowAnything() }
    // Only compiled with the develop profile
    pkg("application.mocks") { allowAnything() }

    // What every vertical slice may contain; the slices themselves are listed in app/pom.xml.
    slice {
        // The isolated domain: no Spring, no JPA, nothing of the application but other domain packages.
        pkg("domain") {
            isolated()
            allow("application.common.domain")
            allow("application.person.domain")
            allow("application.user.domain")
        }
        pkg("authority") { allowAnything() }
        pkg("config") { allowAnything() }
        pkg("controller") { allowAnything() }
        pkg("event") { allowAnything() }
        pkg("exception") { allowAnything() }
        pkg("filter") { allowAnything() }
        pkg("form") { allowAnything() }
        pkg("mapper") { allowAnything() }
        pkg("model") { allowAnything() }
        pkg("repository") { allowAnything() }
        pkg("service") { allowAnything() }
        pkg("util") { allowAnything() }
    }
}
