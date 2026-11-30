# Ting Client Portal

**CPIT 251 – Software Engineering · Group 1 · Methodology: Waterfall**

**Team:** Maya Kalantan, Juri Maswadi, Dana Zaitooni, Joori Khalid Alghamdi, Waad Alzahrani

## About the project

Clients of a service company struggle to know their project status, upcoming milestones, deliverables and what
they must respond to, because information is scattered across messages and tools. The Ting Client Portal is a
Java prototype that shows client-safe project information in one application. It uses **fictional data** and
role-based demo users, and it does not connect to any Ting production system.

A client can view project progress, respond to assigned actions, upload a requested file, and review the latest
deliverable.

## Roles

| Role | Can do |
|------|--------|
| Viewer | View home, projects, deliverables, meetings, updates |
| Contributor | Everything a Viewer can, plus respond to assigned actions, upload files, submit client requests |
| Project Owner | Everything a Contributor can, plus approve or request changes on a deliverable |
| Demo Admin | Load demo data |

## Architecture

Client-server with a pipe-and-filter request pipeline. Each request passes through: session and identity →
authorization → validation → business logic → response assembly → error mapper → localization
(Arabic by default, English switch). The full design (use case, architecture, class and sequence diagrams)
is in the project report.

## Features and team tasks

| Task | Feature | Requirement | Owner | Status |
|------|---------|-------------|-------|--------|
| 1 | CF-01 Project Information, Status & Current Phase | FR-02 | | |
| 2 | CF-01 Deadlines & Milestones | FR-02, FR-07 | | |
| 3 | CF-02 Client Actions & Status Updates | FR-03 | | |
| 4 | CF-03 File Upload & File Validation | FR-06 | | |
| 5 | CF-04 Deliverable Review, Approval & Change Requests | FR-05 | | |

## Project structure

```
src/main/java/portal/model      data classes (User, Role, ClientAction, FileUpload, ...)
src/main/java/portal/service    business logic, validation and error types
src/main/java/portal/demo       fictional demo data
src/main/java/portal/ui         console screens
src/test/java/portal            JUnit tests
docs/                           documentation
```

## How to run

Requirements: JDK 17 and Maven.

```
mvn test                                                                        # run all tests
mvn -q compile exec:java                                                        # client actions console
mvn -q compile exec:java -Dexec.mainClass=portal.ui.FileUploadConsole           # file upload console
```

## Testing

Application-level tests cover CF-01 to CF-04 (NFR-09). Results are recorded in `docs/test-results.md`;
anything not done is marked "not run".

## Course information

CPIT 251 course project. All data in this repository is fictional.
