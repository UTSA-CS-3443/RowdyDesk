package programLogic.controllerCode;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.Event;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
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
    protected ListView<String> ticketsListView;

    @FXML
    protected Pagination ticketsPagination;

    private ArrayList<Ticket> shown = new ArrayList<>();

    @FXML
    protected void initialize() {
        Account loggedIn = AccountManager.getInstance().getLoggedIn();

        nameLabel.setText(loggedIn.getDisplayName());
        phoneLabel.setText(loggedIn.getPhone());
        emailLabel.setText(loggedIn.getEmail());

        shown = new ArrayList<>(TicketManager.getInstance().getDraftsFor(loggedIn));
        shown.addAll(loggedIn.getTickets());

        ticketsPagination.setPageCount(Math.max(1, (int)Math.ceil(shown.size() / 12.0)));
        ticketsPagination.setPageFactory(page -> {
            List<Ticket> slice = shown.subList(Math.min(page * 12, shown.size()), Math.min(page * 12 + 12, shown.size()));
            ticketsListView.setItems(FXCollections.observableArrayList(
                    slice.stream()
                            .map(t -> String.format("#%s   %s   [%s]", Ticket.formatNumber(t.getId()), t.getShortDescription(), t.getTicketStatus()))
                            .toList()));
            return ticketsListView;
        });
    }

    @FXML
    protected void onNewTicketButtonClicked(MouseEvent event) {
        UserAddTicketController controller = (UserAddTicketController)SceneSwitcher.switchScene(event, "/resources/user-add-ticket.fxml");
        //if(controller != null) controller.loadTicket(1111);
    }

    @FXML
    protected void onTicketsListViewClicked(MouseEvent event) {
        int row = ticketsListView.getSelectionModel().getSelectedIndex();
        if (event.getClickCount() != 2 || row < 0) return;

        Ticket picked = shown.get(ticketsPagination.getCurrentPageIndex() * 12 + row);

        UserAddTicketController form = (UserAddTicketController)SceneSwitcher.switchScene(event, "/resources/user-add-ticket.fxml");
        if (form == null) return;

        if (picked.getTicketStatus() == Status.DRAFT) {
            form.loadDraft(picked);
        } else {
            form.loadTicket(picked.getId());
        }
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
