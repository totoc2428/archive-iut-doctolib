package fr.but3.controleur;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;

import java.util.ArrayList;
import java.util.Calendar;

import fr.but3.dao.SlotManager;
import fr.but3.dto.Slot;

import java.time.LocalDate;
import fr.but3.exception.DataSQLExeception;
import fr.but3.exception.IsNotAStaffException;
import fr.but3.util.HtmlParser;

@WebServlet("/day-month")
public class MontCalendar extends HttpServlet {
    @Override
    public void service(ServletRequest request, ServletResponse res) throws ServletException, IOException {
        int month = request.getParameter("month") != null ? Integer.parseInt(request.getParameter("month"))
                : Calendar.getInstance().get(Calendar.MONTH);
        int year = request.getParameter("year") != null ? Integer.parseInt(request.getParameter("year"))
                : Calendar.getInstance().get(Calendar.YEAR);

        Calendar cal = Calendar.getInstance();

        cal.set(Calendar.MONTH, month);
        cal.set(Calendar.YEAR, year);
        cal.set(Calendar.DAY_OF_MONTH, 1);

        String months[] = { "Janvier", "Février", "Mars", "Avril", "Mai", "Juin", "Juillet", "Août", "Septembre",
                "Octobre", "Novembre", "Décembre" };

        HtmlParser htmlParser = new HtmlParser("Calendrier par Mois");
        htmlParser.addBodyChild("""
                <header>
                <title>Calendrier au mois</title>
                <link rel='stylesheet' href='style/style.css'>
                </header><body>
                <h1>""" + months[month] + " " + year + """
                </h1>
                    <!-- afficher tout les jours du mois dans une table -->
                    <table >
                        <thead>
                            <td>lundi</td>
                            <td>mardi</td>
                            <td>mercredi</td>
                            <td>jeudi</td>
                            <td>vendredi</td>
                            <td>samedi</td>
                            <td>dimanche</td>
                        </thead><tbody>
                """);

        cal.set(Calendar.DAY_OF_MONTH, 1);

        int day = 1;
        for (int i = 1; i <= 6; i++) {
            htmlParser.addBodyChild("<tr>");
            for (int j = 1; j <= 7; j++) {
                int firstDay = cal.get(Calendar.DAY_OF_WEEK);
                int lastDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH);
                if (i == 1 && j < firstDay) {

                    htmlParser.addBodyChild("<td></td>");

                } else if (day <= lastDay) {

                    htmlParser.addBodyChild("<td><p>" + day + "</p>");
                    // regarde si un slot else existe pour le jour
                    LocalDate date = LocalDate.of(year, month + 1, day);// différence d'incrémentage entre Calendar et
                                                                        // LocalDate
                    try {
                        ArrayList<Slot> slotOfDay = SlotManager.getAllSlotAtDate(date);
                        if (slotOfDay.size() > 0) {
                            htmlParser.addBodyChild(
                                    "<a href='dayCalendar.jsp?day=" + day + "&month=" + month + "&year=" + year
                                            + "' >Voir les crénaux</a>");

                        } else {
                            htmlParser.addBodyChild("<p>Aucun crénaux ce jour</p>");
                        }
                    } catch (DataSQLExeception | IsNotAStaffException e) {
                        e.printStackTrace();
                    }

                    htmlParser.addBodyChild("</td>");
                    day++;
                } else {
                    htmlParser.addBodyChild("<td></td>");
                }
            }
            htmlParser.addBodyChild("</tr>");
        }
        htmlParser.addBodyChild("</tbody></table></body>");

        res.setContentType("text/html");

        res.getOutputStream().print(htmlParser.print());
    }
}
