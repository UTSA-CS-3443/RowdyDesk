package programLogic.model;

import programLogic.controllerCode.InputValidator;

import javax.security.auth.login.LoginException;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Scanner;

/**
 * Manages account records, authentication, and persistence to the account data file.
 */
public class AccountManager {

    private final ArrayList<Account> allAccounts;
    private Account loggedIn;
    private final String accountDataPath = "src/programLogic/data/user_accounts.csv";
    int currentIDNumber;

    public AccountManager() {
        allAccounts = new ArrayList<Account>();
    }

    private static AccountManager instance;

    /** @return all accounts currently managed by this instance */
    public ArrayList<Account> getAllAccounts() {
        return allAccounts;
    }

    /** @return all admin accounts currently managed by this instance */
    public ArrayList<AdminAccount> getAllAdminAccounts() {
        ArrayList<AdminAccount> adminAccounts = new ArrayList<>();

        for(Account acc : allAccounts) {
            if(acc.isAdminAccount()) adminAccounts.add((AdminAccount) acc);
        }

        return adminAccounts;
    }

    public Account getLoggedIn() { return loggedIn; }

    /**
     * Returns the singleton account manager, loading account data on first access.
     *
     * @return the shared account manager
     */
    public static AccountManager getInstance() {
        try {
            if (instance == null) {
                instance = new AccountManager();
                instance.loadAccounts();
            }
        } catch(Exception e) {
            System.out.println("Error getting AccountManager instance: " + e.getMessage());
        }
        return instance;
    }

    /**
     * Authenticates an account using its username and password.
     *
     * @param userName username to authenticate
     * @param password password to verify
     * @throws LoginException if the user is not found or the password is incorrect
     */
    public void login(String userName, String password) throws LoginException {
        for(Account acc : allAccounts) {
            if(acc.getUserName().equalsIgnoreCase(userName)) {
                if(acc.getPassword().equals(password)) {
                    getInstance().loggedIn = acc;
                    return;
                } else {
                    throw new LoginException("Incorrect password.");
                }
            }
        }
        throw new LoginException("User not found.");
    }

    /**
     * Logs out by removing the logged-in account reference.
     */
    public void logout() {
        getInstance().loggedIn = null;
    }

    /** Saves all managed accounts to the account data file. */
    public void saveAccounts() {
        try(FileWriter fw = new FileWriter(accountDataPath);) {
            for(Account acc : allAccounts) {
                fw.write(String.format("%d,%s,%s,%s,%s,%s,%s,%s\n",
                        acc.getId(),
                        acc.isAdminAccount() ? "admin" : "user",
                        acc.getUserName(),
                        acc.getPassword(),
                        acc.getDisplayName(),
                        acc.getEmail(),
                        acc.getPhone(),
                        acc.getProfilePictureFilePath()
                ));
            }
        } catch(Exception e) {
            System.out.println("Error while saving user data.");
        }
    }

    /**
     * Loads accounts from the account data file.
     *
     * @throws Exception if the file cannot be read or is malformed
     */
    public void loadAccounts() throws Exception {
        try {
            Scanner f = new Scanner(new File(accountDataPath));
            while(f.hasNextLine()) {
                String[] data = f.nextLine().split(",");
                if(data.length == 0) continue;
                if(data[1].equals("admin")) {
                    allAccounts.add(new AdminAccount(Integer.parseInt(data[0]), data[2], data[3], data[4], data[5], data[6], data[7]));
                } else {
                    allAccounts.add(new Account(Integer.parseInt(data[0]), data[2], data[3], data[4], data[5], data[6], data[7]));
                }
                currentIDNumber = (Integer.parseInt(data[0]) >= currentIDNumber) ? Integer.parseInt(data[0]) + 1 : currentIDNumber;
            }
        } catch(IOException e) {
            throw new IOException("Accounts file cannot be read.");
        } catch(Exception e) {
            throw new Error("Accounts file is formatted incorrectly");
        }
    }

    /**
     * Registers and persists a new standard account.
     *
     * @return the newly created account
     */
    public Account register(String username, String password, String displayName, String email, String phone, String profilePictureFilePath) throws IllegalArgumentException{
        if(findAccount(username) != null) {
            throw new IllegalArgumentException("User already exists.");
        }
        if(!InputValidator.isValidUsername(username)) {
            throw new IllegalArgumentException("Invalid username. Usernames should be between 3 and 16 characters and use only lowercase letters, numbers, and underscores.");
        }
        if(!InputValidator.isValidPassword(password)) {
            throw new IllegalArgumentException("Invalid password. Passwords should be between 8 and 64 characters and not use commas.");
        }
        if(!InputValidator.isValidDisplayName(displayName)) {
            throw new IllegalArgumentException("Invalid display name. Display names should include at least one space and no commas.");
        }
        if(!InputValidator.isValidEmail(email)) {
            throw new IllegalArgumentException("Invalid email. Emails should follow the format ____@___.__ and not use commas.");
        }
        if(!InputValidator.isValidPhone(phone)) {
            throw new IllegalArgumentException("Invalid phone number. Phone numbers should follow the format XXX-XXX-XXXX or XXXXXXXXXX");
        }
        Account newAccount = new Account(currentIDNumber, username, password, displayName, email, phone, profilePictureFilePath);
        allAccounts.add(newAccount);
        saveAccounts();
        return newAccount;
    }

