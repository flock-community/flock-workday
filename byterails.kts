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

    // ---- What a slice still uses of another slice, to be removed ----
    // A slice should only use what another slice exports. These are the references that still break
    // that: per package that makes them, the exact class of the other slice it uses, and after it the
    // files that use it. They go once a slice asks another slice through a port of its own, which an
    // outbound adapter implements with that slice's domain service, and an entity refers to the entity
    // of another slice by its id instead of with a JPA relation.

    // -- aggregation --
    pkg("application.aggregation.config") {
        allow("community.flock.eco.workday.application.assignment.adapters.outbound.database.AssignmentPersistenceAdapter") // AggregationConfiguration
        allow("community.flock.eco.workday.application.assignment.domain.ports.AssignmentPersistencePort") // AggregationConfiguration
        allow("community.flock.eco.workday.application.client.adapters.outbound.database.ClientPersistenceAdapter") // AggregationConfiguration
        allow("community.flock.eco.workday.application.client.domain.ports.ClientPersistencePort") // AggregationConfiguration
        allow("community.flock.eco.workday.application.contract.adapters.outbound.database.ContractPersistenceAdapter") // AggregationConfiguration
        allow("community.flock.eco.workday.application.contract.domain.ports.ContractPersistencePort") // AggregationConfiguration
        allow("community.flock.eco.workday.application.event.adapters.outbound.database.EventPersistenceAdapter") // AggregationConfiguration
        allow("community.flock.eco.workday.application.event.domain.ports.EventPersistencePort") // AggregationConfiguration
        allow("community.flock.eco.workday.application.leaveday.adapters.outbound.database.LeaveDayPersistenceAdapter") // AggregationConfiguration
        allow("community.flock.eco.workday.application.leaveday.domain.ports.LeaveDayPersistencePort") // AggregationConfiguration
        allow("community.flock.eco.workday.application.sickday.adapters.outbound.database.SickDayPersistenceAdapter") // AggregationConfiguration
        allow("community.flock.eco.workday.application.sickday.domain.ports.SickDayPersistencePort") // AggregationConfiguration
        allow("community.flock.eco.workday.application.workday.adapters.outbound.database.WorkDayPersistenceAdapter") // AggregationConfiguration
        allow("community.flock.eco.workday.application.workday.domain.ports.WorkDayPersistencePort") // AggregationConfiguration
    }
    pkg("application.aggregation.domain.model") {
        allow("community.flock.eco.workday.application.assignment.domain.model.Assignment") // AggregationData, ContractCosts, HoursBooking
        allow("community.flock.eco.workday.application.contract.domain.model.Contract") // AggregationData, ContractCosts
        allow("community.flock.eco.workday.application.contract.domain.model.ContractPeriod") // ContractCosts
        allow("community.flock.eco.workday.application.contract.domain.model.ExternalContract") // ContractCosts
        allow("community.flock.eco.workday.application.contract.domain.model.InternalContract") // ContractCosts
        allow("community.flock.eco.workday.application.contract.domain.model.ManagementContract") // ContractCosts
        allow("community.flock.eco.workday.application.contract.domain.model.ServiceContract") // ContractCosts
        allow("community.flock.eco.workday.application.event.domain.model.EventAttendance") // AggregationData
        allow("community.flock.eco.workday.application.event.domain.model.EventDay") // HoursBooking
        allow("community.flock.eco.workday.application.event.domain.model.HoursPerDayKt") // HoursBooking
        allow("community.flock.eco.workday.application.leaveday.domain.model.LeaveDay") // AggregationData, HoursBooking
        allow("community.flock.eco.workday.application.person.domain.model.Person") // AggregationData
        allow("community.flock.eco.workday.application.sickday.domain.model.SickDay") // AggregationData, HoursBooking
        allow("community.flock.eco.workday.application.workday.domain.model.WorkDay") // AggregationData, HoursBooking
    }
    pkg("application.aggregation.domain.services") {
        allow("community.flock.eco.workday.application.assignment.domain.model.Assignment") // AggregationService
        allow("community.flock.eco.workday.application.assignment.domain.ports.AssignmentPersistencePort") // AggregationDataService
        allow("community.flock.eco.workday.application.client.domain.model.Client") // AggregationService
        allow("community.flock.eco.workday.application.client.domain.ports.ClientPersistencePort") // AggregationService
        allow("community.flock.eco.workday.application.contract.domain.model.Contract") // AggregationService
        allow("community.flock.eco.workday.application.contract.domain.model.ContractPeriod") // AggregationService
        allow("community.flock.eco.workday.application.contract.domain.model.ContractPeriodKt") // AggregationService
        allow("community.flock.eco.workday.application.contract.domain.model.ContractType") // AggregationService
        allow("community.flock.eco.workday.application.contract.domain.model.ExternalContract") // AggregationService
        allow("community.flock.eco.workday.application.contract.domain.model.InternalContract") // AggregationService
        allow("community.flock.eco.workday.application.contract.domain.model.ManagementContract") // AggregationService
        allow("community.flock.eco.workday.application.contract.domain.model.ServiceContract") // AggregationService
        allow("community.flock.eco.workday.application.contract.domain.ports.ContractPersistencePort") // AggregationDataService
        allow("community.flock.eco.workday.application.event.domain.model.BudgetCategory") // AggregationService
        allow("community.flock.eco.workday.application.event.domain.model.EventAttendance") // AggregationService
        allow("community.flock.eco.workday.application.event.domain.model.EventDay") // AggregationService
        allow("community.flock.eco.workday.application.event.domain.model.HackDayAbsence") // AggregationService
        allow("community.flock.eco.workday.application.event.domain.model.HackDayAbsenceKt") // AggregationService
        allow("community.flock.eco.workday.application.event.domain.ports.EventPersistencePort") // AggregationDataService
        allow("community.flock.eco.workday.application.event.domain.services.HackDayAbsenceService") // AggregationService
        allow("community.flock.eco.workday.application.leaveday.domain.model.LeaveDay") // AggregationService
        allow("community.flock.eco.workday.application.leaveday.domain.model.LeaveDayType") // AggregationService
        allow("community.flock.eco.workday.application.leaveday.domain.ports.LeaveDayPersistencePort") // AggregationDataService, AggregationService
        allow("community.flock.eco.workday.application.person.domain.model.Person") // AggregationService
        allow("community.flock.eco.workday.application.sickday.domain.model.SickDay") // AggregationService
        allow("community.flock.eco.workday.application.sickday.domain.ports.SickDayPersistencePort") // AggregationDataService, AggregationService
        allow("community.flock.eco.workday.application.workday.domain.model.WorkDay") // AggregationService
        allow("community.flock.eco.workday.application.workday.domain.ports.WorkDayPersistencePort") // AggregationDataService, AggregationService
    }

    // -- assignment --
    pkg("application.assignment.config") {
        allow("community.flock.eco.workday.application.client.adapters.outbound.database.ClientPersistenceAdapter") // AssignmentConfiguration
        allow("community.flock.eco.workday.application.client.domain.ports.ClientPersistencePort") // AssignmentConfiguration
        allow("community.flock.eco.workday.application.person.adapters.outbound.database.PersonPersistenceAdapter") // AssignmentConfiguration
        allow("community.flock.eco.workday.application.person.domain.ports.PersonPersistencePort") // AssignmentConfiguration
        allow("community.flock.eco.workday.application.project.adapters.outbound.database.ProjectPersistenceAdapter") // AssignmentConfiguration
        allow("community.flock.eco.workday.application.project.domain.ports.ProjectPersistencePort") // AssignmentConfiguration
    }
    pkg("application.assignment.adapters.inbound.mappers") {
        allow("community.flock.eco.workday.application.client.adapters.inbound.mappers.ClientApiMapperKt") // AssignmentApiMapper
        allow("community.flock.eco.workday.application.project.adapters.inbound.mappers.ProjectApiMapperKt") // AssignmentApiMapper
    }
    pkg("application.assignment.adapters.outbound.database") {
        allow("community.flock.eco.workday.application.client.adapters.outbound.database.model.Client") // AssignmentPersistenceAdapter
        allow("community.flock.eco.workday.application.person.adapters.outbound.database.model.Person") // AssignmentPersistenceAdapter
        allow("community.flock.eco.workday.application.project.adapters.outbound.database.model.Project") // AssignmentPersistenceAdapter
    }
    pkg("application.assignment.adapters.outbound.database.mappers") {
        allow("community.flock.eco.workday.application.client.adapters.outbound.database.mappers.ClientEntityMapperKt") // AssignmentEntityMapper
        allow("community.flock.eco.workday.application.client.adapters.outbound.database.model.Client") // AssignmentEntityMapper
        allow("community.flock.eco.workday.application.person.adapters.outbound.database.mappers.PersonEntityMapperKt") // AssignmentEntityMapper
        allow("community.flock.eco.workday.application.person.adapters.outbound.database.model.Person") // AssignmentEntityMapper
        allow("community.flock.eco.workday.application.project.adapters.outbound.database.mappers.ProjectEntityMapperKt") // AssignmentEntityMapper
        allow("community.flock.eco.workday.application.project.adapters.outbound.database.model.Project") // AssignmentEntityMapper
    }
    pkg("application.assignment.adapters.outbound.database.model") {
        allow("community.flock.eco.workday.application.client.adapters.outbound.database.model.Client") // Assignment
        allow("community.flock.eco.workday.application.person.adapters.outbound.database.model.Person") // Assignment
        allow("community.flock.eco.workday.application.project.adapters.outbound.database.model.Project") // Assignment
    }
    pkg("application.assignment.domain.model") {
        allow("community.flock.eco.workday.application.client.domain.model.Client") // Assignment
        allow("community.flock.eco.workday.application.person.domain.model.Person") // Assignment
        allow("community.flock.eco.workday.application.project.domain.model.Project") // Assignment
    }
    pkg("application.assignment.domain.services") {
        allow("community.flock.eco.workday.application.client.domain.model.Client") // AssignmentService
        allow("community.flock.eco.workday.application.client.domain.ports.ClientPersistencePort") // AssignmentService
        allow("community.flock.eco.workday.application.person.domain.model.Person") // AssignmentService
        allow("community.flock.eco.workday.application.person.domain.ports.PersonPersistencePort") // AssignmentService
        allow("community.flock.eco.workday.application.project.domain.model.Project") // AssignmentService
        allow("community.flock.eco.workday.application.project.domain.ports.ProjectPersistencePort") // AssignmentService
    }

    // -- budget --
    pkg("application.budget.config") {
        allow("community.flock.eco.workday.application.contract.adapters.outbound.database.ContractPersistenceAdapter") // BudgetConfiguration
        allow("community.flock.eco.workday.application.contract.domain.ports.ContractPersistencePort") // BudgetConfiguration
        allow("community.flock.eco.workday.application.event.adapters.outbound.database.EventPersistenceAdapter") // BudgetConfiguration
        allow("community.flock.eco.workday.application.event.domain.ports.EventPersistencePort") // BudgetConfiguration
    }
    pkg("application.budget.domain.model") {
        allow("community.flock.eco.workday.application.event.domain.model.BudgetCategory") // PersonBudgetSummary
        allow("community.flock.eco.workday.application.event.domain.model.HackDayAbsenceReason") // PersonBudgetSummary
    }
    pkg("application.budget.domain.services") {
        allow("community.flock.eco.workday.application.contract.domain.model.ContractPeriod") // BudgetSummaryService
        allow("community.flock.eco.workday.application.contract.domain.model.ContractPeriodKt") // BudgetSummaryService
        allow("community.flock.eco.workday.application.contract.domain.model.InternalContract") // BudgetSummaryService
        allow("community.flock.eco.workday.application.contract.domain.ports.ContractPersistencePort") // BudgetSummaryService
        allow("community.flock.eco.workday.application.event.domain.model.BudgetCategory") // BudgetSummaryService
        allow("community.flock.eco.workday.application.event.domain.model.Event") // BudgetSummaryService
        allow("community.flock.eco.workday.application.event.domain.model.EventDay") // BudgetSummaryService
        allow("community.flock.eco.workday.application.event.domain.model.HackDayAbsence") // BudgetSummaryService
        allow("community.flock.eco.workday.application.event.domain.model.HackDayAbsenceKt") // BudgetSummaryService
        allow("community.flock.eco.workday.application.event.domain.model.HackDayAbsenceReason") // BudgetSummaryService
        allow("community.flock.eco.workday.application.event.domain.ports.EventPersistencePort") // BudgetSummaryService
        allow("community.flock.eco.workday.application.event.domain.services.HackDayAbsenceService") // BudgetSummaryService
        allow("community.flock.eco.workday.application.person.domain.model.Person") // BudgetSummaryService
    }

    // -- calendar --
    pkg("application.calendar.config") {
        allow("community.flock.eco.workday.application.leaveday.adapters.outbound.database.LeaveDayPersistenceAdapter") // CalendarConfiguration
        allow("community.flock.eco.workday.application.leaveday.domain.ports.LeaveDayPersistencePort") // CalendarConfiguration
    }
    pkg("application.calendar.domain.model") {
        allow("community.flock.eco.workday.application.leaveday.domain.model.LeaveDay") // Calendar
        allow("community.flock.eco.workday.application.person.domain.model.Person") // Calendar
    }
    pkg("application.calendar.domain.services") {
        allow("community.flock.eco.workday.application.leaveday.domain.model.LeaveDayType") // CalendarService
        allow("community.flock.eco.workday.application.leaveday.domain.ports.LeaveDayPersistencePort") // CalendarService
    }

    // -- contract --
    pkg("application.contract.config") {
        allow("community.flock.eco.workday.application.person.adapters.outbound.database.PersonPersistenceAdapter") // ContractConfiguration
        allow("community.flock.eco.workday.application.person.domain.ports.PersonPersistencePort") // ContractConfiguration
    }
    pkg("application.contract.adapters.outbound.database") {
        allow("community.flock.eco.workday.application.person.adapters.outbound.database.model.Person") // ContractPersistenceAdapter
    }
    pkg("application.contract.adapters.outbound.database.mappers") {
        allow("community.flock.eco.workday.application.person.adapters.outbound.database.mappers.PersonEntityMapperKt") // ContractEntityMapper
        allow("community.flock.eco.workday.application.person.adapters.outbound.database.model.Person") // ContractEntityMapper
    }
    pkg("application.contract.adapters.outbound.database.model") {
        allow("community.flock.eco.workday.application.person.adapters.outbound.database.model.Person") // Contract, ContractExternal, ContractInternal, ContractManagement, ContractService
    }
    pkg("application.contract.domain.model") {
        allow("community.flock.eco.workday.application.person.domain.model.Person") // Contract
    }
    pkg("application.contract.domain.services") {
        allow("community.flock.eco.workday.application.person.domain.model.Person") // ContractService
        allow("community.flock.eco.workday.application.person.domain.ports.PersonPersistencePort") // ContractService
    }

    // -- cv --
    pkg("application.cv.config") {
        allow("community.flock.eco.workday.application.logo.adapters.outbound.database.LogoPersistenceAdapter") // CvConfiguration
        allow("community.flock.eco.workday.application.logo.domain.ports.LogoPersistencePort") // CvConfiguration
        allow("community.flock.eco.workday.application.person.adapters.outbound.database.PersonPersistenceAdapter") // CvConfiguration
        allow("community.flock.eco.workday.application.person.domain.ports.PersonPersistencePort") // CvConfiguration
    }
    pkg("application.cv.adapters.outbound.database") {
        allow("community.flock.eco.workday.application.person.adapters.outbound.database.model.Person") // CvPersistenceAdapter
    }
    pkg("application.cv.adapters.outbound.database.mappers") {
        allow("community.flock.eco.workday.application.person.adapters.outbound.database.mappers.PersonEntityMapperKt") // CvEntityMapper
        allow("community.flock.eco.workday.application.person.adapters.outbound.database.model.Person") // CvEntityMapper
    }
    pkg("application.cv.adapters.outbound.database.model") {
        allow("community.flock.eco.workday.application.person.adapters.outbound.database.model.Person") // Cv
    }
    pkg("application.cv.domain.model") {
        allow("community.flock.eco.workday.application.person.domain.model.Person") // Cv, CvDocumentContent, CvValidationException
    }
    pkg("application.cv.domain.services") {
        allow("community.flock.eco.workday.application.logo.domain.model.Logo") // CvDocumentService
        allow("community.flock.eco.workday.application.logo.domain.ports.LogoPersistencePort") // CvDocumentService, CvService
        allow("community.flock.eco.workday.application.person.domain.model.Person") // CvDocumentService, CvService
        allow("community.flock.eco.workday.application.person.domain.model.PersonPhoto") // CvDocumentService
        allow("community.flock.eco.workday.application.person.domain.ports.PersonPersistencePort") // CvDocumentService, CvService
    }

    // -- email --
    pkg("application.email.config") {
        allow("community.flock.eco.workday.application.person.adapters.outbound.database.PersonPersistenceAdapter") // EmailConfiguration
        allow("community.flock.eco.workday.application.person.domain.ports.PersonPersistencePort") // EmailConfiguration
    }
    pkg("application.email.domain.services") {
        allow("community.flock.eco.workday.application.person.domain.model.Person") // WorkDayReminderService
        allow("community.flock.eco.workday.application.person.domain.ports.PersonPersistencePort") // WorkDayReminderService
    }

    // -- event --
    pkg("application.event.config") {
        allow("community.flock.eco.workday.application.contract.adapters.outbound.database.ContractPersistenceAdapter") // EventConfiguration
        allow("community.flock.eco.workday.application.contract.domain.ports.ContractPersistencePort") // EventConfiguration
        allow("community.flock.eco.workday.application.leaveday.adapters.outbound.database.LeaveDayPersistenceAdapter") // EventConfiguration
        allow("community.flock.eco.workday.application.leaveday.domain.ports.LeaveDayPersistencePort") // EventConfiguration
        allow("community.flock.eco.workday.application.person.adapters.outbound.database.PersonPersistenceAdapter") // EventConfiguration
        allow("community.flock.eco.workday.application.person.domain.ports.PersonPersistencePort") // EventConfiguration
        allow("community.flock.eco.workday.application.sickday.adapters.outbound.database.SickDayPersistenceAdapter") // EventConfiguration
        allow("community.flock.eco.workday.application.sickday.domain.ports.SickDayPersistencePort") // EventConfiguration
    }
    pkg("application.event.adapters.outbound.database") {
        allow("community.flock.eco.workday.application.person.adapters.outbound.database.model.Person") // EventPersistenceAdapter, EventRatingPersistenceAdapter
    }
    pkg("application.event.adapters.outbound.database.mappers") {
        allow("community.flock.eco.workday.application.person.adapters.outbound.database.mappers.PersonEntityMapperKt") // EventEntityMapper
        allow("community.flock.eco.workday.application.person.adapters.outbound.database.model.Person") // EventEntityMapper
    }
    pkg("application.event.adapters.outbound.database.model") {
        allow("community.flock.eco.workday.application.person.adapters.outbound.database.model.Person") // Event, EventDay, EventRating
    }
    pkg("application.event.domain.model") {
        allow("community.flock.eco.workday.application.person.domain.model.Person") // Event, EventDay, EventRating
        allow("community.flock.eco.workday.application.person.domain.model.PersonName") // PeriodicReviewDue
    }
    pkg("application.event.domain.services") {
        allow("community.flock.eco.workday.application.contract.domain.model.InternalContract") // HackDayAbsenceService
        allow("community.flock.eco.workday.application.contract.domain.ports.ContractPersistencePort") // HackDayAbsenceService
        allow("community.flock.eco.workday.application.leaveday.domain.model.LeaveDay") // HackDayAbsenceService
        allow("community.flock.eco.workday.application.leaveday.domain.model.LeaveDayType") // HackDayAbsenceService
        allow("community.flock.eco.workday.application.leaveday.domain.ports.LeaveDayPersistencePort") // HackDayAbsenceService
        allow("community.flock.eco.workday.application.person.domain.model.Person") // EventRatingService, EventService, HackDayAbsenceService
        allow("community.flock.eco.workday.application.person.domain.model.PersonName") // PeriodicReviewService
        allow("community.flock.eco.workday.application.person.domain.ports.PersonPersistencePort") // EventRatingService, EventService, PeriodicReviewService
        allow("community.flock.eco.workday.application.sickday.domain.model.SickDay") // HackDayAbsenceService
        allow("community.flock.eco.workday.application.sickday.domain.ports.SickDayPersistencePort") // HackDayAbsenceService
    }

    // -- expense --
    pkg("application.expense.adapters.outbound.database") {
        allow("community.flock.eco.workday.application.person.adapters.outbound.database.model.Person") // CostExpensePersistenceAdapter, TravelExpensePersistenceAdapter
    }
    pkg("application.expense.adapters.outbound.database.mappers") {
        allow("community.flock.eco.workday.application.document.adapters.outbound.database.mappers.DocumentEntityMapperKt") // ExpenseEntityMapper
        allow("community.flock.eco.workday.application.document.adapters.outbound.database.model.Document") // ExpenseEntityMapper
        allow("community.flock.eco.workday.application.person.adapters.outbound.database.mappers.PersonEntityMapperKt") // ExpenseEntityMapper
        allow("community.flock.eco.workday.application.person.adapters.outbound.database.model.Person") // ExpenseEntityMapper
    }
    pkg("application.expense.adapters.outbound.database.model") {
        allow("community.flock.eco.workday.application.document.adapters.outbound.database.model.Document") // CostExpense
        allow("community.flock.eco.workday.application.person.adapters.outbound.database.model.Person") // CostExpense, Expense, TravelExpense
    }
    pkg("application.expense.domain.model") {
        allow("community.flock.eco.workday.application.person.domain.model.Person") // CostExpense, Expense, TravelExpense
    }

    // -- google --
    pkg("application.google.config") {
        allow("community.flock.eco.workday.application.user.adapters.outbound.database.UserPersistenceAdapter") // GoogleConfiguration
        allow("community.flock.eco.workday.application.user.domain.ports.UserPersistencePort") // GoogleConfiguration
    }
    pkg("application.google.domain.model") {
        allow("community.flock.eco.workday.application.workday.domain.model.WorkDay") // WorkWeek
    }
    pkg("application.google.domain.services") {
        allow("community.flock.eco.workday.application.assignment.domain.model.Assignment") // WorkDayExportService
        allow("community.flock.eco.workday.application.client.domain.model.Client") // WorkDayExportService
        allow("community.flock.eco.workday.application.person.domain.model.Person") // WorkDayExportService
        allow("community.flock.eco.workday.application.user.domain.model.User") // WorkDayExportService
        allow("community.flock.eco.workday.application.user.domain.ports.UserPersistencePort") // WorkDayExportService
        allow("community.flock.eco.workday.application.workday.domain.model.WorkDay") // WorkDayExportService
    }

    // -- laptop --
    pkg("application.laptop.config") {
        allow("community.flock.eco.workday.application.person.adapters.outbound.database.PersonPersistenceAdapter") // LaptopConfiguration
        allow("community.flock.eco.workday.application.person.domain.ports.PersonPersistencePort") // LaptopConfiguration
    }
    pkg("application.laptop.adapters.outbound.database") {
        allow("community.flock.eco.workday.application.person.adapters.outbound.database.model.Person") // LaptopPersistenceAdapter
    }
    pkg("application.laptop.adapters.outbound.database.mappers") {
        allow("community.flock.eco.workday.application.person.adapters.outbound.database.mappers.PersonEntityMapperKt") // LaptopEntityMapper
        allow("community.flock.eco.workday.application.person.adapters.outbound.database.model.Person") // LaptopEntityMapper
    }
    pkg("application.laptop.adapters.outbound.database.model") {
        allow("community.flock.eco.workday.application.person.adapters.outbound.database.model.Person") // Laptop
    }
    pkg("application.laptop.domain.model") {
        allow("community.flock.eco.workday.application.person.domain.model.Person") // Laptop
    }
    pkg("application.laptop.domain.services") {
        allow("community.flock.eco.workday.application.person.domain.model.Person") // LaptopService
        allow("community.flock.eco.workday.application.person.domain.ports.PersonPersistencePort") // LaptopService
    }

    // -- leaveday --
    pkg("application.leaveday.config") {
        allow("community.flock.eco.workday.application.person.adapters.outbound.database.PersonPersistenceAdapter") // LeaveDayConfiguration
        allow("community.flock.eco.workday.application.person.domain.ports.PersonPersistencePort") // LeaveDayConfiguration
    }
    pkg("application.leaveday.adapters.outbound.database") {
        allow("community.flock.eco.workday.application.person.adapters.outbound.database.model.Person") // LeaveDayPersistenceAdapter
    }
    pkg("application.leaveday.adapters.outbound.database.mappers") {
        allow("community.flock.eco.workday.application.person.adapters.outbound.database.mappers.PersonEntityMapperKt") // LeaveDayEntityMapper
        allow("community.flock.eco.workday.application.person.adapters.outbound.database.model.Person") // LeaveDayEntityMapper
    }
    pkg("application.leaveday.adapters.outbound.database.model") {
        allow("community.flock.eco.workday.application.person.adapters.outbound.database.model.Person") // LeaveDay
    }
    pkg("application.leaveday.domain.model") {
        allow("community.flock.eco.workday.application.person.domain.model.Person") // LeaveDay
    }
    pkg("application.leaveday.domain.services") {
        allow("community.flock.eco.workday.application.person.domain.model.Person") // LeaveDayService
        allow("community.flock.eco.workday.application.person.domain.ports.PersonPersistencePort") // LeaveDayService
    }

    // -- person --
    pkg("application.person.config") {
        allow("community.flock.eco.workday.application.contract.adapters.outbound.database.ContractPersistenceAdapter") // PersonConfiguration
        allow("community.flock.eco.workday.application.contract.domain.ports.ContractPersistencePort") // PersonConfiguration
        allow("community.flock.eco.workday.application.event.adapters.outbound.database.EventPersistenceAdapter") // PersonConfiguration
        allow("community.flock.eco.workday.application.event.domain.ports.EventPersistencePort") // PersonConfiguration
        allow("community.flock.eco.workday.application.leaveday.adapters.outbound.database.LeaveDayPersistenceAdapter") // PersonConfiguration
        allow("community.flock.eco.workday.application.leaveday.domain.ports.LeaveDayPersistencePort") // PersonConfiguration
        allow("community.flock.eco.workday.application.sickday.adapters.outbound.database.SickDayPersistenceAdapter") // PersonConfiguration
        allow("community.flock.eco.workday.application.sickday.domain.ports.SickDayPersistencePort") // PersonConfiguration
        allow("community.flock.eco.workday.application.user.adapters.outbound.database.UserPersistenceAdapter") // PersonConfiguration
        allow("community.flock.eco.workday.application.user.domain.ports.UserPersistencePort") // PersonConfiguration
        allow("community.flock.eco.workday.application.workday.adapters.outbound.database.WorkDayPersistenceAdapter") // PersonConfiguration
        allow("community.flock.eco.workday.application.workday.domain.ports.WorkDayPersistencePort") // PersonConfiguration
    }
    pkg("application.person.adapters.outbound.database") {
        allow("community.flock.eco.workday.application.user.adapters.outbound.database.model.User") // PersonPersistenceAdapter
    }
    pkg("application.person.adapters.outbound.database.mappers") {
        allow("community.flock.eco.workday.application.user.adapters.outbound.database.mappers.UserEntityMapperKt") // PersonEntityMapper
        allow("community.flock.eco.workday.application.user.adapters.outbound.database.model.User") // PersonEntityMapper
    }
    pkg("application.person.adapters.outbound.database.model") {
        allow("community.flock.eco.workday.application.user.adapters.outbound.database.model.User") // Person
    }
    pkg("application.person.domain.model") {
        allow("community.flock.eco.workday.application.contract.domain.model.ContractType") // PersonReport
        allow("community.flock.eco.workday.application.user.domain.model.User") // Person
    }
    pkg("application.person.domain.services") {
        allow("community.flock.eco.workday.application.assignment.domain.model.Assignment") // PersonReportService
        allow("community.flock.eco.workday.application.contract.domain.model.Contract") // PersonReportService
        allow("community.flock.eco.workday.application.contract.domain.model.ContractPeriodKt") // PersonReportService
        allow("community.flock.eco.workday.application.contract.domain.model.ContractType") // PersonReportService
        allow("community.flock.eco.workday.application.contract.domain.model.ExternalContract") // PersonReportService
        allow("community.flock.eco.workday.application.contract.domain.model.InternalContract") // PersonReportService
        allow("community.flock.eco.workday.application.contract.domain.model.ManagementContract") // PersonReportService
        allow("community.flock.eco.workday.application.contract.domain.model.ServiceContract") // PersonReportService
        allow("community.flock.eco.workday.application.contract.domain.ports.ContractPersistencePort") // PersonReportService
        allow("community.flock.eco.workday.application.event.domain.model.EventAttendance") // PersonReportService
        allow("community.flock.eco.workday.application.event.domain.model.EventDay") // PersonReportService
        allow("community.flock.eco.workday.application.event.domain.ports.EventPersistencePort") // PersonReportService
        allow("community.flock.eco.workday.application.leaveday.domain.model.LeaveDay") // PersonReportService
        allow("community.flock.eco.workday.application.leaveday.domain.model.LeaveDayType") // PersonReportService
        allow("community.flock.eco.workday.application.leaveday.domain.ports.LeaveDayPersistencePort") // PersonReportService
        allow("community.flock.eco.workday.application.sickday.domain.model.SickDay") // PersonReportService
        allow("community.flock.eco.workday.application.sickday.domain.ports.SickDayPersistencePort") // PersonReportService
        allow("community.flock.eco.workday.application.user.domain.model.User") // PersonService
        allow("community.flock.eco.workday.application.user.domain.ports.UserPersistencePort") // PersonService
        allow("community.flock.eco.workday.application.workday.domain.model.WorkDay") // PersonReportService
        allow("community.flock.eco.workday.application.workday.domain.ports.WorkDayPersistencePort") // PersonReportService
    }

    // -- sickday --
    pkg("application.sickday.config") {
        allow("community.flock.eco.workday.application.person.adapters.outbound.database.PersonPersistenceAdapter") // SickDayConfiguration
        allow("community.flock.eco.workday.application.person.domain.ports.PersonPersistencePort") // SickDayConfiguration
    }
    pkg("application.sickday.adapters.outbound.database") {
        allow("community.flock.eco.workday.application.person.adapters.outbound.database.model.Person") // SickDayPersistenceAdapter
    }
    pkg("application.sickday.adapters.outbound.database.mappers") {
        allow("community.flock.eco.workday.application.person.adapters.outbound.database.mappers.PersonEntityMapperKt") // SickDayEntityMapper
        allow("community.flock.eco.workday.application.person.adapters.outbound.database.model.Person") // SickDayEntityMapper
    }
    pkg("application.sickday.adapters.outbound.database.model") {
        allow("community.flock.eco.workday.application.person.adapters.outbound.database.model.Person") // SickDay
    }
    pkg("application.sickday.domain.model") {
        allow("community.flock.eco.workday.application.person.domain.model.Person") // SickDay
    }
    pkg("application.sickday.domain.services") {
        allow("community.flock.eco.workday.application.person.domain.model.Person") // SickDayService
        allow("community.flock.eco.workday.application.person.domain.ports.PersonPersistencePort") // SickDayService
    }

    // -- todo --
    pkg("application.todo.config") {
        allow("community.flock.eco.workday.application.expense.adapters.outbound.database.ExpensePersistenceAdapter") // TodoConfiguration
        allow("community.flock.eco.workday.application.expense.domain.ports.ExpensePersistencePort") // TodoConfiguration
        allow("community.flock.eco.workday.application.leaveday.adapters.outbound.database.LeaveDayPersistenceAdapter") // TodoConfiguration
        allow("community.flock.eco.workday.application.leaveday.domain.ports.LeaveDayPersistencePort") // TodoConfiguration
        allow("community.flock.eco.workday.application.sickday.adapters.outbound.database.SickDayPersistenceAdapter") // TodoConfiguration
        allow("community.flock.eco.workday.application.sickday.domain.ports.SickDayPersistencePort") // TodoConfiguration
        allow("community.flock.eco.workday.application.workday.adapters.outbound.database.WorkDayPersistenceAdapter") // TodoConfiguration
        allow("community.flock.eco.workday.application.workday.domain.ports.WorkDayPersistencePort") // TodoConfiguration
    }
    pkg("application.todo.domain.services") {
        allow("community.flock.eco.workday.application.assignment.domain.model.Assignment") // TodoService
        allow("community.flock.eco.workday.application.expense.domain.model.CostExpense") // TodoService
        allow("community.flock.eco.workday.application.expense.domain.model.Expense") // TodoService
        allow("community.flock.eco.workday.application.expense.domain.model.TravelExpense") // TodoService
        allow("community.flock.eco.workday.application.expense.domain.ports.ExpensePersistencePort") // TodoService
        allow("community.flock.eco.workday.application.leaveday.domain.model.LeaveDay") // TodoService
        allow("community.flock.eco.workday.application.leaveday.domain.model.LeaveDayType") // TodoService
        allow("community.flock.eco.workday.application.leaveday.domain.ports.LeaveDayPersistencePort") // TodoService
        allow("community.flock.eco.workday.application.person.domain.model.Person") // TodoService
        allow("community.flock.eco.workday.application.sickday.domain.model.SickDay") // TodoService
        allow("community.flock.eco.workday.application.sickday.domain.ports.SickDayPersistencePort") // TodoService
        allow("community.flock.eco.workday.application.workday.domain.model.WorkDay") // TodoService
        allow("community.flock.eco.workday.application.workday.domain.ports.WorkDayPersistencePort") // TodoService
    }

    // -- workday --
    pkg("application.workday.config") {
        allow("community.flock.eco.workday.application.assignment.adapters.outbound.database.AssignmentPersistenceAdapter") // WorkDayConfiguration
        allow("community.flock.eco.workday.application.assignment.domain.ports.AssignmentPersistencePort") // WorkDayConfiguration
    }
    pkg("application.workday.adapters.inbound.mappers") {
        allow("community.flock.eco.workday.application.assignment.adapters.inbound.mappers.AssignmentApiMapperKt") // WorkDayApiMapper
    }
    pkg("application.workday.adapters.outbound.database") {
        allow("community.flock.eco.workday.application.assignment.adapters.outbound.database.model.Assignment") // WorkDayPersistenceAdapter, WorkDayRepository
    }
    pkg("application.workday.adapters.outbound.database.mappers") {
        allow("community.flock.eco.workday.application.assignment.adapters.outbound.database.mappers.AssignmentEntityMapperKt") // WorkDayEntityMapper
        allow("community.flock.eco.workday.application.assignment.adapters.outbound.database.model.Assignment") // WorkDayEntityMapper
    }
    pkg("application.workday.adapters.outbound.database.model") {
        allow("community.flock.eco.workday.application.assignment.adapters.outbound.database.model.Assignment") // WorkDay
    }
    pkg("application.workday.domain.model") {
        allow("community.flock.eco.workday.application.assignment.domain.model.Assignment") // WorkDay
    }
    pkg("application.workday.domain.services") {
        allow("community.flock.eco.workday.application.assignment.domain.model.Assignment") // WorkDayService
        allow("community.flock.eco.workday.application.assignment.domain.ports.AssignmentPersistencePort") // WorkDayService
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
            allow("jakarta.servlet")
            allow("org.springframework.security")
            allow("org.springframework.web.filter")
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
        // A domain uses only its own slice and the shared kernel, the domain model of common (paging,
        // approval, events, the working-day calendar). What it needs of another slice it asks through a
        // port of its own, which an outbound adapter implements with that slice's domain service. What a
        // domain still uses of another slice is listed per package above, to be removed.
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
