package staffhours;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class Executor {
    private final int id;
    private final String fio;
    private final String login;

    public Executor(int id, String fio, String login) {
        super();
        this.id = id;
        this.fio = fio;
        this.login = login;
    }

    @Override
    public String toString() {
        return fio;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null) {
            return false;
        }
        if (o == this) {
            return true;
        }
        if (!(o instanceof Executor)) {
            return false;
        }
        return ((Executor) o).getId() == id;
    }

    public int getId() {
        return id;
    }
    
    public String getFio() {
        return fio;
    }

    public String getLogin() {
        return login;
    }

    public StringProperty getFioProperty() {
        return new SimpleStringProperty(fio);
    }

    public static List<staffhours.Executor> loadExecutors(Connection con) {
        List<staffhours.Executor> executors = new ArrayList<staffhours.Executor>();
        try {
            Statement stmt = con.createStatement();
            ResultSet rs = stmt
                    .executeQuery("SELECT id, FIO, login FROM USERS WHERE isActive=1 ORDER BY FIO");
            while (rs.next()) {
                executors.add(new staffhours.Executor(rs.getInt(1), rs.getString(2), rs.getString(3)));
            }
            rs.close();
        } catch (SQLException e) {
            Utils.showErrorAndStack(e);
        }
        return executors;
    }
}
