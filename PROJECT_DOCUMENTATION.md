# History Archive Project

## 1. What the application does

This is a JavaFX desktop application for managing historical archive material.
It connects to a MySQL database and supports:

- Logging users in
- Browsing fonds and their documents
- Searching documents
- Creating, editing and deleting fonds and documents
- Marking document condition as `needs restoration` or `restored`
- Requesting document access
- Approving or denying access requests

The application has three roles:

| Role | Main capabilities |
|---|---|
| Researcher | Browse, search and request access to documents |
| Archivist | Manage fonds, manage documents and decide access requests |
| Conservator | Browse documents and update their physical condition |

## 2. Technologies and project layout

- Java 21
- JavaFX 21
- FXML for user-interface layouts
- Maven for compiling and running
- MySQL with JDBC for persistence
- Java modules through `module-info.java`

```text
src/main/java/
    com/example/historyarchiveproject/
        ArchiveApp.java
        controller/     JavaFX event handling
        model/          Domain objects
        service/        Business rules
        dao/            Database interfaces and JDBC implementations
        util/            Database connection helpers

src/main/resources/
    com/example/historyarchiveproject/
        *.fxml          Screen layouts
        styles.css      Shared styles
    db.properties.example
```

`target/` contains generated build output and should not be edited manually.

## 3. Application startup

`ArchiveApp` is the JavaFX entry point:

1. `main()` calls `launch(args)`.
2. JavaFX calls `start(Stage)`.
3. `start()` stores the main window and opens the login screen.
4. `showLogin()` loads `login-view.fxml`.
5. After successful login, `showMain(Person)` loads `main-view.fxml`.
6. The current user is passed to `MainController.setUser()`.

`setScene()` applies `styles.css`, sets the window title, replaces the scene
and centers the window.

## 4. Application architecture

The normal request path is:

```text
FXML control -> Controller -> Service -> DAO -> JDBC -> MySQL
```

Data returns through the same layers in reverse.

Controllers handle JavaFX events and basic format validation. Services enforce
business rules. DAO interfaces describe persistence operations, while the
`*Jdbc` classes implement them with prepared statements. `DaoException`
converts SQL failures into application-specific exceptions.

## 5. Login flow

`login-view.fxml` is controlled by `LoginController`.

1. The controller reads the username and password.
2. Empty fields are rejected.
3. `AuthService` calls `PersonDao.findByName()`.
4. `PersonDaoJdbc` reads the database role and creates a `Researcher`,
   `Archivist` or `Conservator`.
5. `Person.checkPassword()` validates the password.
6. A valid user opens the main screen.

Unknown users and wrong passwords produce the same message so usernames cannot
be discovered through the login screen.

## 6. Model classes

### `Person`

Abstract base class containing ID, name and password. Subclasses implement
`getRole()`.

### `Researcher`

Stores an institution and creates pending access requests through
`requestAccess()`.

### `Archivist`

Stores an office. Archivists manage fonds and documents and decide requests.

### `Conservator`

Stores a specialty. `assessCondition()` changes a document's physical
condition; the service saves that change to the database.

### `Fonds`

Represents an archive collection with a name, biographical note and access
condition. Documents are linked in the database through `fonds_name`.

### `Document`

Stores ID, title, era, origin, type, physical condition, fonds name and a
restricted flag. `isUnderRestoration()` detects the
`needs restoration` condition.

### `AccessRequest`

Stores an ID, researcher, document, status, request date and duration.
New requests are `pending`; they can become `approved` or `denied`.
`getEndDate()` calculates the end of approved access.

## 7. Main screen

`main-view.fxml` is controlled by `MainController`.

It always provides fonds browsing, document browsing, document details,
search and logout. Selecting a fonds loads its documents; selecting a document
fills the detail labels.

### Search

`onSearch()` sends the keyword to `ArchiveService.search()`. The JDBC query
searches title, era, origin and type case-insensitively. Results include
documents from all fonds.

### Researcher controls

Researchers can choose a duration and request access. `RequestService`:

- Requires a positive duration
- Rejects another pending request for the same document
- Rejects access while an earlier approval is active
- Allows a new request after approval expires

Researchers receive a “My requests” tab.

### Conservator controls

Conservators can mark a document as needing restoration or restored. The
service updates both the object and the database.

### Archivist controls

Archivists receive request, document-management and fonds-management tabs.
These tabs are loaded dynamically from their FXML files.

## 8. Management screens

`ManageDocumentsController` lets archivists add, update and delete documents.
It validates required fields and database length limits. A document must
reference an existing fonds, and its ID cannot change during an update.

