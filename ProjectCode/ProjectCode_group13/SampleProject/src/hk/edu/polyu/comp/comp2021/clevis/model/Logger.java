package hk.edu.polyu.comp.comp2021.clevis.model;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

/**
 *  //Handles logging of all commands to HTML and TXT files (Model). [REQ1]
 *
 *
 */

public class Logger {

    //The fixed size for HTML table cell indentation.
    private static final int HTML_INDENT_SIZE = 50;

    //String for two spaces
    // Used in HTML indentation.
    private static final String HTML_INDENT_2 = "  ";

    //String for four spaces, used in HTML indentation.
    private static final String HTML_INDENT_4 = "    ";

    //String for six spaces, used in HTML indentation.
    private static final String HTML_INDENT_6 = "      ";

    //Writer for the plain text log file.
    private final PrintWriter txtWriter;

    //Writer for the HTML log file.
    private final PrintWriter htmlWriter;

    //Counter for the command index in the HTML table.

    private int commandIndex;




    /**
     * Constructor for Logger.
     * Initializes the writers and writes the HTML header.
     * @param htmlFile Path to the HTML log file.
     * @param txtFile  Path to the TXT log file.
     * @throws IOException If file writers cannot be created.
     */
    public Logger(String htmlFile, String txtFile) throws IOException {         // Use auto-flush for PrintWriter
        this.txtWriter = new PrintWriter (new BufferedWriter(new FileWriter(txtFile)),   true);
        this.htmlWriter = new PrintWriter (new BufferedWriter(new FileWriter(htmlFile)), true);
        this.commandIndex = 0;
        writeHtmlHeader();
    }


    /**
     * Logs a command to both the TXT and HTML files.
     * @param command The raw command string to log.
     */
    public void logCommand(String command) {

        // 1. Log to TXT file
        txtWriter.println(command);

        // 2. Log to HTML file
        commandIndex++;
        htmlWriter.println(HTML_INDENT_2 + "<tr>");
        htmlWriter.println(HTML_INDENT_4 + "<td style=\"width: " + HTML_INDENT_SIZE  + "px; text-align: right;\">"
                + commandIndex + "</td>");
        htmlWriter.println(HTML_INDENT_4  + "<td>" + sanitizeHtml(command) + "</td>");
        htmlWriter.println(HTML_INDENT_2  + "</tr>");
    }

    // loses both file writers.

    /**
     * closes both file writers.
     */
    public void close() {
        writeHtmlFooter();
        try {
            txtWriter.close();
        } catch (Exception e) {
            e.printStackTrace(); // Log error, don't throw in close()
        }
        try {
            htmlWriter.close();
        } catch (Exception e) {
            e.printStackTrace(); // Log error
        }
    }

    //Writes the initial HTML structure to the HTML log file.
    // make the html always start with below structer->

    private void writeHtmlHeader() {
        htmlWriter.println("<!DOCTYPE html>");
        htmlWriter.println("<html>");
        htmlWriter.println("<head>");
        htmlWriter.println(HTML_INDENT_2 + "<title>CLEVIS Command Log</title>");
        htmlWriter.println(HTML_INDENT_2 + "<style>");
        htmlWriter.println(HTML_INDENT_4 + "body { font-family: 'Segoe UI', sans-serif; margin: 20px; }");
        htmlWriter.println(HTML_INDENT_4 + "table { border-collapse: collapse; width: 80%; }");
        htmlWriter.println(HTML_INDENT_4 + "th, td { border: 1px solid #ddd; padding: 8px; text-align: left; }");
        htmlWriter.println(HTML_INDENT_4 + "th { background-color: #f2f2f2; }");
        htmlWriter.println(HTML_INDENT_4 + "tr:nth-child(even) { background-color: #f9f9f9; }");
        htmlWriter.println(HTML_INDENT_2 + "</style>");
        htmlWriter.println("</head>");
        htmlWriter.println("<body>");
        htmlWriter.println(HTML_INDENT_2 + "<h1>CLEVIS Command Log</h1>");
        htmlWriter.println(HTML_INDENT_2 + "<table>");
        htmlWriter.println(HTML_INDENT_4 + "<tr>");
        htmlWriter.println(HTML_INDENT_6 + "<th>Index</th>");
        htmlWriter.println(HTML_INDENT_6 + "<th>Command</th>");
        htmlWriter.println(HTML_INDENT_4 + "</tr>");
    }

    //Writes the closing tags for the HTML log file.

    private void writeHtmlFooter() {
        htmlWriter.println(HTML_INDENT_2 + "</table>");
        htmlWriter.println("</body>");
        htmlWriter.println("</html>");
    }

    /**
     * Sanitizes a string for safe inclusion in HTML by escaping special characters.
     * @param s The raw string.
     * @return The escaped HTML-safe string.
     */

    private String sanitizeHtml(String s) {
        return s.replace("&", "&amp;" )
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;" )
                .replace("'", "&#39;");
    }
}

