# Ting Client Portal

Team project. Each student codes her own task (CF-01 … CF-04) and pushes it to this repository.

| Task | Feature | Owner |
|------|---------|-------|
| 1 | CF-01 Project Information, Status & Current Phase | _name_ |
| 2 | CF-01 Deadlines & Milestones | _name_ |
| 3 | CF-02 Client Actions & Status Updates | _name_ |
| 4 | CF-03 File Upload & File Validation | _name_ |
| 5 | CF-04 Deliverable Review, Approval & Change Requests | _name_ |

## Folder layout
```
src/main/java/portal/model     data classes (User, Role, ClientAction, ...)
src/main/java/portal/service   logic (ClientActionService, ...)
src/main/java/portal/demo      sample data and console demos
src/main/java/portal/ui        text screens
src/test/java/portal/...       JUnit tests
```

## Run Task 3 (CF-02)
```
mvn test                                  # run the tests
mvn -q compile exec:java                  # open the console screen
```
No Maven? Open the folder in IntelliJ / VS Code and run `ClientActionConsole.main()`.

## Run Task 4 (CF-03 File Upload & Validation)
```
mvn -q compile exec:java -Dexec.mainClass=portal.ui.FileUploadConsole
```
Rules (FR-06): PDF, PNG, JPEG, DOCX, XLSX only; 1 byte to 10 MB; content must match the extension;
folder parts are stripped from names (blocks `../`); only Contributors and Project Owners can upload;
the file can be removed or reselected until it is submitted.

## Notes
- `User.java` and `Role.java` are **temporary stubs**. When the shared-code owner pushes the real ones, delete the stubs.
- Read `GITHUB_GUIDE.md` before your first push, and `docs/ARCHITECTURE_AND_SETUP.md` for the architecture.