`ManageFondsController` lets archivists add, update and delete fonds. It
validates names and defaults an empty access condition to `Open`. Renaming a
fonds uses the database's `ON UPDATE CASCADE` relationship to update linked
documents.

Deleting a document deletes its requests. Deleting a fonds deletes its
documents and their requests through database cascades.

## 9. Access requests

`requests-view.fxml` is controlled by `RequestsController`.

Archivists can view all requests, filter pending requests, approve requests and
deny requests. Researchers can see only their own requests.

Before an archivist decides, `RequestService` reloads the request from the
database. This prevents a stale screen from changing a request already handled
elsewhere. Decisions are blocked if the request is no longer pending or its
document is under restoration.

## 10. Database layer

`ConnexionBD` loads `/db.properties` and opens JDBC connections. Copy
`src/main/resources/db.properties.example` to `src/main/resources/db.properties`
and set the local database credentials. Callers close connections with
try-with-resources.

```properties
db.url=...
db.user=...
db.password=...
```

Database credentials should not be committed to public source control.

| DAO | Responsibility |
|---|---|
| `PersonDao` | Find users by name or ID |
| `FondsDao` | List, find, insert, update and delete fonds |
| `DocumentDao` | List, search, insert, update and delete documents |
| `AccessRequestDao` | Load requests, insert requests and update statuses |

## 11. Module and Maven configuration

`module-info.java` declares JavaFX, SQL and MySQL modules. Controllers are
opened to FXML so JavaFX can inject `@FXML` fields and call event methods.
Models are opened to `javafx.base` so JavaFX controls can inspect them.

The POM configures Java 21 compilation, JavaFX, MySQL Connector/J, JUnit and
the JavaFX Maven plugin.

## 12. Running the project

```powershell
.\mvnw.cmd clean compile
.\mvnw.cmd test
.\mvnw.cmd clean javafx:run
```

The database must be running and the local `db.properties` must contain valid
settings. It is intentionally ignored by Git; do not commit database credentials.
`TestConnexion` is a separate diagnostic utility that checks the connection,
prints the MySQL version and counts rows; it is not part of normal GUI startup.

## 13. Unused or dead code

The following items currently have no application caller:

- `Document.accessCondition(String)` is an empty no-op method and can be
  removed safely.
- `Person.displayInfo()` has no caller.
- The local `documents` list in `Fonds`, including its accessors,
  `addDocument()`, `removeDocument()` and `search()`, is not used by the
  running application. Documents are loaded through DAOs instead.
- `MainController` has an unused `javafx.scene.control.Button` import.

The model setters may have no current internal caller, but they are public API
and may be useful for tests, future features or external callers.

## 14. Code-by-code reference

This section explains what each source file does and how its methods are used.

### `ArchiveApp.java`

```java
public class ArchiveApp extends Application
```

Extending `Application` makes this class a JavaFX application.

- `primaryStage`: stores the one main application window so other static
  navigation methods can replace its scene.
- `start(Stage stage)`: JavaFX calls this method after `launch()`. It stores the
  stage, loads the login scene and shows the window.
- `showLogin()`: creates an `FXMLLoader`, loads `login-view.fxml`, creates a
  350x320 scene and sends it to `setScene()`.
- `showMain(Person user)`: loads `main-view.fxml`, obtains its
  `MainController`, passes in the authenticated user and displays the main
  scene.
- `setScene(Scene scene, String title)`: loads `styles.css`, sets the title and
  scene, sizes the window and centers it.
- `main(String[] args)`: starts the JavaFX lifecycle.

`IOException` is converted to `UncheckedIOException` because a missing FXML
file is a startup/programming failure rather than a recoverable form error.

### `LoginController.java`

The three `@FXML` fields are filled by matching `fx:id` values in
`login-view.fxml`.

- `authService`: creates the authentication service.
- `onLogin()`: reads the controls, rejects blank input, calls
  `AuthService.login()`, and opens the main screen when successful.
- `IllegalArgumentException`: represents invalid credentials and is shown
  directly to the user.
- `DaoException`: represents a database failure. The password is cleared only
  after a credential failure; the database exception is printed for diagnosis.

FXML calls `onLogin()` from both the button and the password field's Enter
action.

### `MainController.java`

The many `@FXML` fields correspond to labels, lists, tabs and controls in
`main-view.fxml`.

- `requestService` handles researcher access requests.
- `archiveService` handles fonds and document operations.
- `currentUser` stores the logged-in user.
- `showingSearchResults` tells the controller whether the current document
  list came from a fonds or from a global search.

#### Initialization

