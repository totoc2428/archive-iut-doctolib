package fr.but3.exception;

public class DataSQLExeception extends Exception {
    public DataSQLExeception() {
        super("Une erreur est survenue dans la récupération des données.");
    }
}
