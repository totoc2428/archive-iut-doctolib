package fr.but3.dao.sql;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.ResultSet;
import java.sql.PreparedStatement;

public class SQLManager {
    public static SQLDriver sqlDriver = SQLDriver.POSTGRESQL;
    public Connection con;

    private String urlMachine;
    private String urlBase;
    private String userName;
    private String pwd;

    public SQLManager() {
        this(sqlDriver.getDefaultMachineName(), sqlDriver.getDefaultBaseName(), sqlDriver.getDefaultUserName(),
                sqlDriver.getDefaultUserPassord());
    }

    public SQLManager(String urlMachine, String urlBase, String name, String pwd) {
        importDriver();
        this.urlMachine = urlMachine;
        this.urlBase = urlBase;
        this.userName = name;
        this.pwd = pwd;
    }

    private void initConnection() {
        con = setup(urlMachine, urlBase, userName, pwd);
    }

    public Connection setup(String urlMachine, String urlBase, String name, String pwd) {
        String url = "jdbc:" + sqlDriver.getAdress() + "://" + urlMachine + "/" + urlBase;
        return makeConnection(url, name, pwd);
    }

    private Connection makeConnection(String url, String name, String pwd) {
        try {

            System.out.println(" Try to connect " + url);
            Connection c = DriverManager.getConnection(url, name, pwd);
            System.out.println(" Connected to :" + url);

            return c;
        } catch (SQLException e) {
            System.out.println(e.getMessage());
            return null;
        }
    }

    public void importDriver() {
        try {
            System.out.println("Try to import " + sqlDriver.getImportName() + "driver.");
            Class.forName(sqlDriver.getImportName());
            System.out.println("The import of " + sqlDriver.getImportName() + " is done.");

        } catch (ClassNotFoundException e) {
            System.out.println(e.getMessage());
        }
    }

    public void connect() {
        if (con == null) {
            initConnection();
        } else {
            try {
                if (con.isClosed()) {
                    initConnection();
                }
            } catch (SQLException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    public void closeConnection() {
        if (con != null) {
            try {
                if (!con.isClosed()) {
                    try {
                        con.close();
                        System.out.println("Connection close.");
                        System.out.println("Warning ! Connection is now closed ! ");
                    } catch (SQLException e) {
                        System.out.println(e.getMessage());
                    }
                }
            } catch (SQLException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    /* QUERY */
    public ResultSet doASelectQuery(String query) {
        ResultSet rs = null;
        System.out.println(" Try : ' " + query + " ' SQL request.");
        try {
            PreparedStatement ps = con.prepareStatement(query);
            rs = ps.executeQuery();
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }

        return rs;
    }

}
