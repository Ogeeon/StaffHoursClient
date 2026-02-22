package staffhours;

import javafx.application.Platform;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.css.PseudoClass;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.ComboBoxTableCell;

import java.net.URL;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.prefs.Preferences;

public class RootPaneView implements Initializable {
    Connection connection = null;
    List<Executor> allExecutors = null;
    LocalDate currWeekStart;
//    Executor currExecutor = null;
    Executor currEmployee = null;
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    DateTimeFormatter dayFmt = DateTimeFormatter.ofPattern("dd.MM");
    private boolean isEmployeeReverting = false;
    enum Choice {YES, NO, CANCEL}
    Preferences preferences = Preferences.userNodeForPackage(RootPaneView.class);

    @FXML
    private TextField tfWeekDisplay;
    @FXML
    private Button selectPrevWeek;
    @FXML
    private Button selectNextWeek;
    @FXML
    private ComboBox<Executor> cbExecutors;
    @FXML
    private ComboBox<Executor> cbEmployees;
    @FXML
    private ToggleGroup tgTaskCrInterval;
//    @FXML
//    private ListView <Task> lvTasks;

    @FXML
    private TableView<Task> tblFltTasks;
    @FXML
    private TableColumn<Task, String> tbcFltTaskName;
    @FXML
    private TableColumn<Task, LocalDate> tbcFltTaskDate;
    @FXML
    private TableColumn<Task, Integer> tbcFltHrs;

