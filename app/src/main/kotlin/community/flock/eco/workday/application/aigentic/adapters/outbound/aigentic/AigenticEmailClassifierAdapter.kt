package community.flock.eco.workday.application.aigentic.adapters.outbound.aigentic

import community.flock.aigentic.core.agent.start
import community.flock.aigentic.core.agent.tool.Outcome
import community.flock.aigentic.core.dsl.agent
import community.flock.eco.workday.application.aigentic.domain.model.AgentTrace
import community.flock.eco.workday.application.aigentic.domain.model.EmailCategory
import community.flock.eco.workday.application.aigentic.domain.model.IncomingEmail
import community.flock.eco.workday.application.aigentic.domain.ports.EmailClassifierPort
import community.flock.eco.workday.application.config.properties.InboxProperties
import kotlinx.coroutines.runBlocking

class AigenticEmailClassifierAdapter(
    private val properties: InboxProperties,
    private val platformAgent: PlatformAgent,
) : EmailClassifierPort {
    private val agent by lazy { classificationAgent() }

    override fun classify(
        email: IncomingEmail,
        trace: AgentTrace,
    ): EmailCategory {
        val run = runBlocking { agent.start(email.toEmailToClassify(trace)) }.also { it.logPublished(trace) }
        return when (val outcome = run.outcome) {
            is Outcome.Finished -> checkNotNull(outcome.response) { "Classifying email ${email.messageId} gave no category" }.category
            is Outcome.Stuck -> error("Classifying email ${email.messageId} got stuck: ${outcome.reason}")
            is Outcome.Fatal -> error("Classifying email ${email.messageId} failed: ${outcome.message}")
        }
    }

    private fun classificationAgent() =
        agent<EmailToClassify, EmailClassification> {
            flockGemini(properties)
            task("Classify an email that arrived in the inbox of Flock, a software consultancy") {
                addInstruction(
                    "JOB: a client or an intermediary offers or asks about work for Flock, " +
                        "such as a request for a developer, a freelance assignment or a project inquiry, " +
                        "but not the contract for that work, which is CONTRACTS",
                )
                addInstruction(
                    "RECRUITMENT: about people joining Flock, such as a job application, a candidate " +
                        "introduced by a recruiter or a reply to a vacancy",
                )
                addInstruction(
                    "HOURS: about hours worked, such as hours that are not logged or not approved, " +
                        "hours that do not match a timesheet or an invoice, or a reminder to fill in hours",
                )
                addInstruction(
                    "CONTRACTS: about a contract, such as a contract that ends, an extension or renewal, " +
                        "a contract proposal or offer, a change to rates or terms, or a signature that is needed",
                )
                addInstruction("OTHER: everything else, such as newsletters, invoices, notifications and internal mail")
                addInstruction("The email can be in Dutch or English")
            }
            publishRuns(platformAgent)
        }
}
