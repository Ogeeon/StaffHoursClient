package staffhours;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TSRV {
    private final int ID;
    private  Executor executor;
    private Task task;
    private final int[] hrs;
    private final LocalDate startDate;
    private boolean isDirty;

    public TSRV(int id, Executor executor, Task task, int[] hrs, LocalDate startDate) {
        ID = id;
        this.executor = executor;
        this.task = task;
        this.hrs = hrs;
        this.startDate = startDate;
        this.isDirty = false;
    }

    private int checkHours(int input) {
        if (input < 0) {
            return 0;
        }
        return Math.min(input, 24);
    }

    public StringProperty getExecutorProperty() {
        if (executor != null)
            return new SimpleStringProperty(executor.getFio());
        else
            return new SimpleStringProperty("");
    }

    public StringProperty getTaskNameProperty() {
        if (task != null)
            return new SimpleStringProperty(task.getTaskName2());
        else
            return new SimpleStringProperty("");
    }

    public IntegerProperty getTaskHr1Property() {
        return new SimpleIntegerProperty(hrs[0]);
    }

    public IntegerProperty getTaskHr2Property() {
        return new SimpleIntegerProperty(hrs[1]);
    }

    public IntegerProperty getTaskHr3Property() {
        return new SimpleIntegerProperty(hrs[2]);
    }

    public IntegerProperty getTaskHr4Property() {
        return new SimpleIntegerProperty(hrs[3]);
    }

    public IntegerProperty getTaskHr5Property() {
        return new SimpleIntegerProperty(hrs[4]);
    }

    public IntegerProperty getTaskHr6Property() {
        return new SimpleIntegerProperty(hrs[5]);
    }

    public IntegerProperty getTaskHr7Property() {
        return new SimpleIntegerProperty(hrs[6]);
    }

    public int getID() {
        return ID;
    }

    public void setExecutor(Executor newExecutor) {
        executor = newExecutor;
        isDirty = true;
    }

    public Executor getExecutor() {
        return executor;
    }

    public void setTask(Task newTask) {
        task = newTask;
        isDirty = true;
    }

    public Task getTask() {
        return task;
    }

    public void setTaskHr1(int hr) {
        hrs[0] = checkHours(hr);
        isDirty = true;
    }

    public void setTaskHr2(int hr) {
        hrs[1] = checkHours(hr);
        isDirty = true;
    }

    public void setTaskHr3(int hr) {
        hrs[2] = checkHours(hr);
        isDirty = true;
    }

    public void setTaskHr4(int hr) {
        hrs[3] = checkHours(hr);
        isDirty = true;
    }

    public void setTaskHr5(int hr) {
        hrs[4] = checkHours(hr);
        isDirty = true;
    }

    public void setTaskHr6(int hr) {
        hrs[5] = checkHours(hr);
        isDirty = true;
    }

    public void setTaskHr7(int hr) {
        hrs[6] = checkHours(hr);
        isDirty = true;
    }

    public int[] getHrs() {
        return hrs;
    }

    public void setDirty(boolean dirty) {
        isDirty = dirty;
    }

    public boolean getIsDirty() {
        return isDirty;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void persist(Connection con) {
        if (!isDirty)
            return;
        if (ID != 0)
            updateRecord(con);
        else
            insertRecord(con);
    }

    private void insertRecord(Connection con) {
        String qry = "INSERT INTO TSRecordViews " +
                "(hr1, hr2, hr3, hr4, hr5, hr6, hr7, dat1, dat2, dat3, dat4, dat5, dat6, dat7, Task_id, User_id)" +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try(PreparedStatement pstmt = con.prepareStatement(qry)) {
            pstmt.setInt(1, hrs[0]);
            pstmt.setInt(2, hrs[1]);
            pstmt.setInt(3, hrs[2]);
            pstmt.setInt(4, hrs[3]);
            pstmt.setInt(5, hrs[4]);
            pstmt.setInt(6, hrs[5]);
            pstmt.setInt(7, hrs[6]);
            pstmt.setDate(8, new java.sql.Date(Utils.fromLocalDate(startDate).getTime()));
            pstmt.setDate(9, new java.sql.Date(Utils.fromLocalDate(startDate.plusDays(1)).getTime()));
            pstmt.setDate(10, new java.sql.Date(Utils.fromLocalDate(startDate.plusDays(2)).getTime()));
            pstmt.setDate(11, new java.sql.Date(Utils.fromLocalDate(startDate.plusDays(3)).getTime()));
            pstmt.setDate(12, new java.sql.Date(Utils.fromLocalDate(startDate.plusDays(4)).getTime()));
            pstmt.setDate(13, new java.sql.Date(Utils.fromLocalDate(startDate.plusDays(5)).getTime()));
            pstmt.setDate(14, new java.sql.Date(Utils.fromLocalDate(startDate.plusDays(6)).getTime()));
            pstmt.setInt(15, task.getTaskDB_id());
            pstmt.setInt(16, executor.getId());
            int r = pstmt.executeUpdate();
            if (r == 1)
                isDirty = false;
        } catch (SQLException e) {
            Utils.showErrorAndStack(e);
        }
    }

    private void updateRecord(Connection con) {
        String qry = "UPDATE TSRecordViews SET " +
                "hr1=?, hr2=?, hr3=?, hr4=?, hr5=?, hr6=?, hr7=?, dat1=?, dat2=?, dat3=?, dat4=?, dat5=?, dat6=?, dat7=?, Task_id=?, User_id=?" +
                " WHERE id=?";
        try(PreparedStatement pstmt = con.prepareStatement(qry)) {
            pstmt.setInt(1, hrs[0]);
            pstmt.setInt(2, hrs[1]);
            pstmt.setInt(3, hrs[2]);
            pstmt.setInt(4, hrs[3]);
            pstmt.setInt(5, hrs[4]);
            pstmt.setInt(6, hrs[5]);
            pstmt.setInt(7, hrs[6]);
            pstmt.setDate(8, new java.sql.Date(Utils.fromLocalDate(startDate).getTime()));
            pstmt.setDate(9, new java.sql.Date(Utils.fromLocalDate(startDate.plusDays(1)).getTime()));
            pstmt.setDate(10, new java.sql.Date(Utils.fromLocalDate(startDate.plusDays(2)).getTime()));
            pstmt.setDate(11, new java.sql.Date(Utils.fromLocalDate(startDate.plusDays(3)).getTime()));
            pstmt.setDate(12, new java.sql.Date(Utils.fromLocalDate(startDate.plusDays(4)).getTime()));
            pstmt.setDate(13, new java.sql.Date(Utils.fromLocalDate(startDate.plusDays(5)).getTime()));
            pstmt.setDate(14, new java.sql.Date(Utils.fromLocalDate(startDate.plusDays(6)).getTime()));
            pstmt.setInt(15, task.getTaskDB_id());
            pstmt.setInt(16, executor.getId());
            pstmt.setInt(17, ID);
            int r = pstmt.executeUpdate();
            if (r == 1)
                isDirty = false;
        } catch (SQLException e) {
            Utils.showErrorAndStack(e);
        }
    }

    public void deleteRecord(Connection con) {
        String qry = "DELETE TSRecordViews WHERE id=?";
        try (PreparedStatement pstmt = con.prepareStatement(qry)) {
            pstmt.setInt(1, ID);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            Utils.showErrorAndStack(e);
        }
    }

    public static List<TSRV> loadTSRVs(Connection con, Executor exct, LocalDate dtStart) {
        List<staffhours.TSRV> TSRVs = new ArrayList<>();
        String qryAllExecutors = "SELECT tsrv.id as TSRV_id, u.id as U_id, u.FIO, t.id as T_id, t.taskName, t.extRefNum, " +
                " hr1, hr2, hr3, hr4, hr5, hr6, hr7, dat1 " +
                " FROM TSRecordViews tsrv" +
                " INNER JOIN Tasks t ON tsrv.Task_id = t.id" +
                " INNER JOIN Users u ON tsrv.User_id = u.id" +
                " WHERE dat1 = ? ORDER BY u.FIO, t.id";
        String qryOneExecutor = "SELECT tsrv.id as TSRV_id, u.id as U_id, u.FIO, t.id as T_id, t.taskName, t.extRefNum, " +
                " hr1, hr2, hr3, hr4, hr5, hr6, hr7, dat1 " +
                " FROM TSRecordViews tsrv" +
                " INNER JOIN Tasks t ON tsrv.Task_id = t.id" +
                " INNER JOIN Users u ON tsrv.User_id = u.id" +
                " WHERE dat1 = ? AND User_id = ? ORDER BY t.id";
        String qry = exct == null ? qryAllExecutors : qryOneExecutor;
        try(PreparedStatement pstmt = con.prepareStatement(qry)) {
            java.sql.Date sqlDateStart = new java.sql.Date(Utils.fromLocalDate(dtStart).getTime());
            pstmt.setDate(1, sqlDateStart);
            if (exct != null)
                pstmt.setInt(2, exct.getId());
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Executor e = new Executor(rs.getInt("U_id"), rs.getString("FIO"), null);
                Task t = new Task(rs.getInt("T_id"), rs.getString("taskName"), rs.getString("extRefNum"), null, 0);
                int[] hrs = new int[7];
                hrs[0] = rs.getInt("hr1");
                hrs[1] = rs.getInt("hr2");
                hrs[2] = rs.getInt("hr3");
                hrs[3] = rs.getInt("hr4");
                hrs[4] = rs.getInt("hr5");
                hrs[5] = rs.getInt("hr6");
                hrs[6] = rs.getInt("hr7");
                TSRVs.add(new TSRV(rs.getInt("TSRV_id"), e, t, hrs, Utils.toLocalDate(rs.getTimestamp("dat1"))));
            }
        }
        // Handle any errors that may have occurred.
        catch (SQLException e) {
            Utils.showErrorAndStack(e);
        }
        return TSRVs;
    }
}
