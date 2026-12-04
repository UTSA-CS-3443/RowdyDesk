# RowdyDesk (CS3443)
RowdyDesk is a ServiceNow-esque ticketing application with both user and admin functionality. Users can submit, view, and edit their own tickets, as well as edit their profile details within the application. Admins can view, edit, and submit tickets on behalf of users.
### Both Sides (Login Screen)
- Single login screen shared by users and admins
- Log in with a username and password
- Role-based access: users are taken to the user side, admins to the admin side
- Error message for invalid login credentials
- Log out
### User Side
- Submit tickets with a short description, full description, and category
- View the status of their own tickets (Open, In Progress, Resolved, Closed)
- Add comments or updates to their draft tickets
- View their ticket history
### Admin Side
- View all tickets submitted by users and Admins
- Assign tickets to other admins
- Update ticket status and priority
- Manage and view user accounts(deleting and promoting to Admin)
- Search and filter all tickets
- View tickets assigned to you
## Contributors
 
| Name | Role / Contribution |
|------|---------------------|
| [Damien Peters] | [Project Manager - Model and Controller design] |
| [Alexander Dominguez] | [Designer - Figma Drafting, JavaFX UI Design] |
| [Roman Pendleton] | [Tester/Quality Assurance - Model and Controller logic ] |
| [Juan Puente] | [Documentation & QA - User Interf, Documentation] |
## Running the Application
 
### Requirements
 
- Java: (add version)
- Maven: (add version)
- OS: Windows, macOS, or Linux with a display
- Special files: None
### Steps
1. Clone the RowdyDesk repository:
2. Build the project with Maven
3. Launch the application
4. The Rowdy Desk login window will open. Login with one of the test admin accounts or create your own user account.
   | Role | Username | Password |
   |------|----------|----------|
   | Admin | [demoAdmin] | [adminpass] |
   | User | [demoUser] | [userpass] |
## Known Issues
- []
