package fr.but3.dao;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.ZoneId;

import fr.but3.dao.sql.SQLManager;
import fr.but3.dto.Slot;
import fr.but3.dto.User;
import fr.but3.exception.DataSQLExeception;
import fr.but3.exception.IsNotAStaffException;

public class SlotManager {
    private static SQLManager sqlManager = new SQLManager();

    private static final String TABLE_NAME = "slots";

    private static final String[] TABLE_COLUMS = new String[] { "staff", "date", "start_hour", "end_hour" };

    private static ArrayList<Slot> resultSetToASlotArrayList(ResultSet rs) throws DataSQLExeception {
        ArrayList<Slot> slots = new ArrayList<Slot>();

        try {
            while (rs.next()) {
                try {
                    slots.add(resultSetToASlot(rs));
                } catch (IsNotAStaffException e) {
                    System.err.println(e.getMessage());
                }
            }

            return slots;

        } catch (SQLException e) {
            throw new DataSQLExeception();
        }
    }

    private static Slot resultSetToASlot(ResultSet rs)
            throws DataSQLExeception, IsNotAStaffException {
        try {
            User staff = UserManager.getAUser(rs.getString(TABLE_COLUMS[0]));
            LocalDate date = rs.getDate(TABLE_COLUMS[1]).toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            LocalTime startHour = rs.getDate(TABLE_COLUMS[2]).toInstant().atZone(ZoneId.systemDefault())
                    .toLocalTime();
            LocalTime endHour = rs.getDate(TABLE_COLUMS[3]).toInstant().atZone(ZoneId.systemDefault())
                    .toLocalTime();

            return new Slot(staff, date, startHour, endHour);
        } catch (SQLException e) {
            throw new DataSQLExeception();
        }
    }

    public ArrayList<Slot> getSlots() throws DataSQLExeception {
        sqlManager.connect();

        ResultSet rs = sqlManager.doASelectQuery("SELECT * FROM " + TABLE_NAME);

        sqlManager.closeConnection();

        return resultSetToASlotArrayList(rs);
    }

    public Slot getASlot(User staff, LocalDate date, LocalDateTime startHour, LocalTime endHour)
            throws DataSQLExeception, IsNotAStaffException {
        sqlManager.connect();

        ResultSet rs = sqlManager.doASelectQuery(
                "SELECT * FROM " + TABLE_NAME + " WHERE " + TABLE_COLUMS[0] + " = " + staff.getEmail() + " AND "
                        + TABLE_COLUMS[1] + " = " + date + " AND " + TABLE_COLUMS[2] + " = " + startHour + " AND "
                        + TABLE_COLUMS[3] + " = " + endHour);

        sqlManager.closeConnection();

        return resultSetToASlot(rs);
    }

    public ArrayList<Slot> getAllSlotFromAStaff(User user) throws DataSQLExeception, IsNotAStaffException {
        if (user.isStaff()) {

            sqlManager.connect();

            ResultSet rs = sqlManager
                    .doASelectQuery(
                            "SELECT * FROM " + TABLE_NAME + " WHERE " + user.getEmail() + " " + TABLE_COLUMS[0]);

            sqlManager.closeConnection();

            return resultSetToASlotArrayList(rs);
        } else {
            throw new IsNotAStaffException();
        }
    }

    public ArrayList<Slot> getAllSlotFromAStaffAtDate(User user, LocalDate date)
            throws IsNotAStaffException, DataSQLExeception {
        if (user.isStaff()) {

            sqlManager.connect();

            ResultSet rs = sqlManager
                    .doASelectQuery(
                            "SELECT * FROM " + TABLE_NAME + " WHERE " + user.getEmail() + " " + TABLE_COLUMS[0]
                                    + " AND " + TABLE_COLUMS[1] + " = " + date);

            sqlManager.closeConnection();

            return resultSetToASlotArrayList(rs);
        } else {
            throw new IsNotAStaffException();
        }
    }
    public ArrayList<Slot> getAllSlotAtDate( LocalDate date)
            throws IsNotAStaffException, DataSQLExeception {
        

            sqlManager.connect();

            ResultSet rs = sqlManager
                    .doASelectQuery(
                            "SELECT * FROM " + TABLE_NAME + " WHERE "  + TABLE_COLUMS[0]
                                    + " AND " + TABLE_COLUMS[1] + " = " + date);

            sqlManager.closeConnection();

            return resultSetToASlotArrayList(rs);
        
    }

}
