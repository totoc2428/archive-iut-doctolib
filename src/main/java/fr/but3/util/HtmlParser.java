package fr.but3.util;

import java.util.Arrays;
import java.util.List;

public class HtmlParser {
    private String body;

    private String title;
    private List<String> styles;

    public HtmlParser(String body, String[] styles, String title) {
        this.body = body;

        this.styles = Arrays.asList(styles);
        this.title = title;
    }

    public HtmlParser(String pageTitle) {
        this("<body>", new String[] { "style/style.css" }, pageTitle);
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void closeBody() {
        body += "</body>";
    }

    public String getBody() {
        return body;
    }

    private String buildHeader() {
        String header = "<header><title>" + title + "</title>";
        for (String style : styles) {
            header += "<link rel='stylesheet' href=" + style + ">";
        }

        header += "</header>";

        return header;
    }

    public void addBodyChild(String child) {
        body += child;
    }

    public void addStyle(String stlyle) {
        this.styles.add(stlyle);
    }

    public String print() {
        return "<html>" + buildHeader() + body + "</html>";
    }

    @Override
    public String toString() {
        return this.print();
    }

}
