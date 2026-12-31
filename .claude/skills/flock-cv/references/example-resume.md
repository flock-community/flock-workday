# Example resume

The reference for how a rewritten resume should read (see "Writing style" in `SKILL.md`): a profile
that opens with a one-line summary of the person, third person throughout, and every assignment
written as STAR paragraphs (Situation, Task, Action, Result) without bullet points. Only the
metadata lines under each assignment heading are a list; in Workday those are the experience's
fields (period, client, role, technologies), not part of the `description`.

**Everything here is fictional.** Sam, the clients, the projects and the numbers do not exist. Follow
the tone and structure, never copy a sentence or fact into a real resume, and never replace this
example with the resume of a real person: this repository is public.

## Profile

**A hands-on Senior Fullstack Engineer who replaces ageing systems while the business keeps running.**

Sam has nine years of experience as a software engineer, most of it in Kotlin and Java with Spring Boot. She is at home in backend services and event-driven systems, and builds the React frontend on top of them when the team needs it. For a bicycle retailer she designed the service that now handles returns automatically; for an energy supplier she moved a customer portal to a new frontend without taking it offline.

Colleagues ask Sam to join when a system is hard to understand. She starts by mapping what it does today, together with the people who use it, and then replaces it in small steps that can each be rolled back. She writes down the choices she makes, so the team can carry on without her.

She takes her work through to production, with automated tests, build pipelines and monitoring, and she enjoys helping less experienced engineers do the same.

## Work Experience

| Period | Job Title | Months | Client / Company |
|---|---|---|---|
| 03-2025 – current | Senior Fullstack Engineer | 10 | Example Bikes (via Flock) |
| 02-2024 – 02-2025 | Senior Fullstack Engineer | 13 | Example Energy (via Flock) |
| 11-2023 – 01-2024 | Senior Software Engineer | 3 | Flock |
| 01-2021 – 10-2023 | Backend Engineer | 34 | Example Logistics (via Example Consultancy) |
| 09-2017 – 12-2020 | Software Engineer | 40 | Example Health |

---

### Example Bikes – Returns

- **Period:** March 2025 – present
- **Client:** Example Bikes (via Flock)
- **Role:** Senior Fullstack Engineer
- **Technologies:** Kotlin, Spring Boot, Kafka, PostgreSQL, React, Kubernetes

Example Bikes sells bicycles and parts online and in its own shops. Returns were processed by hand: a warehouse employee looked up the order, checked the conditions and typed the refund into another system. Every spring, when most bicycles are sold, the backlog grew to several weeks.

Sam was asked to automate the returns process without touching the ordering system, which was too important to change during the season.

She designed a separate service in Kotlin and Spring Boot that listens to order events on Kafka and keeps its own record of what can be returned. Together with the warehouse team she worked out which returns always need a person, such as damaged electric bicycles, and built a React screen on which employees handle just those. She released the service one product group at a time, so that problems stayed small and could be reversed.

Most returns are now refunded on the day they arrive, and the seasonal backlog is gone. The team maintains the service itself and is adding the remaining product groups.

---

### Example Energy – Customer Portal

- **Period:** February 2024 – February 2025
- **Client:** Example Energy (via Flock)
- **Role:** Senior Fullstack Engineer
- **Technologies:** TypeScript, React, Java, Spring Boot, Storybook, Playwright

Customers of Example Energy use an online portal to view their consumption and change their contract. Its frontend was built with a framework that no longer received security updates, and because there were few automated tests, every release was preceded by days of manual checking.

Sam joined a team of four to move the portal to React while it stayed available to customers, and to make releasing it less of an event.

She started with the tests. With Playwright she recorded how the most used journeys behaved, which gave the team a safety net before anything was changed. She then set up a way to run old and new pages side by side, and rebuilt the contract pages in React, with shared components documented in Storybook. Where the old frontend contained business rules, she moved these to the Java backend.

The portal was migrated page by page without planned downtime, and the old framework has been removed. The manual checks before a release were replaced by a test run of under twenty minutes.

---

### Flock – Skills Overview

- **Period:** November 2023 – January 2024
- **Client:** Flock
- **Role:** Senior Software Engineer
- **Technologies:** Kotlin, Ktor, React

Between two assignments Sam worked on an internal project. Colleagues who were looking for someone with knowledge of a particular technology had to ask around, which worked less well as the group grew.

Her task was to build a first version of a skills overview within ten weeks, together with one colleague.

She built the backend in Kotlin with Ktor and a small React frontend in which colleagues maintain their own skills. After two weeks she put a simple version in use, and let the questions of colleagues decide what to build next.

The overview was delivered on time and handed over to the colleagues who maintain the internal applications.

---

### Example Logistics – Shipment Tracking

- **Period:** January 2021 – October 2023
- **Client:** Example Logistics (via Example Consultancy)
- **Role:** Backend Engineer
- **Technologies:** Java, Spring Boot, Kafka, PostgreSQL, Docker, Terraform

Example Logistics transports parcels for web shops. Its tracking information came from a nightly import, so customers often saw a status that was a day old and called the service desk to ask where their parcel was.

Sam's team had to make tracking information available within a minute of a parcel being scanned.

Sam designed how scan events flow from the depots through Kafka to the tracking database, and implemented the Java services that process them. Scans regularly arrived twice or in the wrong order, so she made the processing independent of the order of arrival and tested it with recorded events from a busy week. She also described the infrastructure in Terraform, so the test and production environments no longer differed.

Customers now see a new status shortly after each scan. The nightly import was switched off, and with it the recurring repair work in the morning.

---

### Example Health

- **Period:** September 2017 – December 2020
- **Client:** Example Health
- **Role:** Software Engineer
- **Technologies:** Java, JavaScript, SQL

Example Health develops an appointment system for physiotherapy practices. Sam started here after her studies and worked on both the Java backend and the frontend. She built the module with which patients reschedule their own appointments, which practices had been asking for because it saved them phone calls. In her last year she also guided two interns.

## Education

- **BSc Computer Science**, Example University of Applied Sciences — 2013 – 2017

## Training

- Professional Scrum Master I — 2019

## Technologies

| Technology | Level |
|---|---|
| Kotlin | ★★★★★ |
| Java | ★★★★★ |
| Spring Boot | ★★★★★ |
| Kafka | ★★★★☆ |
| PostgreSQL | ★★★★☆ |
| TypeScript | ★★★★☆ |
| React | ★★★★☆ |
| Playwright | ★★★★☆ |
| Docker | ★★★★☆ |
| Kubernetes | ★★★☆☆ |
| Terraform | ★★★☆☆ |

## Skills

- Event-driven architecture
- Legacy migration
- Test automation
- Mentoring
- Agile / Scrum

## Languages

| Language | Level |
|---|---|
| Dutch | ★★★★★ |
| English | ★★★★☆ |
