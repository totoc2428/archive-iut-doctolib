<!-- monthsCalendar.jsp -->
<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ page import="java.util.Calendar" %>
<%@ page import="fr.but3.dao.SlotManager" %>
<%@ page import="java.time.LocalDate" %>

<!Doctype html>
<html>
<head>
<meta charset="UTF-8">

<title>Months Calendar</title>
</head>
<body>

    <% //recuerer le parametre month et year en parametre de la requete, si il n'existe pas on prend la date actuelle
        int month = request.getParameter("month") != null ? Integer.parseInt(request.getParameter("month")) : Calendar.getInstance().get(Calendar.MONTH);
        int year = request.getParameter("year") != null ? Integer.parseInt(request.getParameter("year")) : Calendar.getInstance().get(Calendar.YEAR);
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.MONTH, month);
        cal.set(Calendar.YEAR, year);
        cal.set(Calendar.DAY_OF_MONTH, 1);
        String months[] = {"Janvier", "Février", "Mars", "Avril", "Mai", "Juin", "Juillet", "Août", "Septembre", "Octobre", "Novembre", "Décembre"};
    %>
    <h1><%= months[month] %>  <%= year %></h1>
    <!-- afficher tout les jours du mois dans une table -->
    <table style="border: 1px; " >
        <th>
            <td>lundi</td>
            <td>mardi</td>
            <td>mercredi</td>
            <td>jeudi</td>
            <td>vendredi</td>
            <td>samedi</td>
            <td>dimanche</td>
        <th>
        <% // afficher les jours dans le tableau dans la bonne colonne et si un slot existe pour le jour on l'affiche sinon on affiche un espace
            cal.set(Calendar.DAY_OF_MONTH, 1);
            int firstDay = cal.get(Calendar.DAY_OF_WEEK);
            int lastDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH);
            int day = 1;
            
            for (int i = 1; i <= 6; i++) {
                %>
                <tr>
                    <% for (int j = 1; j <= 7; j++) {
                        if (i == 1 && j < firstDay) {
                            %>
                                <td></td>
                                <%
                            } else if (day <= lastDay) {
                                %>
                                <td><%= day %>
                                <% // regarde si un slot else existe pour le jour
                                    LocalDate date = LocalDate.of(year, month, day);
                                    SlotManager slotManager = new SlotManager();
                                    try{
                                        if ( slotManager.getAllSlotAtDate(date).size() > 0) {
                                %>
                                        <a href="dayCalendar.jsp?day=<%= day %>&month=<%= month %>&year=<%= year %>">Voir les crénaux</a>
                                        <%
                                        }else{
                                        %>
                                            <p>Aucun crénaux ce jour</p>
                                        <%
                                        }
                                    }catch(DataSQLException e){
                                    
                                    }
                                    %>

                                </td>
                                <%
                                day++;
                            } else {
                                %>
                                <td></td>
                                <%
                            }
                        }
                    %>
                </tr>
                <%
            }
            %>
    </table>
    <!-- afficher les liens pour naviguer entre les mois -->
    <%
        if (month == 0) {
            %>
            <a href="monthsCalendar.jsp?month=11&year=<%= year - 1 %>">Mois précédent</a>
            <%
        } else {
            %>
            <a href="monthsCalendar.jsp?month=<%= month - 1 %>&year=<%= year %>">Mois précédent</a>
            <%
        }
    %>

    <%
        if (month == 11) {
            %>
            <a href="monthsCalendar.jsp?month=0&year=<%= year + 1 %>">Mois suivant</a>
            <%
        } else {
            %>
            <a href="monthsCalendar.jsp?month=<%= month + 1 %>&year=<%= year %>">Mois suivant</a>
            <%
        }
    %>
</body>
</html>