    /**
     * Changes an account password after verifying the old password.
     *
     * @return {@code true} if the password was changed
     */
    public boolean changePassword(Account account,String oldPassword, String newPassword) {
        if(!account.getPassword().equals(oldPassword)) {
            return false;
        }
        account.setPassword(newPassword);
        saveAccounts();
        return true;
    }

    public void resetPassword(Account account, String newPassword) throws IllegalArgumentException {
        if(!InputValidator.isValidPassword(newPassword)) {
            throw new IllegalArgumentException("Invalid password. Passwords should be between 8 and 64 characters and not use commas.");
        }
        account.setPassword(newPassword);
        saveAccounts();
    }

    /** Replaces a stored account with updated account information and persists it. */
    public void editAccount(Account newAccountInfo) {
        Account accountToUpdate = findAccount(newAccountInfo.getId());
        allAccounts.set(allAccounts.indexOf(accountToUpdate), newAccountInfo);

        saveAccounts();
    }

    /** Deletes an account and unassigns any tickets assigned to an administrator. */
    public void deleteAccount(Account account) {
        allAccounts.remove(account);

        if(account instanceof AdminAccount) {
            for(Ticket ticket : ((AdminAccount) account).getAssignedTickets()) {
                ticket.setAssignedTo(null);
                ticket.setTicketStatus(Status.UNASSIGNED);
            }
        }
        saveAccounts();
    }

    /** Elevates a standard account to an administrator account. */
    public void elevateToAdmin(Account account) {
        if(account instanceof AdminAccount) {
            return;
        }
        int index = allAccounts.indexOf(account);
        allAccounts.remove(account);
        AdminAccount newAdmin = new AdminAccount(account.getId(), account.getUserName(), account.getPassword(), account.getDisplayName(), account.getEmail(), account.getPhone(), account.getProfilePictureFilePath());

        newAdmin.setTickets(account.getTickets());
        TicketManager.getInstance().relinkAccount(account, newAdmin);

        allAccounts.add(index,newAdmin);

        saveAccounts();
    }

    public void demoteToUser(Account account) {
        if(!(account instanceof AdminAccount)) {
            return;
        }
        AdminAccount admin = (AdminAccount) account;
        TicketManager tm = TicketManager.getInstance();

        for(Ticket t : new ArrayList<>(admin.getAssignedTickets())) {
            Status s = t.getTicketStatus();
            if(s == Status.INPROGRESS || s == Status.UNASSIGNED || s == Status.ON_HOLD) {
                tm.assignTicket(t, null);
            } else {
                t.setAssignedTo(null);
            }
        }

        int index = allAccounts.indexOf(account);
        allAccounts.remove(account);
        Account newUser = new Account(account.getId(), account.getUserName(), account.getPassword(), account.getDisplayName(), account.getEmail(), account.getPhone(), account.getProfilePictureFilePath());
        newUser.setTickets(account.getTickets());
        tm.relinkAccount(account, newUser);
        allAccounts.add(index, newUser);

        saveAccounts();
    }

    /**
     * Finds an account by its numeric identifier.
     *
     * @return the matching account, or {@code null} when no match exists
     */
    public Account findAccount(int id) {

        for(Account acc : allAccounts) {
            if(acc.getId() == id) {
                return acc;
            }
        }
        return null;
    }
    /**
     * Finds an account by its username.
     *
     * @return the matching account, or {@code null} when no match exists
     */
    public Account findAccount(String userName) {

        for(Account acc : allAccounts) {
            if(acc.getUserName().equalsIgnoreCase(userName)) {
                return acc;
            }
        }
        return null;
    }

    /**
     * Finds an administrator account by numeric identifier.
     *
     * @return the matching administrator, or {@code null} when no match exists
     */
    public AdminAccount findAdminAccount(int id) {

        for(Account acc : allAccounts) {
            if(acc.getId() == id && acc instanceof AdminAccount) {
                return (AdminAccount)acc;
            }
        }
        return null;
    }

    /**
     * Finds an administrator account by username.
     *
     * @return the matching administrator, or {@code null} when no match exists
     */
    public AdminAccount findAdminAccount(String userName) {

        for(Account acc : allAccounts) {
            if(acc.getUserName().equalsIgnoreCase(userName) && acc instanceof AdminAccount) {
                return (AdminAccount)acc;
            }
        }
        return null;
    }
}
