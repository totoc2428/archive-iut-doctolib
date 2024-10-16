package fr.but3.dao.sql;

public enum SQLDriver {
    POSTGRESQL("org.postgresql.Driver", "postgresql", "psqlserv", "but2", "charlescoudeetu", "moi"),
    H2_2("org.h2.Driver", "h2:tcp", "localhost/~", "but2", "sa", "");

    private String importName;
    private String adress;
    private String defaultMachineName;
    private String defaultBaseName;
    private String defaultUserName;
    private String defaultUserPassord;

    private SQLDriver(String importName, String address, String defaultMachineName, String defaultBaseName,
            String defaultUserName, String defaultUserPassword) {
        this.importName = importName;
        this.adress = address;
        this.defaultMachineName = defaultMachineName;
        this.defaultBaseName = defaultBaseName;
        this.defaultUserName = defaultUserName;
        this.defaultUserPassord = defaultUserPassword;
    }

    public String getImportName() {
        return importName;
    }

    public String getAdress() {
        return adress;
    }

    public String getDefaultMachineName() {
        return defaultMachineName;
    }

    public String getDefaultBaseName() {
        return defaultBaseName;
    }

    public String getDefaultUserName() {
        return defaultUserName;
    }

    public String getDefaultUserPassord() {
        return defaultUserPassord;
    }

    public static boolean isInPath(String name) {
        for (SQLDriver sqlDriver : SQLDriver.values()) {
            if (sqlDriver.getImportName().equals(name)) {
                return true;
            }
        }
        return false;
    }

    public static SQLDriver getDriverWithPath(String name) {
        for (SQLDriver sqlDriver : SQLDriver.values()) {
            if (sqlDriver.getImportName().equals(name)) {
                return sqlDriver;
            }
        }
        return null;
    }

}
