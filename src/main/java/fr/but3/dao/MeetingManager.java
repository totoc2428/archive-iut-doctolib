package fr.but3.dao;

import java.time.LocalDate;
import java.util.ArrayList;

import fr.but3.dao.sql.SQLManager;
import fr.but3.dto.Meeting;
import fr.but3.dto.User;
import fr.but3.exception.IsNotAStaffException;

public class MeetingManager {
    SQLManager sqlManager = new SQLManager();
    ArrayList<Meeting> meetings = new ArrayList<Meeting>();

    public static ArrayList<Meeting> getAllMeetings() {
        return null;
    }

    public static ArrayList<Meeting> getMeetingsFromADate(LocalDate date) {
        return null;
    }

    public static ArrayList<Meeting> getMeetingsFromToday() {
        return getMeetingsFromADate(LocalDate.now());
    }

    public static ArrayList<Meeting> getMeetingsFromADateAndAStaff(LocalDate date, User staff)
            throws IsNotAStaffException {
        if (staff.isStaff()) {
            return null;
        } else {
            throw new IsNotAStaffException();
        }
    }
}