    @FXML
    private TextField tfTaskNameFilter;
    @FXML
    private RadioButton rbDtIntervalWeek;
    @FXML
    private RadioButton rbDtIntervalMonth;
    @FXML
    private RadioButton rbDtIntervalCustom;
    @FXML
    private DatePicker dtpckStart;
    @FXML
    private DatePicker dtpckEnd;
    @FXML
    private TableView<TSRV> tblTimesheet;
    @FXML
    private TableColumn<TSRV, String> tbcTaskName;
    @FXML
    private TableColumn<TSRV, String> tbcExecutor;
    @FXML
    private TableColumn<TSRV, Integer> tbcHr1;
    @FXML
    private TableColumn<TSRV, Integer> tbcHr2;
    @FXML
    private TableColumn<TSRV, Integer> tbcHr3;
    @FXML
    private TableColumn<TSRV, Integer> tbcHr4;
    @FXML
    private TableColumn<TSRV, Integer> tbcHr5;
    @FXML
    private TableColumn<TSRV, Integer> tbcHr6;
    @FXML
    private TableColumn<TSRV, Integer> tbcHr7;
    @FXML
    private Button btnCloneRow;
    @FXML
    private Button btnRemoveRow;
    @FXML
    private Button btnAddRow;
    @FXML
    private Button btnRevert;
    @FXML
    private Button btnSave;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        currWeekStart = Utils.getStartOfWeek(LocalDate.now(ZoneId.systemDefault()));
//        currWeekStart = Utils.getStartOfWeek(LocalDate.now(ZoneId.systemDefault())).minusWeeks(1);
        cbExecutors.getSelectionModel().selectedItemProperty()
                .addListener((observable, oldValue, newValue) -> {
                    if (newValue != null) {
                        handleSelectExecutor();
                    }
                });
        cbEmployees.getSelectionModel().selectedItemProperty()
                .addListener((observable, oldValue, newValue) -> {
                    if (newValue != null) {
                        handleSelectEmployee(oldValue);
                    }
                });
        LocalDate d = LocalDate.now(ZoneId.systemDefault());
        dtpckEnd.setValue(d);
        dtpckEnd.focusedProperty().addListener((ObservableValue<? extends Boolean> observable, Boolean oldValue, Boolean newValue) -> {
            if (newValue) { Platform.runLater(() -> dtpckEnd.getEditor().selectAll());}
        });
        dtpckStart.setValue(d.minusMonths(4));
        dtpckStart.focusedProperty().addListener((ObservableValue<? extends Boolean> observable, Boolean oldValue, Boolean newValue) -> {
            if (newValue) { Platform.runLater(() -> dtpckStart.getEditor().selectAll());}
        });
        showCurrWeek();
        String intervalChoice = preferences.get("dt_interval", "w");
        switch (intervalChoice) {
            case "w": rbDtIntervalWeek.setSelected(true); break;
            case "m": rbDtIntervalMonth.setSelected(true); break;
            case "c": rbDtIntervalCustom.setSelected(true);
                        dtpckStart.setDisable(false);
                        dtpckEnd.setDisable(false);
                        break;
        }
//        btnCloneRow.setTooltip(new Tooltip("Скопировать выделенную строку в текущую неделю"));
//        btnRemoveRow.setTooltip(new Tooltip("Удалить выделенную строку"));
//        tblFltTasks.setTooltip(new Tooltip("Выполните двойной щелчок по заявке для добавления строки с ней в таблицу трудозатрат"));
        tblFltTasks.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
        tblFltTasks.getSelectionModel().setCellSelectionEnabled(true);
        tblFltTasks.setPlaceholder(new Label("Нет данных"));
        final PseudoClass tasksTblPseudoClass = PseudoClass.getPseudoClass("tasks-table");
        tblFltTasks.setRowFactory( tv -> {
            TableRow<Task> row = new TableRow<Task>() {
                    @Override protected void updateItem(Task task, boolean b) {
                        super.updateItem(task, b);
                        pseudoClassStateChanged(tasksTblPseudoClass, true);
                    }
                };
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && (!row.isEmpty())) {
                    addTaskToTSRV(row.getItem());
                }
            });
            return row;
        });

        tbcFltTaskName.setCellValueFactory(cellData -> cellData.getValue().getTaskNameProperty());
        tbcFltTaskDate.setCellValueFactory(cellData -> cellData.getValue().getCreationDateProperty());
        tbcFltTaskDate.setCellFactory(column -> new TableCell<Task, LocalDate>() {
            private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");
            @Override
            protected void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                if(empty) {
                    setText(null);
                }
                else {
                    setText(formatter.format(item));
                }
            }
        });
        tbcFltTaskDate.setStyle("-fx-alignment: CENTER;");
        tbcFltHrs.setCellValueFactory(cellData -> cellData.getValue().getWorkedHrsProperty().asObject());
        tbcFltHrs.setStyle("-fx-alignment: CENTER;");

        tblTimesheet.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
        tblTimesheet.getSelectionModel().setCellSelectionEnabled(true);
        tblTimesheet.setOnKeyPressed(event -> {
            if (event.getCode().isDigitKey()) {
                // JavaFX's getFocusedCell() returns raw TablePosition; cast is safe since tblTimesheet is TableView<TSRV>
                @SuppressWarnings("unchecked")
                TablePosition<TSRV, ?> focusedCell = (TablePosition<TSRV, ?>) tblTimesheet.getFocusModel().getFocusedCell();
                if (focusedCell != null) {
                    tblTimesheet.edit(focusedCell.getRow(), focusedCell.getTableColumn());
                }
            }
        });
        tblTimesheet.setPlaceholder(new Label("Нет данных"));
        tblTimesheet.setRowFactory( tv -> {
            TableRow<TSRV> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && (row.isEmpty())) {
                    addEmptyTSRV();
                }
            });
            return row;
        });

        tbcExecutor.setCellValueFactory(cellData -> cellData.getValue().getExecutorProperty());
        tbcExecutor.setOnEditCommit(t ->{
                if (isDuplicateSafeExecutor(t.getTableView().getItems().get(t.getTablePosition().getRow()).getTask(), t.getNewValue())) {
                    t.getTableView().getItems().get(t.getTablePosition().getRow()).setExecutor(
                            allExecutors.stream().filter(executor -> t.getNewValue().equals(executor.getFio())).findFirst().orElse(null)
                    );
                }
                    handleEditedState();
                }
        );
        tbcTaskName.setCellValueFactory(cellData -> cellData.getValue().getTaskNameProperty());
        tbcTaskName.setOnEditCommit(t ->{
                if (isDuplicateSafeTask(t.getTableView().getItems().get(t.getTablePosition().getRow()).getExecutor(), t.getNewValue())) {
                        t.getTableView().getItems().get(t.getTablePosition().getRow()).setTask(
                                tblFltTasks.getItems().stream().filter(task -> t.getNewValue().equals(task.getTaskName2())).findFirst().orElse(null)
                        );
                }
                    handleEditedState();
                }
        );

        tbcHr1.setCellValueFactory(cellData -> cellData.getValue().getTaskHr1Property().asObject());
        tbcHr1.setStyle("-fx-alignment: CENTER;");
        tbcHr1.setCellFactory(column -> EditCell.createIntegerEditCell());
        tbcHr1.setOnEditCommit(t ->
                {t.getTableView().getItems().get(t.getTablePosition().getRow()).setTaskHr1(t.getNewValue());
                    handleEditedState();
                }
        );
        tbcHr2.setCellValueFactory(cellData -> cellData.getValue().getTaskHr2Property().asObject());
        tbcHr2.setStyle("-fx-alignment: CENTER;");
        tbcHr2.setCellFactory(column -> EditCell.createIntegerEditCell());
        tbcHr2.setOnEditCommit(t ->
                {t.getTableView().getItems().get(t.getTablePosition().getRow()).setTaskHr2(t.getNewValue());
                    handleEditedState();
                }
        );
        tbcHr3.setCellValueFactory(cellData -> cellData.getValue().getTaskHr3Property().asObject());
        tbcHr3.setStyle("-fx-alignment: CENTER;");
        tbcHr3.setCellFactory(column -> EditCell.createIntegerEditCell());
        tbcHr3.setOnEditCommit(t ->
                {t.getTableView().getItems().get(t.getTablePosition().getRow()).setTaskHr3(t.getNewValue());
                    handleEditedState();
                }
        );
        tbcHr4.setCellValueFactory(cellData -> cellData.getValue().getTaskHr4Property().asObject());
        tbcHr4.setStyle("-fx-alignment: CENTER;");
        tbcHr4.setCellFactory(column -> EditCell.createIntegerEditCell());
        tbcHr4.setOnEditCommit(t ->
                {t.getTableView().getItems().get(t.getTablePosition().getRow()).setTaskHr4(t.getNewValue());
                    handleEditedState();
                }
        );
        tbcHr5.setCellValueFactory(cellData -> cellData.getValue().getTaskHr5Property().asObject());
        tbcHr5.setStyle("-fx-alignment: CENTER;");
        tbcHr5.setCellFactory(column -> EditCell.createIntegerEditCell());
        tbcHr5.setOnEditCommit(t ->
                {t.getTableView().getItems().get(t.getTablePosition().getRow()).setTaskHr5(t.getNewValue());
                    handleEditedState();
                }
        );
        tbcHr6.setCellValueFactory(cellData -> cellData.getValue().getTaskHr6Property().asObject());
        tbcHr6.setStyle("-fx-alignment: CENTER;");
        tbcHr6.setCellFactory(column -> EditCell.createIntegerEditCell());
        tbcHr6.setOnEditCommit(t ->
                {t.getTableView().getItems().get(t.getTablePosition().getRow()).setTaskHr6(t.getNewValue());
                    handleEditedState();
                }
        );
        tbcHr7.setCellValueFactory(cellData -> cellData.getValue().getTaskHr7Property().asObject());
        tbcHr7.setStyle("-fx-alignment: CENTER;");
        tbcHr7.setCellFactory(column -> EditCell.createIntegerEditCell());
        tbcHr7.setOnEditCommit(t ->
                {t.getTableView().getItems().get(t.getTablePosition().getRow()).setTaskHr7(t.getNewValue());
                    handleEditedState();
                }
        );
    }

    public boolean connect() {
        try {
            Class.forName("oracle.jdbc.driver.OracleDriver");
        } catch (ClassNotFoundException e) {
            Utils.showErrorAndStack(e);
            return false;
        }
        try {
//            Locale.setDefault(Locale.forLanguageTag("ru-RU"));
            Locale.setDefault(Locale.ENGLISH);
            String host = System.getenv("STAFFHOURS_DB_HOST");
            String service = System.getenv("STAFFHOURS_DB_SERVICE");
            String login = System.getenv("STAFFHOURS_DB_USER");
            String password = System.getenv("STAFFHOURS_DB_PASSWORD");
            String connStr = String.format("jdbc:oracle:thin:@%s:1521:%s", host, service);
            connection = DriverManager.getConnection(connStr, login, password);
            Locale.setDefault(Locale.forLanguageTag("ru-RU"));
        } catch (SQLException e) {
            Utils.showErrorAndStack(e);
            return false;
        }
        if (connection == null) {
            Utils.showError("Не удалось подключиться к БД.");
            return false;
        }
        return true;
    }

    public boolean loadExecutors() {
        allExecutors = Executor.loadExecutors(connection);
        if (allExecutors.isEmpty()) {
            Utils.showError("Не удалось получить список исполнителей.\nДальнейшая работа невозможна.");
            return false;
        }
        ObservableList<Executor> executorsData = FXCollections.observableArrayList();
        Executor everyExecutor = new Executor(0, "(Все)", "");
        executorsData.add(everyExecutor);
        executorsData.addAll(allExecutors);
        cbExecutors.setItems(executorsData);
        cbEmployees.setItems(executorsData);
        String loggedUser = System.getProperty("user.name").toLowerCase();
        System.out.println("Logged user is [" + loggedUser + "]");
        currEmployee = allExecutors.stream().filter(
                executor -> executor.getLogin() != null && loggedUser.equals(executor.getLogin().trim())
        ).findFirst().orElse(null);
        if (currEmployee != null) {
            cbExecutors.getSelectionModel().select(currEmployee);
            cbEmployees.getSelectionModel().select(currEmployee);
        } else {
            cbExecutors.getSelectionModel().select(everyExecutor);
            cbEmployees.getSelectionModel().select(everyExecutor);
        }
        return true;
    }

    public boolean loadTasks() {
        String taskNameFlt = tfTaskNameFilter.getText();
        if (taskNameFlt.length() == 0) {
            taskNameFlt = null;
        }
        LocalDate ds = null;
        LocalDate de = null;
        if (rbDtIntervalWeek.isSelected()) {
            de = LocalDate.now(ZoneId.systemDefault());
            ds = de.minusWeeks(1);
        }
        if (rbDtIntervalMonth.isSelected()) {
            de = LocalDate.now(ZoneId.systemDefault());
            ds = de.minusMonths(1);
        }
        if (rbDtIntervalCustom.isSelected()) {
            ds = dtpckStart.getValue();
            de = dtpckEnd.getValue();
        }
        Executor exFlt = cbExecutors.getSelectionModel().getSelectedItem().getId() == 0 ? null : cbExecutors.getSelectionModel().getSelectedItem();
        List<staffhours.Task> filteredTasks = Task.loadTasks(connection, exFlt, ds, de, taskNameFlt);
        ObservableList<Task> tasksData = FXCollections.observableArrayList();
        tasksData.addAll(filteredTasks);
        tblFltTasks.setItems(tasksData);
        tblFltTasks.refresh();

        List<String> taskNames = new ArrayList<>();
        filteredTasks.forEach(t -> taskNames.add(t.getTaskName2()));
        tbcTaskName.setCellFactory(ComboBoxTableCell.forTableColumn(FXCollections.observableArrayList(taskNames)));
        return true;
    }

    public void loadTSRVs() {
        Executor emplFlt = cbEmployees.getSelectionModel().getSelectedItem().getId() == 0 ? null : cbEmployees.getSelectionModel().getSelectedItem();
        List<TSRV> allTSRVs = TSRV.loadTSRVs(connection, emplFlt, currWeekStart);
        ObservableList<TSRV> TSRVData = FXCollections.observableArrayList();
        TSRVData.addAll(allTSRVs);
        tblTimesheet.setItems(TSRVData);
        tbcHr1.setText("Пн " + dayFmt.format(currWeekStart));
        tbcHr2.setText("Вт " + dayFmt.format(currWeekStart.plusDays(1)));
        tbcHr3.setText("Ср " + dayFmt.format(currWeekStart.plusDays(2)));
        tbcHr4.setText("Чт " + dayFmt.format(currWeekStart.plusDays(3)));
        tbcHr5.setText("Пт " + dayFmt.format(currWeekStart.plusDays(4)));
        tbcHr6.setText("Сб " + dayFmt.format(currWeekStart.plusDays(5)));
        tbcHr7.setText("Вс " + dayFmt.format(currWeekStart.plusDays(6)));

        List<String> execNames = new ArrayList<>();
        allExecutors.forEach(t -> execNames.add(t.getFio()));
        tbcExecutor.setCellFactory(ComboBoxTableCell.forTableColumn(FXCollections.observableArrayList(execNames)));

        List<String> taskNames = new ArrayList<>();
        tblFltTasks.getItems().forEach(t -> taskNames.add(t.getTaskName2()));
        tbcTaskName.setCellFactory(ComboBoxTableCell.forTableColumn(FXCollections.observableArrayList(taskNames)));
    }

    private void showCurrWeek() {
        tfWeekDisplay.setText(formatter.format(currWeekStart) + " - " + formatter.format(Utils.getEndOfWeek(currWeekStart)));
    }

    @FXML
    private void handleSelectPrevWeek() {
        if (haveDirtyTSRVs()) {
            Choice choice = confirmSave();
            if (choice == Choice.CANCEL)
                return;
            if (choice == Choice.YES) {
                if (canSave()) {
                    saveData();
                    if (!haveDirtyTSRVs()) {
                        btnRevert.setDisable(true);
                        btnSave.setDisable(true);
                    } else {
                        Alert alert = new Alert(Alert.AlertType.ERROR);
                        alert.setHeaderText("Ошибка при сохранении данных.");
                        alert.setTitle("Ошибка");
                        alert.showAndWait();
                    }
                } else {
                    return;
                }
            }
        }
        currWeekStart = currWeekStart.minusDays(7);
        showCurrWeek();
        loadTSRVs();
        btnRevert.setDisable(true);
        btnSave.setDisable(true);
    }

    @FXML
    private void handleSelectNextWeek() {
        if (haveDirtyTSRVs()) {
            Choice choice = confirmSave();
            if (choice == Choice.CANCEL)
                return;
            if (choice == Choice.YES) {
                if (canSave()) {
                    saveData();
                    if (!haveDirtyTSRVs()) {
                        btnRevert.setDisable(true);
                        btnSave.setDisable(true);
                    } else {
                        Alert alert = new Alert(Alert.AlertType.ERROR);
                        alert.setHeaderText("Ошибка при сохранении данных.");
                        alert.setTitle("Ошибка");
                        alert.showAndWait();
                    }
                } else {
                    return;
                }
            }
        }
        currWeekStart = currWeekStart.plusDays(7);
        showCurrWeek();
        loadTSRVs();
        btnRevert.setDisable(true);
        btnSave.setDisable(true);
    }

    @FXML
    private void handleTaskNameFilterChange() {
        loadTasks();
    }

    @FXML
    private void handleChangeDateFilter() {
        String p = rbDtIntervalWeek.isSelected() ? "w" : (rbDtIntervalMonth.isSelected() ? "m" : "c");
        preferences.put("dt_interval", p);
        dtpckStart.setDisable(!rbDtIntervalCustom.isSelected());
        dtpckEnd.setDisable(!rbDtIntervalCustom.isSelected());
        loadTasks();
    }

    private void handleSelectExecutor() {
        loadTasks();
    }

    private void handleSelectEmployee(Executor oldValue) {
        if (isEmployeeReverting) {
            isEmployeeReverting = false;
            return;
        }

        if (haveDirtyTSRVs()) {
            Choice choice = confirmSave();
            if (choice == Choice.CANCEL) {
                isEmployeeReverting = true;
                Platform.runLater(() -> cbEmployees.getSelectionModel().select(oldValue));
                return;
            }
            if (choice == Choice.YES) {
                if (canSave()) {
                    saveData();
                    if (!haveDirtyTSRVs()) {
                        btnRevert.setDisable(true);
                        btnSave.setDisable(true);
                    } else {
                        Alert alert = new Alert(Alert.AlertType.ERROR);
                        alert.setHeaderText("Ошибка при сохранении данных.");
                        alert.setTitle("Ошибка");
                        alert.showAndWait();
                    }
                } else {
                    isEmployeeReverting = true;
                    Platform.runLater(() -> cbEmployees.getSelectionModel().select(oldValue));
                    return;
                }
            }
        }
        if (cbEmployees.getValue().getFio().equals("(Все)")) {
            currEmployee = null;
        } else {
            currEmployee = cbEmployees.getValue();
        }
        loadTSRVs();
    }

    @FXML
    private void handleEditedState() {
        btnRevert.setDisable(false);
        btnSave.setDisable(false);
        tblTimesheet.refresh();
        tblTimesheet.requestFocus();
    }

    @FXML
    private void handleRevertClick() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Подтверждение");
        alert.setHeaderText("Действительно вернуться к сохранённым в БД данным?");
        ButtonType btnYes = new ButtonType("Да");
        ButtonType btnNo = new ButtonType("Нет");
        alert.getButtonTypes().setAll(btnYes, btnNo);
        ((Button) alert.getDialogPane().lookupButton(btnYes)).setDefaultButton(false);
        ((Button) alert.getDialogPane().lookupButton(btnNo)).setDefaultButton(true);
        Optional<ButtonType> result = alert.showAndWait();
        if (result.get() == btnYes) {
            loadTSRVs();
            btnRevert.setDisable(true);
            btnSave.setDisable(true);
        }
    }

    @FXML
    private void handleSaveClick() {
        if (canSave()) {
            saveData();
            if (!haveDirtyTSRVs()) {
                btnRevert.setDisable(true);
                btnSave.setDisable(true);
                loadTSRVs();
            }
        }
    }

    public boolean haveDirtyTSRVs() {
        boolean result = true;
        for(TSRV rec: tblTimesheet.getItems()) {
            result = result && !rec.getIsDirty();
        }
        return !result;
    }

    private boolean canSave() {
        HashMap<Integer, int[]> hours = new HashMap<>();
        for(TSRV rec: tblTimesheet.getItems()) {
            if (rec.getExecutor() == null) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setHeaderText("Сохранение невозможно, т.к. у записи трудозатрат по заявке\n\"" + rec.getTask().getTaskName() + "\"\nотсутствует исполнитель.");
                alert.setTitle("Ошибка");
                alert.showAndWait();
                return false;
            }
            if (rec.getTask() == null) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setHeaderText("Сохранение невозможно, т.к. в таблице трудозатрат присутствует запись без заявки.");
                alert.setTitle("Ошибка");
                alert.showAndWait();
                return false;
            }
            if (!hours.containsKey(rec.getExecutor().getId()))
                hours.put(rec.getExecutor().getId(), new int[7]);
            for (int i = 0; i < 7; i++) {
                hours.get(rec.getExecutor().getId())[i] += rec.getHrs()[i];
            }
        }
        Set<Integer> keys = hours.keySet();
        for(Integer key: keys) {
            Executor ex = allExecutors.stream().filter(executor -> executor.getId() == key).findFirst().orElse(null);
            if (ex == null)
                continue;
            for (int i = 0; i < 7; i++) {
                if (hours.get(key)[i] > 24) {
                    Alert alert = new Alert(Alert.AlertType.ERROR);
                    alert.setHeaderText("По исполнителю " + ex.getFio() + " суммарное количество часов за " + Utils.getDayName(i) + " превышает 24.\nСохранение невозможно.");
                    alert.setTitle("Неверный ввод");
                    alert.showAndWait();
                    return false;
                }
            }
        }
        return true;
    }

    private void saveData() {
        tblTimesheet.getItems().forEach(t -> t.persist(connection));
    }

    private void addTaskToTSRV(Task task) {
        Executor targetEmployee;
        if (currEmployee != null)
            targetEmployee = currEmployee;
        else {
            String loggedUser = System.getProperty("user.name").toLowerCase();
            targetEmployee = allExecutors.stream().filter(executor -> executor.getLogin() != null && loggedUser.equals(executor.getLogin().trim())).findFirst().orElse(null);
        }
        TSRV withThisTask = null;
        for (TSRV t: tblTimesheet.getItems()) {
            if (t.getTask() == null || t.getExecutor() == null)
                continue;
            if (t.getTask().getTaskDB_id() == task.getTaskDB_id() && t.getExecutor().equals(targetEmployee)) {
                withThisTask = t;
                break;
            }
        }
        if (withThisTask != null) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setHeaderText("В таблице трудозатрат уже есть запись о работе указанного исполнителя над этой заявкой.");
            alert.setTitle("Ошибка");
            alert.showAndWait();
            return;
        }
        TSRV rec = new TSRV(0, targetEmployee, task, new int[7], currWeekStart);
        rec.setDirty(true);
        tblTimesheet.getItems().add(rec);
        handleEditedState();
        if (targetEmployee == null) {
            tblTimesheet.getSelectionModel().select(tblTimesheet.getItems().size()-1, tbcExecutor);
        } else {
            tblTimesheet.getSelectionModel().select(tblTimesheet.getItems().size()-1, tbcHr1);
        }
    }

    @FXML
    private void addEmptyTSRV() {
        Executor targetEmployee;
        if (currEmployee != null)
            targetEmployee = currEmployee;
        else {
            String loggedUser = System.getProperty("user.name").toLowerCase();
            targetEmployee = allExecutors.stream().filter(executor -> executor.getLogin() != null && loggedUser.equals(executor.getLogin().trim())).findFirst().orElse(null);
        }
        TSRV rec = new TSRV(0, targetEmployee, null, new int[7], currWeekStart);
        rec.setDirty(true);
        tblTimesheet.getItems().add(rec);
        handleEditedState();
        if (targetEmployee == null) {
            tblTimesheet.getSelectionModel().select(tblTimesheet.getItems().size()-1, tbcExecutor);
        } else {
            tblTimesheet.getSelectionModel().select(tblTimesheet.getItems().size()-1, tbcTaskName);
        }
    }

    private boolean confirmDelete(TSRV target) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Подтверждение");
        StringBuilder sb = new StringBuilder();
        sb.append("Действительно удалить запись о трудозатратах");
        if (target.getExecutor() != null) {
            sb.append(" исполнителя ");
            sb.append(target.getExecutor().getFio());
        }
        if (target.getTask() != null) {
            sb.append(" по заявке\n\"");
            sb.append(target.getTask().getTaskName());
            sb.append("\"");
        }
        sb.append("? Отмена этого действия невозможна.");
        alert.setHeaderText(sb.toString());
        ButtonType btnYes = new ButtonType("Да");
        ButtonType btnNo = new ButtonType("Нет");
        alert.getButtonTypes().setAll(btnYes, btnNo);
        ((Button) alert.getDialogPane().lookupButton(btnYes)).setDefaultButton(false);
        ((Button) alert.getDialogPane().lookupButton(btnNo)).setDefaultButton(true);
        Optional<ButtonType> result = alert.showAndWait();
        return (result.get() == btnYes);
    }

    private Choice confirmSave() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Подтверждение");
        StringBuilder sb = new StringBuilder();
        alert.setHeaderText("В таблице трудозатрат есть несохраненные изменения.\nПеред выполнением запрошенного действия их требуется сохранить.\n" +
                "Выполнить сохранение?");
        ButtonType btnYes = new ButtonType("Да");
        ButtonType btnNo = new ButtonType("Нет");
        ButtonType btnCancel = new ButtonType("Отмена");
        alert.getButtonTypes().setAll(btnYes, btnNo, btnCancel);
        ((Button) alert.getDialogPane().lookupButton(btnYes)).setDefaultButton(false);
        ((Button) alert.getDialogPane().lookupButton(btnNo)).setDefaultButton(false);
        ((Button) alert.getDialogPane().lookupButton(btnCancel)).setDefaultButton(true);
        Optional<ButtonType> result = alert.showAndWait();
        if (result.get() == btnYes)
            return Choice.YES;
        if (result.get() == btnNo)
            return Choice.NO;
        return Choice.CANCEL;
    }

    private boolean isDuplicateSafeExecutor(Task task, String value) {
        Executor newExecutor = allExecutors.stream().filter(executor -> value.equals(executor.getFio())).findFirst().orElse(null);
        if (task == null || newExecutor == null)
            return true;
        for (TSRV t: tblTimesheet.getItems()) {
            if (t.getTask() == null || t.getExecutor() == null)
                continue;
            if (t.getTask().getTaskDB_id() == task.getTaskDB_id() && t.getExecutor().equals(newExecutor)) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setHeaderText("В таблице трудозатрат уже есть запись о работе указанного исполнителя над этой заявкой.");
                alert.setTitle("Ошибка");
                alert.showAndWait();
                return false;
            }
        }
        return true;
    }

    private boolean isDuplicateSafeTask(Executor exct, String value) {
        Task newTask = tblFltTasks.getItems().stream().filter(task -> value.equals(task.getTaskName2())).findFirst().orElse(null);
        if (exct == null || newTask == null)
            return true;
        for (TSRV t: tblTimesheet.getItems()) {
            if (t.getTask() == null || t.getExecutor() == null)
                continue;
            if (t.getTask().getTaskDB_id() == newTask.getTaskDB_id() && t.getExecutor().equals(exct)) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setHeaderText("В таблице трудозатрат уже есть запись о работе указанного исполнителя над этой заявкой.");
                alert.setTitle("Ошибка");
                alert.showAndWait();
                return false;
            }
        }
        return true;
    }

    @FXML
    private void handleCloneRowClick() {
        TSRV target = tblTimesheet.getSelectionModel().getSelectedItem();
        if (target == null) {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setHeaderText("Для копирования выделите строку таблицы.");
            alert.setTitle("Нечего копировать");
            alert.showAndWait();
            return;
        }
        LocalDate targetWeekStart = Utils.getStartOfWeek(LocalDate.now(ZoneId.systemDefault()));
        if (targetWeekStart.equals(target.getStartDate())) {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setHeaderText("Отображаемая неделя является текущей.");
            alert.setTitle("Копирование невозможно");
            alert.showAndWait();
            return;
        }
        TSRV rec = new TSRV(0, target.getExecutor(), target.getTask(), new int[7], targetWeekStart);
        rec.setDirty(true);
        rec.persist(connection);
        currWeekStart = targetWeekStart;
        showCurrWeek();
        loadTSRVs();
        btnRevert.setDisable(true);
        btnSave.setDisable(true);
        tblTimesheet.getSelectionModel().select(tblTimesheet.getItems().size()-1, tbcHr1);
        tblTimesheet.requestFocus();
    }

    @FXML
    private void handleRemoveRowClick() {
        TSRV target = tblTimesheet.getSelectionModel().getSelectedItem();
        if (target == null) {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setHeaderText("Для удаления выделите строку таблицы.");
            alert.setTitle("Нечего удалять");
            alert.showAndWait();
            return;
        }
        if (!confirmDelete(target))
            return;
        if (target.getID() == 0) {
            tblTimesheet.getItems().remove(target);
            if (!haveDirtyTSRVs()) {
                btnRevert.setDisable(true);
                btnSave.setDisable(true);
            }
        } else {
            target.deleteRecord(connection);
            btnRevert.setDisable(true);
            btnSave.setDisable(true);
            loadTSRVs();
        }
    }
}