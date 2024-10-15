package fr.but3.exception;

public class IsNotAStaffException extends Exception {

    public IsNotAStaffException() {
        super("L'utilisateur n'est pas un menbre du personnel.");
    }

}
