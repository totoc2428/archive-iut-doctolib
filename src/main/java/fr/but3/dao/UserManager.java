package fr.but3.dao;

import java.util.ArrayList;

import fr.but3.dao.sql.SQLManager;
import fr.but3.dto.User;
import fr.but3.exception.DataSQLExeception;

import java.sql.ResultSet;
import java.sql.SQLException;

public class UserManager {
    private static SQLManager sqlManager = new SQLManager();

    private static final String TABLE_NAME = "users";

    private static final String[] TABLE_COLUMS = new String[] { "name", "forname", "e_mail", "password", "is_staff" };

    private static ArrayList<User> resultSetToUserArrayList(ResultSet rs) throws DataSQLExeception {
        ArrayList<User> users = new ArrayList<User>();

        try {
            while (rs.next()) {
                User user = resultSetToAUser(rs);

                users.add(user);
            }

            return users;
        } catch (SQLException e) {
            throw new DataSQLExeception();
        }
    }

    private static User resultSetToAUser(ResultSet rs) throws DataSQLExeception {
        try {
            String name = rs.getString(TABLE_COLUMS[0]);
            String forname = rs.getString(TABLE_COLUMS[1]);
            String eMail = rs.getString(TABLE_COLUMS[2]);
            String password = rs.getString(TABLE_COLUMS[3]);
            boolean isStaff = rs.getBoolean(TABLE_COLUMS[4]);

            return new User(name, forname, eMail, password, isStaff);
        } catch (SQLException e) {
            System.err.println(e.getMessage());
            throw new DataSQLExeception();
        }
    }

    public static User getAUser(String email) throws DataSQLExeception {

        sqlManager.connect();

        ResultSet rs = sqlManager
                .doASelectQuery("SELECT * FROM " + TABLE_NAME + " WHERE " + TABLE_COLUMS[2] + " = '" + email + "'");

        sqlManager.closeConnection();

        return resultSetToUserArrayList(rs).get(0);

    }

    public static ArrayList<User> getAllStaff() throws DataSQLExeception {
        sqlManager.connect();

        ResultSet rs = sqlManager
                .doASelectQuery("SELECT * FROM " + TABLE_NAME + " WHERE " + TABLE_COLUMS[4] + " = " + true);

        sqlManager.closeConnection();

        return resultSetToUserArrayList(rs);
    }
}
