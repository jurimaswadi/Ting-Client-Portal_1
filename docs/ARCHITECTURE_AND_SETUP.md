# Architecture & setup (Ting Client Portal, CPIT 251 Group 1)

Repository: https://github.com/jurimaswadi/Ting-Client-Portal_1

## 1. The architecture in one minute

**Style: client-server with a pipe-and-filter request pipeline.**
Every user action is a *request* that flows through the same filters, in the same order:

```
Portal UI  --request-->  1 Session & identity
                         2 Authorization & permission
                         3 Validation
                         4 Business logic  <--> Service modules <--> Data repository (demo data)
                         5 Response assembly
                         6 Error mapper
                         7 Localization (Arabic default, English switch)
                         --localized response-->  Portal UI
```
Session store (step 1) keeps the current user. Data repository holds fictional demo data only.

Why it matters for coding: **each check lives in one place and runs in this order.**
A failure at any step stops the request and goes to step 6 (ErrorMapper) then 7 (Localization).
That is why every task throws an exception with a `messageKey` and never builds a message itself.

## 2. Class diagram -> code (package map)

| Class diagram | Java file (package) | Status |
|---|---|---|
| PortalController | `portal.controller.PortalController` | shared core - TO DO |
| ClientSession | `portal.service.ClientSession` | shared core - TO DO |
| DataRepository | `portal.repository.DataRepository` | shared core - TO DO |
| ErrorMapper | `portal.service.ErrorMapper` | shared core - TO DO |
| LocalizationService | `portal.service.LocalizationService` | shared core - TO DO |
| User, Role | `portal.model.User`, `Role` | **stub exists**, real one to push |
| Project | `portal.model.Project` | shared core - TO DO |
| Update, Meeting | `portal.model.Update`, `Meeting` | CF-01 / meetings owner |
| ClientAction | `portal.model.ClientAction` + `ClientActionService` | **done (CF-02)** |
| FileUpload | `portal.model.FileUpload` + `FileUploadService`, `FileValidator` | **done (CF-03)** |
| Deliverable | `portal.model.Deliverable` | CF-04 owner |
| ClientRequest | `portal.model.ClientRequest` | CF-04 / request owner |

Relationships to remember (from the diagram):
- ClientSession -> 1 current User. PortalController uses ClientSession, DataRepository, ErrorMapper, LocalizationService.
- DataRepository aggregates Users and Projects. Project is assigned to Users (`canAccessProject`).
- Project owns ClientAction, Deliverable, Meeting, Update, ClientRequest.
- **FileUpload belongs to 0..1 ClientAction and 0..1 ClientRequest**: those two classes get a field
  `private FileUpload attachment;` (CF-02 and CF-04 owners add it; CF-03 does not touch their files).

Small, accepted differences from the diagram (explain them in the report): `role` is an enum `Role`
instead of a String; state is an enum `ActionState`; the user-project link is stored as `projectIds`
inside `User`. Behaviour is identical.

## 3. The shared core everyone needs (ONE person pushes this first)

Without these nobody can compile their own task. Agree on this contract **before** coding:

```java
enum Role { VIEWER, CONTRIBUTOR, PROJECT_OWNER }               // + Demo Admin if needed
class User {  getUserId() getName() getRole() getOrganizationName()
              hasPermission(String action)  canAccessProject(String projectId)
              static final String RESPOND_ACTION, UPLOAD_FILE, SUBMIT_REQUEST, REVIEW_DELIVERABLE }
class Project { getProjectId() getName() getService() getState() getCurrentStage()
                getTargetDate() getClientSafeSummary() getTimeline() getLatestUpdate() }
class ClientSession { selectDemoUser(User) clearSession() checkExpiry() getCurrentUser() }
class DataRepository { fetchDemoUsers() getRoleAndPermissions(userId) getPendingActions(userId)
                       getNextMeeting(userId) getLatestPublishedUpdate(userId) }
class ErrorMapper { String map(String messageKey, String locale) }
class LocalizationService { String translate(String key)  boolean isRtl() }   // Arabic default
class PortalController { getHomeSummary() getProjectsForUser(user) handleUnauthorizedAccess(id)
                         switchLanguage(code) loadState(region) }
```
Rule used by every task: **services throw an exception that carries a `messageKey`**
(`ActionError`, `FileError`, ...). `ErrorMapper.map(e.getError().getMessageKey(), locale)` turns it into
the Arabic/English text (NFR-03, NFR-08). Nobody hard-codes user-visible text.

