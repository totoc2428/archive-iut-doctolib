package fr.but3.dto;

import java.time.LocalDate;
import java.time.LocalTime;

import fr.but3.exception.IsNotAStaffException;

public class Slot {
    private User staff;
    private LocalDate date;
    private LocalTime startHour;
    private LocalTime endHour;

    public Slot(User staff, LocalDate date, LocalTime startHour, LocalTime endHour) throws IsNotAStaffException {
        if (staff.isStaff()) {
            this.staff = staff;
            this.date = date;
            this.startHour = startHour;
            this.endHour = endHour;
        } else {
            throw new IsNotAStaffException();
        }
    }

    public User getStaff() {
        return staff;
    }

    public LocalDate getDate() {
        return date;
    }

    public LocalTime getStartHour() {
        return startHour;
    }

    public LocalTime getEndHour() {
        return endHour;
    }
}
