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

    // ---- What is not a slice ----
    // Each package gets only what it uses. The layout gives the web annotations to the controllers and
    // @Configuration to config; a package that claims the same exclusive owns it together with them.

    // Generated from the wirespec contracts: the handler interfaces carry the mapping annotations, and
    // the native hints register the generated types for reflection
    pkg("api") {
        exclusive("org.springframework.web.bind.annotation")
        exclusive("org.springframework.context.annotation.Configuration")
        allow("community.flock.wirespec.kotlin")
        allow("org.springframework.aot.hint")
        allow("org.springframework.context.annotation.ImportRuntimeHints")
    }

    // Application.kt and the configuration that starts the scans and imports the configuration of the
    // application and of the slices that need it up front
    pkg("application") {
        flat()
        exclusive("org.springframework.context.annotation.Configuration")
        allow("community.flock.eco.workday.application.config")
        allow("community.flock.eco.workday.application.email.config")
        allow("community.flock.eco.workday.application.expense.config")
        allow("community.flock.eco.workday.application.google.config")
        allow("community.flock.eco.workday.application.user.config")
        allow("community.flock.wirespec.integration.spring.kotlin.configuration")
        allow("org.springframework.beans.factory.annotation.Value")
        allow("org.springframework.boot.SpringApplication")
        allow("org.springframework.boot.autoconfigure.SpringBootApplication")
        allow("org.springframework.boot.autoconfigure.data.rest")
        allow("org.springframework.boot.autoconfigure.domain")
        allow("org.springframework.boot.web.servlet.support")
        allow("org.springframework.context.ConfigurableApplicationContext")
        allow("org.springframework.context.annotation")
        allow("org.springframework.data.jpa.repository.config")
        allow("org.springframework.stereotype")
    }

    // Spring, security and wirespec configuration of the whole application
    pkg("application.config") {
        exclusive("org.springframework.context.annotation.Configuration")
        allow("org.slf4j")
        allow("org.springframework.beans.factory.annotation")
        allow("org.springframework.boot.autoconfigure.condition")
        allow("org.springframework.context.annotation")
        allow("org.springframework.core")
        allow("org.springframework.stereotype")
        // Domain events published through the port of common, with the Spring event publisher
        allow("community.flock.eco.workday.application.common.domain.model")
        allow("community.flock.eco.workday.application.common.domain.ports")
        allow("org.springframework.context.ApplicationEventPublisher")
        // The security filter chain: form login and the API key filter of the user slice, or Hydra
        // tokens of which the Kratos identity is resolved to a user
        allow("community.flock.eco.workday.application.user.adapters.inbound.security")
        allow("community.flock.eco.workday.application.user.domain.model")
        allow("community.flock.eco.workday.application.user.domain.services")
        allow("jakarta.servlet")
        allow("org.springframework.dao")
        allow("org.springframework.http")
        allow("org.springframework.security")
        allow("org.springframework.web.client")
        allow("com.fasterxml.jackson.annotation")
        // The serialization of the wirespec endpoints
        allow("com.fasterxml.jackson.databind")
        allow("community.flock.wirespec.integration.jackson")
        // Serving the frontend, and the OpenAPI documentation
        allow("org.springframework.web.servlet")
        allow("org.springdoc.core.models")
    }
    // Stand-ins for the mail and the document storage, for tests and development
    pkg("application.config.cloud") {
        exclusive("org.springframework.context.annotation.Configuration")
        allow("community.flock.eco.workday.application.document.domain.model")
        allow("community.flock.eco.workday.application.document.domain.ports")
        allow("jakarta.mail.internet")
        allow("org.slf4j")
        allow("org.springframework.boot.autoconfigure.condition")
        allow("org.springframework.boot.context.properties")
        allow("org.springframework.context.ApplicationEventPublisher")
        allow("org.springframework.context.annotation")
        allow("org.springframework.stereotype")
        allow("org.springframework.web.multipart")
    }
    // The properties of the application
    pkg("application.config.properties") {
        exclusive("org.springframework.context.annotation.Configuration")
        allow("org.springframework.boot.context.properties")
        allow("org.springframework.context.annotation")
    }

    // Liquibase custom changes
    pkg("application.migrations") {
        allow("liquibase.change.custom")
        allow("liquibase.database")
        allow("liquibase.exception")
        allow("liquibase.resource")
    }

    // The mock data loaders, only compiled with the develop profile. They may use the whole
    // application: the repositories and domain services of every slice, and its authorities.
    pkg("application.mocks") {
        allow("community.flock.eco.workday.application")
        allow("org.slf4j")
        allow("org.springframework.boot.autoconfigure.condition")
        allow("org.springframework.stereotype")
    }

    // ---- What the slices get on top of the layout ----
    slice {
        // In slice { } a name that starts with a package of the layout, such as "domain", means that
        // package of the same slice; other features are named in full

        // -- What a slice offers the other slices --
        // Another slice may only use its domain services, the domain model they take and return, and the
        // authorities that guard its endpoints
        exported("domain.services")
        exported("domain.model")
        exported("authority")

        // -- Every layer outside the domain --
        // The generated API types, the shared kernel in common (base entities, mappers, paging, the
        // approval check), the properties of the application, wirespec, logging and the Spring stereotypes
        allow("api")
        allow("community.flock.eco.workday.application.common")
        allow("community.flock.eco.workday.application.config.properties")
        allow("community.flock.wirespec.kotlin")
        allow("org.slf4j")
        allow("org.springframework.stereotype")

        // -- config: <Feature>Configuration creates the domain service as a bean --
        pkg("config") {
            exclusive("org.springframework.context.annotation.Configuration")
            // The domain of the slice and the adapters that implement its ports
            allow("domain")
            allow("adapters.outbound")
            // The aggregation slice reads the average sick, holiday, public and training days of the application
            allow("community.flock.eco.workday.application.ApplicationConstants")
            // To be removed: a domain service still reads other slices through their persistence ports, so
            // its configuration passes in those ports and their adapters. Once a service asks the other
            // slice's domain service through a port of its own, these go
            allow("community.flock.eco.workday.application.assignment.domain.ports")
            allow("community.flock.eco.workday.application.client.domain.ports")
            allow("community.flock.eco.workday.application.contract.domain.ports")
            allow("community.flock.eco.workday.application.event.domain.ports")
            allow("community.flock.eco.workday.application.expense.domain.ports")
            allow("community.flock.eco.workday.application.leaveday.domain.ports")
            allow("community.flock.eco.workday.application.logo.domain.ports")
            allow("community.flock.eco.workday.application.person.domain.ports")
            allow("community.flock.eco.workday.application.project.domain.ports")
            allow("community.flock.eco.workday.application.sickday.domain.ports")
            allow("community.flock.eco.workday.application.user.domain.ports")
            allow("community.flock.eco.workday.application.workday.domain.ports")
            allow("community.flock.eco.workday.application.assignment.adapters.outbound.database")
            allow("community.flock.eco.workday.application.client.adapters.outbound.database")
            allow("community.flock.eco.workday.application.contract.adapters.outbound.database")
            allow("community.flock.eco.workday.application.event.adapters.outbound.database")
            allow("community.flock.eco.workday.application.expense.adapters.outbound.database")
            allow("community.flock.eco.workday.application.leaveday.adapters.outbound.database")
            allow("community.flock.eco.workday.application.logo.adapters.outbound.database")
            allow("community.flock.eco.workday.application.person.adapters.outbound.database")
            allow("community.flock.eco.workday.application.project.adapters.outbound.database")
            allow("community.flock.eco.workday.application.sickday.adapters.outbound.database")
            allow("community.flock.eco.workday.application.user.adapters.outbound.database")
            allow("community.flock.eco.workday.application.workday.adapters.outbound.database")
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

        // The authorities of the slice, which its controllers check
        pkg("authority") { }

        // -- Inbound adapters --
        // On top of the HTTP types the layout gives a controller: paging, the signed-in user and error responses
        pkg("adapters.inbound.controllers") {
            allow("adapters.inbound.mappers")
            allow("authority")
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
            // To be removed: an API mapper reuses the API mapper of another slice for the parts it embeds,
            // the assignment of a work day and the client and project of an assignment
            allow("community.flock.eco.workday.application.assignment.adapters.inbound.mappers")
            allow("community.flock.eco.workday.application.client.adapters.inbound.mappers")
            allow("community.flock.eco.workday.application.project.adapters.inbound.mappers")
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
            // To be removed: an entity refers to the entity of another slice (a JPA relation), so its
            // repository and persistence adapter use that entity too
            allow("community.flock.eco.workday.application.assignment.adapters.outbound.database.model")
            allow("community.flock.eco.workday.application.client.adapters.outbound.database.model")
            allow("community.flock.eco.workday.application.person.adapters.outbound.database.model")
            allow("community.flock.eco.workday.application.project.adapters.outbound.database.model")
            allow("community.flock.eco.workday.application.user.adapters.outbound.database.model")
            // The persistence adapter owns the transaction
            allow("org.springframework.transaction.annotation")
            // The entity listener of the common slice publishes what happens to an entity as Spring events
            allow("org.springframework.context.ApplicationEventPublisher")
        }
        pkg("adapters.outbound.database.model") {
            // To be removed: the JPA relations to the entities of other slices, such as the person of a
            // leave day, the client and project of an assignment and the documents of an expense
            allow("community.flock.eco.workday.application.assignment.adapters.outbound.database.model")
            allow("community.flock.eco.workday.application.client.adapters.outbound.database.model")
            allow("community.flock.eco.workday.application.document.adapters.outbound.database.model")
            allow("community.flock.eco.workday.application.person.adapters.outbound.database.model")
            allow("community.flock.eco.workday.application.project.adapters.outbound.database.model")
            allow("community.flock.eco.workday.application.user.adapters.outbound.database.model")
            allow("com.fasterxml.jackson.annotation")
            // How an entity fetches a collection, such as the attendances of an event in batches
            allow("org.hibernate.annotations")
        }
        pkg("adapters.outbound.database.mappers") {
            // To be removed: with the JPA relations, an entity mapper maps the related entity of another
            // slice with that slice's entity mapper
            allow("community.flock.eco.workday.application.assignment.adapters.outbound.database.mappers")
            allow("community.flock.eco.workday.application.assignment.adapters.outbound.database.model")
            allow("community.flock.eco.workday.application.client.adapters.outbound.database.mappers")
            allow("community.flock.eco.workday.application.client.adapters.outbound.database.model")
            allow("community.flock.eco.workday.application.document.adapters.outbound.database.mappers")
            allow("community.flock.eco.workday.application.document.adapters.outbound.database.model")
            allow("community.flock.eco.workday.application.person.adapters.outbound.database.mappers")
            allow("community.flock.eco.workday.application.person.adapters.outbound.database.model")
            allow("community.flock.eco.workday.application.project.adapters.outbound.database.mappers")
            allow("community.flock.eco.workday.application.project.adapters.outbound.database.model")
            allow("community.flock.eco.workday.application.user.adapters.outbound.database.mappers")
            allow("community.flock.eco.workday.application.user.adapters.outbound.database.model")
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
            allow("adapters.outbound.markdown")
            allow("com.openhtmltopdf")
            allow("org.thymeleaf")
        }
        pkg("adapters.outbound.word") {
            allow("adapters.outbound.markdown")
            allow("org.apache.poi")
            allow("org.apache.xmlbeans")
            allow("org.commonmark")
            allow("org.openxmlformats")
        }
        pkg("adapters.outbound.images") { allow("org.apache.batik") }

        // -- The domain: isolated, on top of the JDK and Kotlin only what is named here --
        // The goal: a domain uses only its own slice and the shared kernel, the domain model of common
        // (paging, approval, events, the working-day calendar). What it needs of another slice it asks
        // through a port of its own, which an outbound adapter implements with that slice's domain service.
        pkg("domain.model") {
            allow("community.flock.eco.workday.application.common.domain.model")
            // To be removed: a model that embeds the model of another slice, such as the person of a
            // contract or the client and project of an assignment, instead of an id or a type of its own
            allow("community.flock.eco.workday.application.assignment.domain.model")
            allow("community.flock.eco.workday.application.client.domain.model")
            allow("community.flock.eco.workday.application.contract.domain.model")
            allow("community.flock.eco.workday.application.event.domain.model")
            allow("community.flock.eco.workday.application.leaveday.domain.model")
            allow("community.flock.eco.workday.application.person.domain.model")
            allow("community.flock.eco.workday.application.project.domain.model")
            allow("community.flock.eco.workday.application.sickday.domain.model")
            allow("community.flock.eco.workday.application.user.domain.model")
            allow("community.flock.eco.workday.application.workday.domain.model")
        }
        pkg("domain.ports") {
            allow("community.flock.eco.workday.application.common.domain.model")
        }
        pkg("domain.services") {
            // It publishes its events through the port of common
            allow("community.flock.eco.workday.application.common.domain.model")
            allow("community.flock.eco.workday.application.common.domain.ports")
            // To be removed: a service that reads another slice through that slice's persistence port and
            // model, and the hack days the budget summary and the hack day reports take from the event service
            allow("community.flock.eco.workday.application.assignment.domain.model")
            allow("community.flock.eco.workday.application.client.domain.model")
            allow("community.flock.eco.workday.application.contract.domain.model")
            allow("community.flock.eco.workday.application.event.domain.model")
            allow("community.flock.eco.workday.application.expense.domain.model")
            allow("community.flock.eco.workday.application.leaveday.domain.model")
            allow("community.flock.eco.workday.application.logo.domain.model")
            allow("community.flock.eco.workday.application.person.domain.model")
            allow("community.flock.eco.workday.application.project.domain.model")
            allow("community.flock.eco.workday.application.sickday.domain.model")
            allow("community.flock.eco.workday.application.user.domain.model")
            allow("community.flock.eco.workday.application.workday.domain.model")
            allow("community.flock.eco.workday.application.assignment.domain.ports")
            allow("community.flock.eco.workday.application.client.domain.ports")
            allow("community.flock.eco.workday.application.contract.domain.ports")
            allow("community.flock.eco.workday.application.event.domain.ports")
            allow("community.flock.eco.workday.application.expense.domain.ports")
            allow("community.flock.eco.workday.application.leaveday.domain.ports")
            allow("community.flock.eco.workday.application.logo.domain.ports")
            allow("community.flock.eco.workday.application.person.domain.ports")
            allow("community.flock.eco.workday.application.project.domain.ports")
            allow("community.flock.eco.workday.application.sickday.domain.ports")
            allow("community.flock.eco.workday.application.user.domain.ports")
            allow("community.flock.eco.workday.application.workday.domain.ports")
            allow("community.flock.eco.workday.application.event.domain.services")
        }
    }
}