`initialize()` is called by FXML after all fields have been injected.

1. A listener on `fondsList` calls `showFonds()` when a fonds is selected.
2. A listener on `documentList` calls `showDocument()` when a document is
   selected, or clears the details when selection disappears.
3. `reloadFonds()` loads the initial fonds.
4. Selecting the Documents tab reloads the data after returning from a
   management tab.

`reloadFonds()` remembers the selected fonds name, loads fresh data, restores
the selection when possible and selects the first fonds otherwise.

`setUser(Person user)` stores the user and changes the interface based on
`user.getRole()`. It shows conservator controls for conservators, researcher
controls and a personal request tab for researchers, and request plus
management tabs for archivists.

`setVisibleAndManaged()` changes both visibility and layout management.
Changing only visibility would leave hidden controls taking up space.

`addRequestsTab()` and `addManageTabs()` load additional FXML files, retrieve
their controllers and pass the current user or archivist to them. The
selection listeners refresh those tabs whenever they open.

#### Main events

- `onSearch()`: trims the keyword, rejects empty searches, loads matching
  documents through the service and clears fonds selection.
- `onNeedsRestoration()` and `onRestored()`: call the shared
  `changeCondition()` helper with different values.
- `onLogout()`: loads the login scene again.
- `onRequestAccess()`: checks document selection and duration, casts the logged
  in user to `Researcher`, and submits the request.

#### Main helpers

- `changeCondition()`: checks selection, calls the service, refreshes the
  selected document and displays a status message.
- `showFonds()`: loads documents for one fonds and displays fonds details.
- `showDocument()`: copies document values into detail labels.
- `clearFondsDetails()` and `clearDocumentDetails()`: restore placeholder
  text when there is no selection.
- `setDocumentFondsVisible()`: shows the fonds field for search results.
- `showInfo()` and `showError()`: set status text and its color.

### `ManageDocumentsController.java`

This controller owns the archivist document form.

- `documentList`: displays all documents.
- `idField`, `titleField`, `eraField`, `originField`, `typeField`: text inputs.
- `fondsCombo`: lets the user choose an existing fonds.
- `conditionCombo`: contains the four allowed condition values.
- `restrictedCheck`: stores the restricted flag.
- `archivist`: is supplied by `MainController`.

`initialize()` fills the condition choices and registers a listener that calls
`fill()` when a document is selected.

`refresh()` loads fonds and all documents from the database, then tries to
restore the previous document selection.

- `onNew()`: clears selection and form fields.
- `onAdd()`: validates, constructs a document with `read()`, saves it and
  selects it.
- `onUpdate()`: requires a selected document, reads the form, restores the
  original ID and saves the changes.
- `onDelete()`: asks for confirmation, deletes the selected document and
  refreshes the screen.

`checkFormat()` checks required values and maximum lengths. `run()` centralizes
exception handling for add, update and delete operations. `read()` converts
form controls into a `Document`. `fill()` copies a document into the form and
disables the primary-key field. `clearForm()`, `select()`, `confirm()`,
`showInfo()` and `showError()` are UI helpers.

### `ManageFondsController.java`

This controller follows the same pattern as document management.

- `fondsList` displays database fonds.
- `nameField`, `noteArea` and `accessField` are the editable fields.
- `archivist` is supplied by `MainController`.

`initialize()` registers a selection listener. `refresh()` loads fresh fonds
and restores the previous selection.

- `onNew()`: clears the form.
- `onAdd()`: validates and inserts a new fonds.
- `onUpdate()`: validates and passes both the old name and new object so a
  rename can be performed.
- `onDelete()`: counts linked documents, asks for confirmation and deletes the
  fonds.

`read()` defaults an empty access condition to `Open`. The remaining helpers
validate, copy values, select rows, confirm actions and display messages.

### `RequestsController.java`

The `@FXML` fields correspond to the request list, detail labels, filter and
decision buttons in `requests-view.fxml`.

`initialize()` registers a request-selection listener. It displays request
details and disables decisions when the request is not pending or its document
is under restoration.

`setUser()` determines whether the current user is an archivist. It hides the
pending filter and decision controls for researchers, then calls `refresh()`.

`refresh()` loads either all requests, pending requests, or the researcher's
own requests.

- `onFilter()`: reloads after the checkbox changes.
- `onApprove()` and `onDeny()`: call `decide()` with a boolean.
- `decide()`: reloads and changes the request through `RequestService`, then
  refreshes the list.
- `setDecisionDisabled()`: disables both decision buttons together.
- `showRequest()`: copies request and related object data to labels.
- `clearDetails()`: restores placeholder labels.

