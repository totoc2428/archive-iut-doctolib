package fr.but3.dao;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;

import fr.but3.dto.Slot;
import fr.but3.dto.User;

public class SlotManager {
    ArrayList<Slot> slots = new ArrayList<Slot>();

    public ArrayList<Slot> getSlots() {
        return slots;
    }

    public Slot getASlot(User staff, LocalDate date, LocalDateTime startHour, LocalTime endHour) {
        return null;
    }

    public ArrayList<Slot> getAllSlotFromAStaff(User user) {
        return null;
    }

    public ArrayList<Slot> getAllSlotFromAStatAtDate(User user, LocalDate date) {
        return null;
    }

}
