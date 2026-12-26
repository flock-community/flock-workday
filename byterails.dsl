// Architecture rules, checked on the compiled classes by the byterails Maven plugin (app/pom.xml).
// Names of this application are relative to the base package community.flock.eco.workday, except in
// slice { } (see there). Byterails is a whitelist: a package that is not declared here may not exist.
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
        allow("io.modelcontextprotocol.common")
        allow("io.modelcontextprotocol.json")
        allow("io.modelcontextprotocol.server")
        allow("io.modelcontextprotocol.spec")
        allow("reactor.core.publisher")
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
        allow("application.config")
        allow("application.email.config")
        allow("application.expense.config")
        allow("application.google.config")
        allow("application.user.config")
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
        allow("application.common.domain.model")
        allow("application.common.domain.ports")
        allow("org.springframework.context.ApplicationEventPublisher")
        // The security filter chains: form login and the API key filter of the user slice, or Hydra
        // tokens of which the Kratos identity is resolved to a user; the MCP server answers with a 401
        // of its own
        allow("application.mcp.adapters.inbound.mcp")
        allow("application.user.adapters.inbound.security")
        allow("application.user.domain.model")
        allow("application.user.domain.services")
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
        allow("application.document.domain.model")
        allow("application.document.domain.ports")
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
        allow("application")
        allow("org.slf4j")
        allow("org.springframework.boot.autoconfigure.condition")
        allow("org.springframework.stereotype")
    }

    // ---- What the slices get on top of the layout ----
    slice {
        // In slice { } a name that starts with a package of the layout, such as "domain", means that
        // package of the same slice. That includes "application", the application layer, so what is under
        // the application package of the base package is named in full here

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
            allow("biweekly")
            // The common slice reads the paging and sorting of a request into the domain Pageable
            allow("org.springframework.data.domain")
        }
        // A listener takes the domain events other slices publish to a domain service
        pkg("adapters.inbound.listeners") { allow("org.springframework.context.event") }
        // Logging in: the principals, the API key filter and the login methods the security configuration picks from
        pkg("adapters.inbound.security") {
            // Spring Security publishes a login on the website as an event
            allow("org.springframework.context.event")
            allow("jakarta.servlet")
            allow("org.springframework.security")
            allow("org.springframework.web.filter")
        }

        // The MCP server of the mcp slice: the servlet of the MCP SDK, and what an MCP client needs to log
        // in: the metadata of the protected resource, and the 401 that points to it. A slice whose controller
        // has an endpoint on a plain Spring mapping (binary, multipart) gives it to the tools here too
        pkg("adapters.inbound.mcp") {
            exclusive("org.springframework.web.bind.annotation")
            allow("adapters.inbound.controllers")
            allow("domain")
            allow("io.modelcontextprotocol")
            allow("com.fasterxml.jackson.databind")
            allow("jakarta.servlet")
            allow("org.springframework.beans.factory.annotation")
            allow("org.springframework.beans.factory.ObjectProvider")
            allow("org.springframework.boot.web.servlet")
            allow("org.springframework.context.ApplicationContext")
            allow("org.springframework.http")
            allow("org.springframework.security")
            // What a controller throws gets the answer of the advices, as on the website
            allow("org.springframework.web.method")
            allow("org.springframework.web.server")
        }

        // -- Outbound adapters: the database --
        pkg("adapters.outbound.database") {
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
        // The Google Drive and Sheets clients of the google slice, and the Gmail client of the aigentic slice
        pkg("adapters.outbound.google") {
            allow("com.google.api")
            allow("com.google.auth")
            allow("jakarta.mail.internet")
        }
        // The agents of the aigentic slice, which publish their runs to the aigentic platform
        pkg("adapters.outbound.aigentic") {
            allow("community.flock.aigentic")
            allow("kotlinx.coroutines")
            allow("kotlinx.serialization")
        }
        // The browser agent of the aigentic slice drives Chrome with Playwright, and reads what the page
        // scripts answer as JSON
        pkg("adapters.outbound.browser") {
            allow("com.microsoft.playwright")
            allow("kotlinx.serialization")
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
        // The audit slice writes the domain objects of the other slices as JSON
        pkg("adapters.outbound.json") { allow("com.fasterxml.jackson") }
        // The audit slice asks which request the application is working on, how it came in and who is logged in
        pkg("adapters.outbound.request") {
            allow("jakarta.servlet.http")
            allow("org.springframework.security.authentication")
            allow("org.springframework.security.core")
            allow("org.springframework.web.context.request")
        }
        // The audit slice needs the user service only when it adds a line: that service needs the audit slice
        pkg("adapters.outbound.user") { allow("org.springframework.beans.factory.ObjectProvider") }
        // The password slice encrypts its secrets with the JDK (AES-GCM) before they are stored
        pkg("adapters.outbound.crypto") { }

        // -- The domain: isolated, on top of the JDK and Kotlin only what is named here --
        // A domain uses only its own slice and the shared kernel, the domain model of common (paging,
        // approval, events, the working-day calendar). What it needs of another slice it asks through a
        // port of its own, such as the PersonPort of contract, which an outbound adapter in a package named
        // after the other slice implements with that slice's domain service (contract/adapters/outbound/
        // person/ContractPersonAdapter). It does not use the domain models of another slice either: it has
        // models of its own for what it gets (ContractPerson), and the adapter translates into them.
        pkg("domain.model") {
            allow("community.flock.eco.workday.application.common.domain.model")
        }
        pkg("domain.ports") {
            allow("community.flock.eco.workday.application.common.domain.model")
        }
        pkg("domain.services") {
            // It publishes its events through the port of common
            allow("community.flock.eco.workday.application.common.domain.model")
            allow("community.flock.eco.workday.application.common.domain.ports")
        }
    }
}
