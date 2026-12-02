import community.flock.byterails.dsl.PackageBuilder

// Architecture rules, checked on the compiled classes by the byterails Maven plugin (app/pom.xml).
// Names are relative to the base package community.flock.eco.workday. Byterails is a whitelist:
// a package that is not declared here may not exist.
byterails {
    kotlin()

    // The layout of a slice: an isolated domain.model, domain.ports and domain.services, an application
    // layer, and adapters.inbound and adapters.outbound with the controllers and the database code.
    // Every feature under application is such a slice, common (what the slices share) included; they
    // are listed in <slices> in app/pom.xml.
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

    // ---- What is not a slice ----

    // Generated from the wirespec contracts: the handler interfaces carry the mapping annotations
    pkg("api", unrestricted)
    // Application.kt and the configuration that starts the scans
    pkg("application") {
        flat()
        allowAnything()
        exclusive(configuration)
    }
    // Spring, security and wirespec configuration of the whole application
    pkg("application.config", unrestricted)
    // Liquibase custom changes
    pkg("application.migrations") { allowAnything() }
    // The mock data loaders, only compiled with the develop profile
    pkg("application.mocks", unrestricted)

    // ---- What the slices get on top of the layout ----
    slice {
        // A name that starts with "application" would be read as the application layer of the slice,
        // so the other features are named in full here.
        val features = "community.flock.eco.workday.application"

        // -- Every layer outside the domain --
        // The generated API types, the other slices (through their domain services, ports and models,
        // and the adapter helpers of common), wirespec, logging and the Spring stereotypes
        allow("api")
        allow(features)
        allow("community.flock.wirespec.kotlin")
        allow("org.slf4j")
        allow("org.springframework.stereotype")

        // -- config: <Feature>Configuration creates the domain service as a bean --
        pkg("config") {
            exclusive(configuration)
            allow("org.springframework.context.annotation")
            // The properties of a slice, and the password encoder the user slice shares with the form login
            allow("org.springframework.boot.context.properties")
            allow("org.springframework.security.crypto")
            // The email slice creates the Mailjet client, or its stand-in for tests and development
            allow("com.mailjet.client")
            // The google slice creates its Drive and Sheets clients from the credentials, the sheet
            // template named in a property, and only when the integration is enabled
            allow("com.google.api.gax.core")
            allow("org.springframework.beans.factory.annotation")
            allow("org.springframework.boot.autoconfigure.condition")
        }

        // -- Inbound adapters --
        // On top of the HTTP types the layout gives a controller: paging, the signed-in user and error responses
        pkg("adapters.inbound.controllers") {
            allow("org.springframework.boot.web.server")
            allow("org.springframework.data.domain")
            allow("org.springframework.security.core")
            allow("org.springframework.web.server")
            // The user slice tells which login the application is set to, and whether someone is logged in
            allow("org.springframework.beans.factory.annotation")
            allow("org.springframework.security.authentication")
            // The reminder mail names the month in the locale of the request
            allow("org.springframework.context.i18n")
            // The export to Google only exists when the integration is enabled
            allow("org.springframework.boot.autoconfigure.condition")
            // The advice of the common slice answers a request body Jackson cannot read with a 400
            allow("com.fasterxml.jackson.databind")
        }
        pkg("adapters.inbound.mappers") {
            // The calendar feed is rendered as iCalendar with biweekly
            allow("biweekly")
            // The common slice reads the paging and sorting of a request into the domain Pageable
            allow("org.springframework.data.domain")
        }
        // A listener takes the domain events other slices publish to a domain service
        pkg("adapters.inbound.listeners") { allow("org.springframework.context.event") }
        // Logging in: the principals, the API key filter and the login methods the security configuration picks from
        pkg("adapters.inbound.security") {
            allow("jakarta.servlet")
            allow("org.springframework.security")
            allow("org.springframework.web.filter")
        }

        // -- Outbound adapters: the database --
        pkg("adapters.outbound.database") {
            // The persistence adapter owns the transaction
            allow("org.springframework.transaction.annotation")
            // The entity listener of the common slice publishes what happens to an entity as Spring events
            allow("org.springframework.context.ApplicationEventPublisher")
        }
        pkg("adapters.outbound.database.model") {
            allow("com.fasterxml.jackson.annotation")
            // How an entity fetches a collection, such as the attendances of an event in batches
            allow("org.hibernate.annotations")
        }
        pkg("adapters.outbound.database.mappers") {
            // The cv slice keeps the content of a revision as JSON, written and read next to the entity mappers
            allow("com.fasterxml.jackson")
            // The common slice maps the domain Pageable and Page to and from the Spring Data ones
            allow("org.springframework.data.domain")
        }

        // -- Outbound adapters: everything else, each kind in a package of its own --
        // The mail a slice writes; it sends it with the domain EmailService of the email slice
        pkg("adapters.outbound.mail") {
            // The work day mail names the month in the locale of the request
            allow("org.springframework.context.i18n")
        }
        // The email slice sends a mail as a Mailjet request with JSON template variables
        pkg("adapters.outbound.mailjet") {
            allow("com.mailjet.client")
            allow("org.json")
            allow("org.springframework.context.i18n")
            allow("org.springframework.http")
        }
        // The Google Drive and Sheets clients of the google slice
        pkg("adapters.outbound.google") {
            allow("com.google.api")
            allow("com.google.auth")
        }
        // Document storage: a Google Cloud bucket or the local disk, chosen by a property
        pkg("adapters.outbound.storage") {
            allow("com.google.cloud")
            allow("org.springframework.beans.factory.annotation")
            allow("org.springframework.boot.autoconfigure.condition")
        }
        // The user slice: password hashing, and the authorities found on the classpath
        pkg("adapters.outbound.security") { allow("org.springframework.security.crypto") }
        pkg("adapters.outbound.authority") { allow("org.reflections") }
        // The cv slice as documents: Markdown read with commonmark, a PDF drawn from a Thymeleaf template
        // with OpenHTMLtoPDF, a Word document written with Apache POI, and images drawn with Batik
        pkg("adapters.outbound.markdown") { allow("org.commonmark") }
        pkg("adapters.outbound.pdf") {
            allow("com.openhtmltopdf")
            allow("org.thymeleaf")
        }
        pkg("adapters.outbound.word") {
            allow("org.apache.poi")
            allow("org.apache.xmlbeans")
            allow("org.commonmark")
            allow("org.openxmlformats")
        }
        pkg("adapters.outbound.images") { allow("org.apache.batik") }

        // -- The domain: isolated, on top of the JDK and Kotlin only what is named here --
        // The shared kernel: the domain model of common (paging, approval, events, the working-day
        // calendar), and the people, users, clients, projects, assignments, contracts, events, expenses,
        // leave days, logos, sick days and work days other domains refer to
        listOf("domain.model", "domain.ports", "domain.services").forEach {
            pkg(it) {
                allow("$features.assignment.domain.model")
                allow("$features.client.domain.model")
                allow("$features.common.domain.model")
                allow("$features.contract.domain.model")
                allow("$features.event.domain.model")
                allow("$features.expense.domain.model")
                allow("$features.leaveday.domain.model")
                allow("$features.logo.domain.model")
                allow("$features.person.domain.model")
                allow("$features.project.domain.model")
                allow("$features.sickday.domain.model")
                allow("$features.user.domain.model")
                allow("$features.workday.domain.model")
            }
        }
        // A domain service looks these up through the port of the slice that owns them, and publishes
        // its events through the port of common
        pkg("domain.services") {
            allow("$features.assignment.domain.ports")
            allow("$features.client.domain.ports")
            allow("$features.common.domain.ports")
            allow("$features.contract.domain.ports")
            allow("$features.event.domain.ports")
            allow("$features.expense.domain.ports")
            allow("$features.leaveday.domain.ports")
            allow("$features.logo.domain.ports")
            allow("$features.person.domain.ports")
            allow("$features.project.domain.ports")
            allow("$features.sickday.domain.ports")
            allow("$features.user.domain.ports")
            allow("$features.workday.domain.ports")
            // The budget summary and the hack day reports take the hack days someone missed from the service that works them out
            allow("$features.event.domain.services")
        }
    }
}