## 4. What the CF-03 owner (File Upload & File Validation, FR-06) sets up

Files already written for you in this project:
```
src/main/java/portal/model/FileUpload.java        <- the class from the diagram
src/main/java/portal/service/FileValidator.java   <- rules: PDF PNG JPEG DOCX XLSX, 1 byte - 10 MB, name clean, content check
src/main/java/portal/service/FileUploadService.java  <- select() then submit(), permission + project access
src/main/java/portal/service/FileError.java, FileException.java   <- distinct, non-leaking errors (NFR-08)
src/main/java/portal/ui/FileUploadConsole.java    <- try it without a UI
src/test/java/portal/service/FileUploadServiceTest.java   <- 16 tests for CF-03 (NFR-09)
```
How it follows the pipeline: `requireUploader` + project check = **step 2 authorization**;
`FileUpload.validate()` = **step 3 validation**; `markSubmitted` + storing = **step 4 business logic**;
`FileError.messageKey` = input to **step 6 error mapper**.

Your remaining work:
1. Add Arabic + English text for every `FileError` key (`error.file.*`) in the localization files once the core owner pushes them.
2. When CF-02 / CF-04 owners add `attachment`, write one integration test: respond to an action with a file.
3. Build the real upload screen (select -> shows name, type, size -> Remove / Reselect -> Submit), keyboard-operable with
   a label and a field-linked error message (NFR-05), loading/empty/error states (NFR-06).
4. Record test results in `docs/test-results.md` (pass / fail / **not run**, NFR-09).

## 5. Setup step by step (nothing in the repo yet)

**A. Juri (repository owner) - once**
1. Open the repo on GitHub -> **Settings -> Collaborators -> Add people** -> add the other 4 members.
2. Everyone accepts the invite from their email.

**B. Every member - once**
1. Install Git and a JDK 17 (and Maven, or use IntelliJ / VS Code which has it built in).
2. `git config --global user.name "Your Name"` and `git config --global user.email "your@email"` (same email as GitHub).
3. `git clone https://github.com/jurimaswadi/Ting-Client-Portal_1.git` then `cd Ting-Client-Portal_1`.

**C. First push - ONE person (e.g. Juri), before anyone else pushes code**
1. Unzip `ting-portal.zip` and copy everything inside the `ting-portal` folder (including `.gitignore`) into the cloned repo folder.
2. ```
   git add .
   git commit -m "Starter: project layout, CF-02, CF-03, docs"
   git push origin main
   ```
3. Tell the group chat: "starter is pushed, everyone `git pull`".
4. Then the shared-core owner makes the branch `core-classes` and pushes the real User, Role, Project, DataRepository,
   ClientSession, ErrorMapper, LocalizationService, PortalController (section 3), deleting the stub User/Role.

**D. CF-03 owner - your daily routine**
```
git checkout main
git pull
git checkout -b task4-file-upload
# edit code, run tests (mvn test)
git add .
git commit -m "Add Arabic/English messages for file errors"
git push -u origin task4-file-upload
```
Then on GitHub: **Compare & pull request -> Create pull request -> a teammate reviews -> Merge**.
Open an **Issue** for every bug in your code and close it from your pull request with `Fixes #N`.

**E. Rules that avoid conflicts**
- Only edit files you own. Need a change in someone else's class? Ask them (or open an Issue).
- `git pull` before you start every session.
- Do not commit `target/` or `.class` files (already in `.gitignore`).
