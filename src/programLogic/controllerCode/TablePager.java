package programLogic.controllerCode;

import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.collections.transformation.SortedList;
import javafx.scene.control.Pagination;
import javafx.scene.control.TableView;
import javafx.scene.layout.Region;

public class TablePager<T> {

    public static final double ROW_HEIGHT = 24.0;
    public static final double HEADER_HEIGHT = 26.0;
    private static final int STARTING_ROWS_PER_PAGE = 12;

    private int rowsPerPage = STARTING_ROWS_PER_PAGE;

    private final Pagination pagination;
    private final SortedList<T> sorted;
    private final ObservableList<T> currentPage = FXCollections.observableArrayList();

    public TablePager(TableView<T> table, Pagination pagination, ObservableList<T> items) {
        this.pagination = pagination;
        this.sorted = new SortedList<>(items);

        sorted.comparatorProperty().bind(table.comparatorProperty());
        table.setSortPolicy(t -> true);
        table.setFixedCellSize(ROW_HEIGHT);
        table.setItems(currentPage);

        table.heightProperty().addListener((obs, oldHeight, newHeight) -> {
            int rows = Math.max(1, (int) Math.floor((newHeight.doubleValue() - HEADER_HEIGHT) / ROW_HEIGHT));
            if (rows != rowsPerPage) {
                rowsPerPage = rows;
                update();
            }
        });

        sorted.addListener((ListChangeListener<T>) change -> update());

        pagination.setPageFactory(index -> {
            showPage(index);
            return new Region();
        });
        update();
    }

    public void firstPage() {
        pagination.setCurrentPageIndex(0);
        update();
    }

    private void update() {
        int pages = Math.max(1, (int) Math.ceil(sorted.size() / (double) rowsPerPage));
        if (pagination.getPageCount() != pages) {
            pagination.setPageCount(pages);
        }
        if (pagination.getCurrentPageIndex() >= pages) {
            pagination.setCurrentPageIndex(pages - 1);
        }
        showPage(pagination.getCurrentPageIndex());
    }

    private void showPage(int index) {
        int from = Math.min(index * rowsPerPage, sorted.size());
        int to = Math.min(from + rowsPerPage, sorted.size());
        currentPage.setAll(sorted.subList(from, to));
    }
}
