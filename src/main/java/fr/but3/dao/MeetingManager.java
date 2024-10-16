package fr.but3.dao;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalTime;

import fr.but3.dao.sql.SQLManager;
import fr.but3.dto.Meeting;
import fr.but3.dto.User;
import fr.but3.exception.DataSQLExeception;
import fr.but3.exception.IsNotAStaffException;

public class MeetingManager {
    private static SQLManager sqlManager = new SQLManager();

    private static final String TABLE_NAME = "meetings";

    private static final String[] TABLE_COLUMS = new String[] { "client", "staff", "date", "start_hour", "end_hour" };

    private static ArrayList<Meeting> resultSetToAMeetingArrayList(ResultSet rs) throws DataSQLExeception {
        ArrayList<Meeting> meetings = new ArrayList<Meeting>();

        try {
            while (rs.next()) {
                meetings.add(resultSetToAMeeting(rs));
            }

            return meetings;
        } catch (SQLException e) {
            throw new DataSQLExeception();
        }
    }

    private static Meeting resultSetToAMeeting(ResultSet rs) throws DataSQLExeception {
        try {
            User client = UserManager.getAUser(rs.getString(TABLE_COLUMS[0]));
            User staff = UserManager.getAUser(rs.getString(TABLE_COLUMS[1]));
            LocalDate date = rs.getDate(TABLE_COLUMS[2]).toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            LocalTime startHour = rs.getTime(TABLE_COLUMS[3]).toInstant().atZone(ZoneId.systemDefault())
                    .toLocalTime();

            LocalTime endHour = rs.getTime(TABLE_COLUMS[4]).toInstant().atZone(ZoneId.systemDefault())
                    .toLocalTime();

            try {
                return new Meeting(client, staff, date, startHour, endHour);
            } catch (IsNotAStaffException e) {
                System.err.println(e.getMessage());
                return null;
            }
        } catch (SQLException e) {
            throw new DataSQLExeception();
        }
    }

    ///////////////////// PUBLIC DATA /////////////////////////////////////////
    public static ArrayList<Meeting> getAllMeetings() throws DataSQLExeception {

        sqlManager.connect();

        ResultSet rs = sqlManager.doASelectQuery("SELECT * FROM " + TABLE_NAME);

        sqlManager.closeConnection();

        return resultSetToAMeetingArrayList(rs);

    }

    public static ArrayList<Meeting> getMeetingsFromADate(LocalDate date) throws DataSQLExeception {
        sqlManager.connect();

        ResultSet rs = sqlManager.doASelectQuery(
                "SELECT * FROM " + TABLE_NAME + " WHERE " + TABLE_COLUMS[2] + " = " + date.toString());

        sqlManager.closeConnection();

        return resultSetToAMeetingArrayList(rs);
    }

    public static ArrayList<Meeting> getMeetingsFromToday() throws DataSQLExeception {
        return getMeetingsFromADate(LocalDate.now());
    }

    public static ArrayList<Meeting> getMeetingsFromADateAndAStaff(LocalDate date, User staff)
            throws IsNotAStaffException, DataSQLExeception {
        if (staff.isStaff()) {

            sqlManager.connect();

            ResultSet rs = sqlManager.doASelectQuery(
                    "SELECT * FROM " + TABLE_NAME + " WHERE " + TABLE_COLUMS[2] + " = " + date.toString() + " AND "
                            + TABLE_COLUMS[0] + " = " + staff.getEmail());

            sqlManager.closeConnection();

            return resultSetToAMeetingArrayList(rs);
        } else {
            throw new IsNotAStaffException();
        }
    }
}
