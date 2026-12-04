# RowdyDesk (CS3443)
RowdyDesk is a ServiceNow-esque ticketing application with both user and admin functionality. Users can submit, view, and edit their own tickets, as well as edit their profile details within the application. Admins can view, edit, and submit tickets on behalf of users.
### Both Sides (Login Screen)
- Single login screen shared by users and admins
- Log in with a username and password (usernames are not case-sensitive, passwords are)
- Role-based access: users are taken to the user side, admins to the admin side
- Create a new user account from the login screen
- Every problem with the entered information is shown at once (for example, a bad email and a bad phone number together)
- Log out
### User Side
- Submit tickets with a short description, full description, and category (user tickets start at the lowest urgency)
- Save a ticket as a draft and finish or discard it later
- View all of their tickets, including resolved ones, in a searchable, sortable table that is split into pages
- Open a submitted ticket to read it (submitted tickets are read-only for users)
- Edit their profile (username, display name, email, phone) after confirming with their password
### Admin Side
- Create tickets on behalf of users, choosing the category, urgency, and an optional assigned admin, or save them as drafts
- View all tickets, active and resolved, in a searchable, sortable table that is split into pages
- Switch views: All Tickets, Assigned To You, Unassigned Tickets, My Drafts, and the User List
- Edit a ticket's description, category, urgency, status, and assigned admin
- View resolved tickets (read-only) and reopen them
- Manage user accounts: modify details, set a new password, promote a user to admin or remove admin access, and delete accounts that have no linked tickets
### Tickets
| Item | Values |
|------|-------|
| Status | On Hold, Unassigned, In Progress, Resolved (a ticket that is still being written is a Draft) |
| Category | Account, Network / Wi-Fi, Hardware, Software, General Issue, Inquiry |
| Urgency | 1 - High, 2 - Medium, 3 - Low (tickets submitted by users are set to 3 - Low automatically) |

Resolved tickets move to the archive, and the ticket number is kept for the life of the ticket.
### Account Rules
- Username: 3-16 characters, lowercase letters, numbers, and underscores (not case-sensitive when logging in, and must be unique ignoring case)
- Password: 8-64 characters, no commas
- Display name: first and last name (must include a space), no commas
- Email: the format name@site.com, no commas
- Phone: 555-123-4567 or 5551234567
## Contributors
 
| Name | Role / Contribution |
|------|---------------------|
| [Damien Peters] | [Project Manager - Model and Controller design] |
| [Alexander Dominguez] | [Designer - Figma Drafting, JavaFX UI Design] |
| [Roman Pendleton] | [Tester/Quality Assurance - Model and Controller logic] |
| [Juan Puente] | [Documentation & QA - User Interf, Documentation] |
## Running the Application
 
### Requirements
 
- Java: JDK 21 or newer
- JavaFX: a JavaFX SDK added to the project (the IntelliJ project uses a library named "JavaFX")
- IDE: IntelliJ IDEA (this is an IntelliJ project; there is no Maven or Gradle build)
- OS: Windows, macOS, or Linux with a display
- Special files: None. Ticket and account data is stored in CSV files in `src/programLogic/data`
### Steps
1. Clone the RowdyDesk repository
2. Open the project folder in IntelliJ IDEA and make sure a JDK 21+ and the JavaFX library are set up (File > Project Structure)
3. Run `programLogic.controllerCode.rowdyDeskApplication` with the project folder as the working directory (the data files are found using relative paths). If you see "JavaFX runtime components are missing", add the VM options `--module-path <path to javafx sdk>/lib --add-modules javafx.controls,javafx.fxml`
4. The Rowdy Desk login window will open. Login with one of the test accounts or create your own user account.
   | Role | Username | Password |
   |------|----------|----------|
   | Admin | [demoAdmin] | [adminpass] |
   | User | [demoUser] | [userpass] |
## Known Issues
- Passwords are stored as plain text in `user_accounts.csv`
- Data is saved in CSV files, so commas in descriptions are escaped and commas are not allowed in names, emails, or passwords
- Tickets created before categories and urgency were saved show an empty category and the lowest urgency
- The number of rows shown per table page is calculated from the window height, so very small windows show fewer rows