### `Person.java` and subclasses

`Person` stores common user data and provides getters, setters,
`checkPassword()`, `toString()` and the abstract `getRole()`.

`checkPassword()` compares the supplied string with the stored password.
`toString()` is useful when a JavaFX list displays a person.

`Researcher` adds `institution` and creates an `AccessRequest`.
`Archivist` adds `office` and identifies itself as `Archivist`.
`Conservator` adds `specialty` and changes a document's condition through
`assessCondition()`.

The role-specific subclasses are important because `PersonDaoJdbc.map()`
returns different concrete objects based on the database role column.

### `Document.java`

The constructor initializes all eight document fields. Getters and setters
provide access to them.

- `isRestricted()` and `setRestricted()` handle the boolean restriction flag.
- `toString()` controls how a document appears in a JavaFX `ListView`.
- `isUnderRestoration()` performs a case-insensitive condition check.
- `accessCondition(String)` is currently an empty method and has no effect; it
  is dead code and should not be used.

### `Fonds.java`

The constructor initializes the three persisted fonds fields and an empty
`ArrayList<Document>`.

The name, note and access-condition getters and setters are ordinary model
methods. The local document-list methods are legacy in-memory behavior; the
actual application loads documents using `DocumentDao.findByFonds()`.

`toString()` returns only the fonds name, which is why a fonds appears by name
in a JavaFX list or combo box.

### `AccessRequest.java`

There are two constructors:

- The new-request constructor sets the requester, document, `pending` status,
  today's date and duration. The database supplies the ID later.
- The database constructor accepts every persisted value.

`approve()` and `deny()` only change the status in memory. The DAO persists the
new status afterward.

`isPending()` checks the status. `getEndDate()` adds `durationDays` to the
request date. `toString()` controls how requests appear in a list.

### Service classes

#### `AuthService`

The default constructor creates a real `PersonDaoJdbc`. The second constructor
accepts any `PersonDao`, which allows a fake DAO to be used in tests.

`login()` finds the person, checks the password and returns the person. If
either lookup or password verification fails, it throws one common
`IllegalArgumentException`.

#### `ArchiveService`

The constructor accepts DAO interfaces, keeping business logic independent of
JDBC. Its read methods delegate to the appropriate DAO.

`assessCondition()` delegates the mutation to `Conservator` and then persists
the document.

`addDocument()` checks duplicate ID and existing fonds before insertion.
`updateDocument()` checks that the document and new fonds still exist.
`deleteDocument()` deletes by ID.

`addFonds()` checks duplicate names. `updateFonds()` checks the old fonds,
allows a non-conflicting rename and calls the DAO. `deleteFonds()` deletes by
name.

The role parameters document which role is permitted to call each operation.
The current controller supplies the correct role-specific object.

#### `RequestService`

The default constructor uses `AccessRequestDaoJdbc`; the injected constructor
supports testing.

`submit()` loads the researcher's previous requests. For the same document it
rejects pending requests and still-active approvals. Otherwise it asks
`Researcher` to create a request and inserts it.

`listAll()` optionally filters loaded requests with a stream.
`listFor()` loads requests by researcher ID.

`approve()` and `deny()` both call `loadDecidable()`, mutate the fresh object
and persist only its status. `loadDecidable()` prevents missing, already
handled or restoration-blocked requests.

### DAO interfaces

The DAO interfaces contain only method contracts:

- `PersonDao`: find a person by name or ID.
- `FondsDao`: list, find, insert, update and delete fonds.
- `DocumentDao`: list all, list by fonds, find, search, insert, update and
  delete documents.
- `AccessRequestDao`: list all, list by requester, find by ID, insert and
  update status.

Interfaces make the services testable without requiring a live MySQL server.

### `PersonDaoJdbc.java`

`COLS` is a reusable column list for both person queries.

- `findByName()` and `findById()` build the query and delegate to `findOne()`.
- `findOne()` opens a connection, binds one parameter, executes the query and
  returns either a mapped person or `Optional.empty()`.
- `map()` reads common columns and uses a switch expression on `role` to build
  the correct subclass. Unknown roles cause a `DaoException`.

### `FondsDaoJdbc.java`

`map()` converts one result row to a `Fonds`.

- `findAll()` selects all fonds ordered by name.
- `findByName()` selects one matching row.
- `insert()` binds the three fonds values.
- `update()` changes the name, note and access condition using the old name in
  the `WHERE` clause.
- `delete()` removes one fonds by name.

Every method uses try-with-resources and converts `SQLException` to
`DaoException`.

### `DocumentDaoJdbc.java`

