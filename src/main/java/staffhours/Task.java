package staffhours;

import javafx.beans.property.*;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class Task {
    private final int id;
    private final String taskName;
    private final String extRefNum;
    private final LocalDate creationDate;
    private final int workedHours;

    static DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public Task(int id, String taskName, String extRefNum, LocalDate creationDate, int workedHours) {
        this.id = id;
        this.taskName = taskName;
        this.extRefNum = extRefNum;
        this.creationDate = creationDate;
        this.workedHours = workedHours;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null) {
            return false;
        }
        if (o == this) {
            return true;
        }
        if (!(o instanceof Task)) {
            return false;
        }
        return ((Task) o).getTaskDB_id() == id;
    }

    @Override
    public String toString() {
        return taskName;
    }

    public int getTaskDB_id() {
        return id;
    }

    public String getTaskName() {
        return taskName;
    }

    public String getTaskName2() {
        return extRefNum + " | " + taskName;
    }

    public StringProperty getTaskNameProperty() {
        return new SimpleStringProperty(extRefNum + " | " + taskName);
    }

    public final ObjectProperty<LocalDate> getCreationDateProperty() {
        return new SimpleObjectProperty<LocalDate>(creationDate);
    }

    public IntegerProperty getWorkedHrsProperty() {
        return new SimpleIntegerProperty(workedHours);
    }

    public static List<Task> loadTasks(Connection con, Executor exct, LocalDate dtFltStart, LocalDate dtFltEnd, String nameFlt) {
        List<staffhours.Task> tasks = new ArrayList<>();
        try {
            Statement stmt = con.createStatement();
            String qryTmpl = "SELECT t.id, t.taskName, t.extRefNum, t.CreationDate, tsrv.worked FROM Tasks t \n" +
                    "LEFT JOIN (SELECT Task_id, sum(hr1)+sum(hr2)+sum(hr3)+sum(hr4)+sum(hr5)+sum(hr6)+sum(hr7) as worked FROM TSRecordViews group by Task_id) tsrv on (tsrv.Task_id = t.id)\n" +
                    "WHERE (t.CreationDate BETWEEN TO_DATE('%s','YYYY-MM-DD') AND TO_DATE('%s','YYYY-MM-DD')) ";
            String ds = formatter.format(dtFltStart);
            String de = formatter.format(dtFltEnd);
            String qry = String.format(qryTmpl, ds, de);
            if (exct != null) {
                qry += " AND t.executor_id = '" + exct.getId() + "'";
            }
            if (nameFlt != null) {
                qry += " AND (t.taskName LIKE '%" + nameFlt + "%' OR t.extRefNum like '%" + nameFlt + "%')";
            }
            ResultSet rs = stmt.executeQuery(qry + " ORDER BY t.ID");
            while (rs.next()) {
                tasks.add(new staffhours.Task(rs.getInt("id"), rs.getString("taskName"),
                        rs.getString("extRefNum"), Utils.toLocalDate(rs.getTimestamp("CreationDate")),
                        rs.getInt("worked")));
            }
            rs.close();
        } catch (SQLException e) {
            Utils.showErrorAndStack(e);
        }
        return tasks;
    }
}
