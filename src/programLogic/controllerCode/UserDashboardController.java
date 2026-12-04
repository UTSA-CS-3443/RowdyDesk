package programLogic.controllerCode;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.beans.property.SimpleStringProperty;
import javafx.event.Event;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.Alert;
import javafx.scene.control.Pagination;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import programLogic.model.Account;
import programLogic.model.AccountManager;
import programLogic.model.Status;
import programLogic.model.Ticket;
import programLogic.model.TicketManager;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles user ticket display and account-management actions.
 */
public class UserDashboardController {
    @FXML
    protected Label nameLabel;

    @FXML
    protected Label phoneLabel;

    @FXML
    protected Label emailLabel;

    // TODO ??? what this
    @FXML
    protected Label mysteryLabel;

    @FXML
    protected Button newTicketButton;

    @FXML
    protected TextField searchField;

    @FXML
    protected Label countLabel;

    @FXML
    protected TableView<Ticket> ticketsTable;

    @FXML
    protected TableColumn<Ticket, String> numberCol;

    @FXML
    protected TableColumn<Ticket, String> shortCol;

    @FXML
    protected TableColumn<Ticket, String> statusCol;

    @FXML
    protected TableColumn<Ticket, String> assignedCol;

    @FXML
    protected TableColumn<Ticket, String> createdCol;

    @FXML
    protected Pagination ticketsPagination;

    private final ObservableList<Ticket> shown = FXCollections.observableArrayList();
    private final FilteredList<Ticket> filtered = new FilteredList<>(shown);
    private TablePager<Ticket> pager;

    @FXML
    protected void initialize() {
        Account loggedIn = AccountManager.getInstance().getLoggedIn();

        nameLabel.setText(loggedIn.getDisplayName());
        phoneLabel.setText(loggedIn.getPhone());
        emailLabel.setText(loggedIn.getEmail());

        numberCol.setCellValueFactory(cell -> new SimpleStringProperty(TicketDisplay.number(cell.getValue())));
        shortCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getShortDescription()));
        statusCol.setCellValueFactory(cell -> new SimpleStringProperty(TicketDisplay.statusText(cell.getValue().getTicketStatus())));
        assignedCol.setCellValueFactory(cell -> new SimpleStringProperty(TicketDisplay.person(cell.getValue().getAssignedTo(), "Unassigned")));
        createdCol.setCellValueFactory(cell -> new SimpleStringProperty(TicketDisplay.date(cell.getValue().getTimeCreated())));

        pager = new TablePager<>(ticketsTable, ticketsPagination, filtered);

        ticketsTable.setRowFactory(table -> {
            TableRow<Ticket> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    open(row.getItem(), event);
                }
            });
            return row;
        });

        searchField.textProperty().addListener((obs, oldText, newText) -> {
            String q = newText.trim().toLowerCase();
            filtered.setPredicate(t -> q.isEmpty()
                    || contains(TicketDisplay.number(t), q)
                    || contains(t.getShortDescription(), q)
                    || contains(TicketDisplay.statusText(t.getTicketStatus()), q)
                    || contains(TicketDisplay.person(t.getAssignedTo(), "Unassigned"), q));
            pager.firstPage();
            updateCount();
        });

        ArrayList<Ticket> mine = new ArrayList<>(TicketManager.getInstance().getDraftsFor(loggedIn));
        mine.addAll(loggedIn.getTickets());
        for (Ticket t : TicketManager.getInstance().getArchivedFor(loggedIn)) {
            if (!mine.contains(t)) mine.add(t);
        }
        shown.setAll(mine);
        pager.firstPage();
        updateCount();
    }

    @FXML
    protected void onNewTicketButtonClicked(MouseEvent event) {
        UserAddTicketController controller = (UserAddTicketController)SceneSwitcher.switchScene(event, "/resources/user-add-ticket.fxml");
        //if(controller != null) controller.loadTicket(1111);
    }

    @FXML
    protected void openSelected(Event event) {
        Ticket picked = ticketsTable.getSelectionModel().getSelectedItem();
        if (picked == null) {
            new Alert(Alert.AlertType.INFORMATION, "Click a ticket in the table first.").showAndWait();
            return;
        }
        open(picked, event);
    }

    private void open(Ticket picked, Event event) {
        UserAddTicketController form = (UserAddTicketController)SceneSwitcher.switchScene(event, "/resources/user-add-ticket.fxml");
        if (form == null) return;

        if (picked.getTicketStatus() == Status.DRAFT) {
            form.loadDraft(picked);
        } else {
            form.loadTicket(picked);
        }
    }

    private boolean contains(String text, String query) {
        return text != null && text.toLowerCase().contains(query);
    }

    private void updateCount() {
        int n = filtered.size();
        countLabel.setText(n + (n == 1 ? " ticket" : " tickets"));
    }

    @FXML
    protected void onEditAccountButtonClicked(Event event) {
        SceneSwitcher.switchScene(event, "/resources/edit-account-screen.fxml");
    }


    @FXML
    protected void logoutPressed() {
        Stage stage = (Stage) nameLabel.getScene().getWindow();
        AccountManager.getInstance().logout();
        SceneSwitcher.switchScene(stage, "/resources/login-screen.fxml");
    }
}