`COLS` avoids repeating the document column list. `map()` converts a result row
to a `Document`.

- `findAll()` loads every document ordered by ID.
- `findByFonds()` uses `fonds_name = ?`.
- `findById()` loads one document.
- `search()` creates one `%keyword%` pattern and binds it to four `LIKE`
  placeholders.
- `insert()` binds all eight document columns.
- `update()` changes every editable column and identifies the row by ID.
- `delete()` removes a document by ID.

Prepared statements keep values separate from SQL text.

### `AccessRequestDaoJdbc.java`

This DAO rebuilds the object graph because the request table stores IDs rather
than complete user and document objects.

`map()`:

1. Loads the requester through `PersonDao`.
2. Verifies that the person is a `Researcher`.
3. Loads the document through `DocumentDao`.
4. Converts the SQL date to `LocalDate`.
5. Constructs an `AccessRequest`.

`findAll()` and `findByRequester()` use the shared `query()` helper.
`findById()` loads one request.

`insert()` writes the request fields and asks MySQL for generated keys. If a
key is returned, it stores that ID back on the object.

`updateStatus()` changes only the status column. `query()` optionally binds a
requester ID, iterates through rows and maps each one.

### `DaoException.java`

This is a runtime exception with a readable message and an optional original
cause. It lets DAO methods report database failures without forcing every
service method to declare `SQLException`.

### `ConnexionBD.java`

The static initializer loads `db.properties` from the classpath when the class
is first used. Missing or unreadable configuration causes an
`IllegalStateException`.

The private constructor prevents creating utility instances.
`getConnection()` reads the three properties and calls
`DriverManager.getConnection()`.

### `TestConnexion.java`

This independent `main()` method opens a connection, prints the JDBC URL and
MySQL version, then counts rows in four tables. Its catch block prints a
diagnostic stack trace. It does not participate in JavaFX application flow.

## 15. FXML and CSS explained

FXML is XML syntax that constructs JavaFX objects without constructing them in
Java code.

### `login-view.fxml`

Creates a centered `VBox`, applies padding, creates the title, username field,
password field, login button and error label, and connects them to
`LoginController`.

`fx:id` connects an XML control to an `@FXML` Java field.
`onAction="#onLogin"` connects an action to a Java method.

### `main-view.fxml`

Creates a `BorderPane` with a top toolbar and a center `TabPane`.
The toolbar contains welcome text, role text, search and logout.

The Documents tab contains:

- A fonds list on the left
- A document list in the center
- A details grid at the bottom
- Conservator and researcher control rows
- A status label

The additional request and management tabs are intentionally not written
statically; `MainController` adds them after it knows the user's role.

### `manage-documents-view.fxml`

Creates the document list, document form, condition combo box, restricted
checkbox and New/Add/Update/Delete buttons.

### `manage-fonds-view.fxml`

Creates the fonds list, name field, note area, access-condition field and
management buttons.

### `requests-view.fxml`

Creates the pending-only checkbox, request list, request-detail labels and
approve/deny buttons. The controller hides the filter and decisions for
researchers.

### `styles.css`

`.title` makes the login title 20 pixels and bold.
`.error` colors login errors dark red. Other status colors are applied directly
by controller helper methods.

## 16. One complete example: approving a request

1. An archivist selects a request in the request list.
2. The selection listener calls `showRequest()` and enables decision buttons
   only if the request is pending and its document is not under restoration.
3. The archivist clicks Approve.
4. FXML calls `RequestsController.onApprove()`.
5. `onApprove()` calls `decide(true)`.
6. `decide()` passes the displayed request to `RequestService.approve()`.
7. The service calls `AccessRequestDao.findById()` to reload current data.
8. The service checks existence, status and restoration condition.
9. `AccessRequest.approve()` changes the fresh object's status.
10. `AccessRequestDaoJdbc.updateStatus()` updates MySQL.
11. The controller reloads the request list and displays a success message.

The same pattern is used for denial, with `deny()` instead of `approve()`.

## 17. One complete example: adding a document

1. An archivist opens the management tab.
2. `ManageDocumentsController.refresh()` loads fonds and documents.
3. The archivist fills the form and clicks Add.
4. FXML calls `onAdd()`.
5. `checkFormat()` validates the form.
6. `read()` creates a `Document`.
7. `ArchiveService.addDocument()` checks duplicate ID and fonds existence.
8. `DocumentDaoJdbc.insert()` binds all values and executes `INSERT`.
9. The controller refreshes the list and selects the new document.

This separation means the screen validates user input, the service validates
business rules, and the DAO performs SQL.
