package programLogic.controllerCode;

import javafx.event.Event;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.VBox;
import programLogic.model.Account;
import programLogic.model.AccountManager;
import programLogic.model.AdminAccount;
import javafx.scene.paint.Color;

import java.util.ArrayList;
import java.util.List;


/**
 * Handles console login and account-creation workflows.
 */
public class LoginScreenController {
    @FXML
    protected TextField usernameField;

    @FXML
    protected PasswordField passwordField;

    @FXML
    protected TextField emailField;

    @FXML
    protected TextField phoneField;

    @FXML
    protected TextField displayNameField;

    @FXML
    protected Label errorLabel;

    @FXML
    protected Button createAccountButton;

    @FXML
    protected Button cancelCreateAccountButton;

    @FXML
    protected Button loginButton;

    @FXML
    protected VBox accountCreationVBox;

    @FXML
    public void initialize() {
        try {
            AccountManager.getInstance();
        } catch(Exception e) {
            showError(e.getMessage());
        }
        closeAccountCreation();
    }

    @FXML
    protected void onCreateAccountButtonClicked() {
        if(loginButton.isVisible()) {
            openAccountCreation();
            showError("Please fill out the fields.");
            return;
        }

        String username = usernameField.getText();
        String password = passwordField.getText();
        String displayName = displayNameField.getText();
        String email = emailField.getText();
        String phone = phoneField.getText();

        List<String> errors = new ArrayList<>();
        if(AccountManager.getInstance().findAccount(username) != null) {
            errors.add("Username is already taken.");
        } else if(!InputValidator.isValidUsername(username)) {
            errors.add("Username: 3-16 lowercase letters, numbers or _");
        }
        if(!InputValidator.isValidPassword(password)) {
            errors.add("Password: 8-64 characters, no commas");
        }
        if(!InputValidator.isValidDisplayName(displayName)) {
            errors.add("Display name: first and last name, no commas");
        }
        if(!InputValidator.isValidEmail(email)) {
            errors.add("Email: use name@site.com, no commas");
        }
        if(!InputValidator.isValidPhone(phone)) {
            errors.add("Phone: use 555-123-4567");
        }
        if(!errors.isEmpty()) {
            showError(String.join("\n", errors));
            return;
        }

        try {
            AccountManager.getInstance().register(username, password, displayName, email, phone, "fakefilepath");
            showSuccess("Account created! You can now log in.");
            closeAccountCreation();
        } catch(Exception e) {
            showError(e.getMessage());
        }
    }

    @FXML
    protected void onCancelCreateAccountButtonClicked() {
        showSuccess("");
        closeAccountCreation();
    }

    @FXML
    protected void enterKeyPressed(KeyEvent event) {
        if( event.getCode() == KeyCode.ENTER) {
            onLoginButtonClicked(event);
        }
    } //so good mwah

    @FXML
    protected void onLoginButtonClicked(Event event) {
        String username = usernameField.getText();
        String password = passwordField.getText();

        List<String> errors = new ArrayList<>();

        if(username.isBlank() && password.isEmpty()) {
            errors.add("Please enter your username and password.");
        }
        else if(username.isBlank()) {
            errors.add("Enter your username.");
        }
        else if(password.isEmpty()) {
            errors.add("Enter your password.");
        }

        if(!errors.isEmpty()) {
            showError(String.join("\n", errors));
            return;
        }

        try {
            AccountManager.getInstance().login(username, password);
            if(AccountManager.getInstance().getLoggedIn() instanceof AdminAccount) {
                SceneSwitcher.switchScene(event, "/resources/admin-dash.fxml");
            } else {
                SceneSwitcher.switchScene(event,"/resources/user-dashboard.fxml");
            }
        } catch(Exception e) {
            showError(e.getMessage());
        }
    }

    private void openAccountCreation() {
        accountCreationVBox.setVisible(true);        accountCreationVBox.setManaged(true);
        cancelCreateAccountButton.setVisible(true);  cancelCreateAccountButton.setManaged(true);
        loginButton.setVisible(false);               loginButton.setManaged(false);
    }

    private void closeAccountCreation() {
        accountCreationVBox.setVisible(false);       accountCreationVBox.setManaged(false);
        cancelCreateAccountButton.setVisible(false); cancelCreateAccountButton.setManaged(false);
        loginButton.setVisible(true);                loginButton.setManaged(true);
    }

    private void showSuccess(String message) {
        errorLabel.setTextFill(Color.GREEN);
        errorLabel.setText(message);
    }

    private void showError(String message) {
        errorLabel.setTextFill(Color.RED);
        errorLabel.setText(message);
    }
}
