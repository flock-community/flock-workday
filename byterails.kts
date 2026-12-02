import community.flock.byterails.dsl.PackageBuilder

// Architecture rules, checked on the compiled classes by the byterails Maven plugin (app/pom.xml).
// Names are relative to the base package community.flock.eco.workday. Byterails is a whitelist:
// a package that is not declared here may not exist.
byterails {
    kotlin()

    // The layout of a slice: an isolated domain.model, domain.ports and domain.services, an application
    // layer, and adapters.inbound and adapters.outbound with the controllers and the database code.
    // The slices that follow it are listed in app/pom.xml.
    hexagonalSpring()

    val webAnnotations = "org.springframework.web.bind.annotation"
    val configuration = "org.springframework.context.annotation.Configuration"

    // The layout gives the web annotations to the controllers and @Configuration to config. A package
    // that claims the same exclusive owns it together with them.
    val unrestricted: PackageBuilder.() -> Unit = {
        allowAnything()
        exclusive(webAnnotations)
        exclusive(configuration)
    }

    // Generated from the wirespec contracts: the handler interfaces carry the mapping annotations
    pkg("api", unrestricted)
    pkg("application") {
        flat()
        allowAnything()
        exclusive(configuration)
    }
    pkg("application.config", unrestricted)
    pkg("application.migrations") { allowAnything() }
    // Only compiled with the develop profile
    pkg("application.mocks", unrestricted)

    // Features that are not in the layout yet: anything goes, except in their domain package.
    listOf(
        "aggregation", "budget", "calendar", "common", "cv", "email", "google", "todo", "user",
    ).forEach { pkg("application.$it", unrestricted) }
    listOf("application.common.domain", "application.user.domain").forEach {
        pkg(it) {
            isolated()
            allow("application.common.domain")
            allow("application.person.domain.model")
            allow("application.user.domain")
        }
    }

    slice {
        // A name that starts with "application" would be read as the application layer of the slice,
        // so the other features are named in full here.
        val features = "community.flock.eco.workday.application"

        // What every layer outside the domain may use
        allow("api")
        allow(features)
        allow("community.flock.kmapper")
        allow("community.flock.wirespec.kotlin")
        allow("org.slf4j")
        allow("org.springframework.stereotype")

        // <Feature>Configuration creates the domain service as a bean
        pkg("config") {
            exclusive(configuration)
            allow("org.springframework.context.annotation")
        }

        // On top of the HTTP types the layout gives a controller: paging, the signed-in user and error responses
        pkg("adapters.inbound.controllers") {
            allow("org.springframework.boot.web.server")
            allow("org.springframework.data.domain")
            allow("org.springframework.security.core")
            allow("org.springframework.web.server")
        }

        // The persistence adapter owns the transaction
        pkg("adapters.outbound.database") { allow("org.springframework.transaction.annotation") }
        pkg("adapters.outbound.database.model") {
            allow("com.fasterxml.jackson.annotation")
            // How an entity fetches a collection, such as the attendances of an event in batches
            allow("org.hibernate.annotations")
        }
        pkg("adapters.outbound.mail") {
            allow("org.json")
            // The work day mail names the month in the locale of the request
            allow("org.springframework.context.i18n")
        }
        // Document storage: a Google Cloud bucket or the local disk, chosen by a property
        pkg("adapters.outbound.storage") {
            allow("com.google.cloud")
            allow("org.springframework.beans.factory.annotation")
            allow("org.springframework.boot.autoconfigure.condition")
        }

        // A listener takes the domain events other slices publish to a domain service
        pkg("adapters.inbound.listeners") { allow("org.springframework.context.event") }

        // The shared kernel: paging and approval types, and the people, users, clients, projects,
        // assignments, contracts, leave days and sick days other domains refer to
        listOf("domain.model", "domain.ports", "domain.services").forEach {
            pkg(it) {
                allow("$features.assignment.domain.model")
                allow("$features.client.domain.model")
                allow("$features.common.domain")
                allow("$features.contract.domain.model")
                allow("$features.leaveday.domain.model")
                allow("$features.person.domain.model")
                allow("$features.project.domain.model")
                allow("$features.sickday.domain.model")
                allow("$features.user.domain")
            }
        }
        // A domain service looks these up through the port of the slice that owns them
        pkg("domain.services") {
            allow("$features.assignment.domain.ports")
            allow("$features.client.domain.ports")
            allow("$features.contract.domain.ports")
            allow("$features.leaveday.domain.ports")
            allow("$features.person.domain.ports")
            allow("$features.project.domain.ports")
            allow("$features.sickday.domain.ports")
        }
    }
}
