package programLogic.controllerCode;

import javafx.event.Event;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import programLogic.model.Account;
import programLogic.model.AccountManager;

import javax.security.auth.login.LoginException;
import java.util.ArrayList;
import java.util.List;


/**
 * Handles console login and account-creation workflows.
 */
public class EditAccountController {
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
    public void initialize() {
        Account acc = AccountManager.getInstance().getLoggedIn();
        usernameField.setText(acc.getUserName());
        emailField.setText(acc.getEmail());
        phoneField.setText(acc.getPhone());
        displayNameField.setText(acc.getDisplayName());
    }

    @FXML
    protected void onCancelButtonClicked(Event event) {
        SceneSwitcher.switchScene(event, "/resources/user-dashboard.fxml");
    }

    @FXML
    protected void onDoneButtonClicked(Event event) {
        String username = usernameField.getText();
        String password = passwordField.getText();
        String displayName = displayNameField.getText();
        String email = emailField.getText();
        String phone = phoneField.getText();

        Account loggedIn = AccountManager.getInstance().getLoggedIn();
        List<String> errors = new ArrayList<>();

        if(!username.equals(loggedIn.getUserName())) {
            Account owner = AccountManager.getInstance().findAccount(username);
            if(!InputValidator.isValidUsername(username)) {
                errors.add("Username: 3-16 lowercase letters, numbers or _");
            } else if(owner != null && owner.getId() != loggedIn.getId()) {
                errors.add("Username: already taken.");
            }
        }
        if(!displayName.equals(loggedIn.getDisplayName()) && !InputValidator.isValidDisplayName(displayName)) {
            errors.add("Display name: first and last name, no commas");
        }
        if(!email.equals(loggedIn.getEmail()) && !InputValidator.isValidEmail(email)) {
            errors.add("Email: use name@site.com, no commas");
        }
        if(!phone.equals(loggedIn.getPhone()) && !InputValidator.isValidPhone(phone)) {
            errors.add("Phone: use 555-123-4567");
        }

        try {
            AccountManager.getInstance().login(loggedIn.getUserName(), password);
        } catch(LoginException e) {
            errors.add(e.getMessage());
        }

        if(!errors.isEmpty()) {
            errorLabel.setText(String.join("\n", errors));
            return;
        }

        loggedIn.setUserName(username);
        loggedIn.setDisplayName(displayName);
        loggedIn.setEmail(email);
        loggedIn.setPhone(phone);

        AccountManager.getInstance().editAccount(loggedIn);
        SceneSwitcher.switchScene(event, "/resources/user-dashboard.fxml");
    }

    @FXML
    protected void enterKeyPressed(KeyEvent event) {
        if( event.getCode() == KeyCode.ENTER) {
            onDoneButtonClicked(event);
        }
    }
}
