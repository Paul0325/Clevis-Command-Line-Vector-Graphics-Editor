package hk.edu.polyu.comp.comp2021.clevis;
import hk.edu.polyu.comp.comp2021.clevis.model.Clevis;
import hk.edu.polyu.comp.comp2021.clevis.model.Logger;
import hk.edu.polyu.comp.comp2021.clevis.view.MainFrame;
import javax.swing.SwingUtilities;
import java.io.IOException;
import java.util.Scanner;

/**
 Main application class (Controller).
 This class is the entry point for CLEVIS.-> used it to open the clevis
  It parses command-line arguments and decides whether to run in GUI mode or CLI mode.

 This is a utility class and cannot be instantiated !!

 */

public final class Application {

    //Command-line argument for HTML log path.
    private static final String HTML_ARG  = "-html";

    //Command-line argument for text log path.
    private static final String TXT_ARG = "-txt";

    //Command-line argument for CLI mode.
    private static final String CLI_ARG  = "-cli";
    /*
     Minimum required arguments
     (e.g., -html file -txt file).
     */
    private static final int MIN_ARGS_LENGTH = 4;

    /*
     Private constructor to prevent instantiation of this utility class.
     This satisfies the `ClassWithOnlyPrivateConstructors` inspection rule.
     */
    private Application() {
        // Utility class
    }

    /**
     * The main entry point for the application.
     *
     *
     * @param args Command-line arguments. Expects -html [filepath] -txt [filepath] [-cli]
     */
    public static void main(String[] args) {
        if (args.length < MIN_ARGS_LENGTH) {
            printUsage();
            return;
        }

        String htmlFile  = null;
        String txtFile  = null;
        boolean cliMode  = false;  // if this is true it will not show gui , if false it will
        // Parse command-line arguments
        for (int i = 0; i < args.length; i++ ) {
            switch (args[i]) {
                case HTML_ARG:
                    if (i + 1 < args.length) {
                        htmlFile = args[++i] ;
                    }
                    break;
                case TXT_ARG:
                    if (i + 1 < args.length) {
                        txtFile = args[++i];
                    }
                    break;
                case CLI_ARG:
                    cliMode = true;
                    break;
                default:
                    break;  // Ignore unknown arguments
            }
        }

        if (htmlFile == null ||  txtFile == null) {
            printUsage();
            return;
        }

        Clevis clevis = null;
        try {
            Logger logger = new Logger (htmlFile, txtFile);
            clevis = new Clevis (logger);

            if (cliMode) {
                runCLI (clevis);
            } else {
                runGUI (clevis);
            }
        } catch (IOException e) {
            System.err.println("Error initializing logger: " + e.getMessage() );
            e.printStackTrace();
        } finally {
            if (clevis != null) {
                clevis.closeLogger();
            }
        }
    }

    /**
     * Starts the application in GUI mode.
     * @param clevis The main Clevis model instance.
     */
    private static void runGUI(Clevis clevis)  {
        // Run the GUI on the Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(() ->  {
            MainFrame frame = new MainFrame(clevis);
            frame.setVisible(true);
        });
    }

    /**
     * Starts the application in Command Line Interface (CLI) mode.
     * @param clevis The main Clevis model instance.
     */
    private static void runCLI(Clevis clevis) {
        System.out.println("->CLEVIS (Command Line Mode(CLi)) started.");
        System.out.println("you can enter the 'quit' command to exit the program.");

        try (Scanner scanner = new Scanner(System.in)) {
            String line;

            while (true) {
                System.out.print("> ");
                line = scanner.nextLine().trim() ;

                if (line.isEmpty()) {
                    continue;
                }

                String result  = clevis.processCommand(line);
                System.out.println(result);

                if ("quit".equals(line)) {
                    break ;
                }
            }
        }
        System.out.println("CLEVIS shutting down.");
    }

    //Prints the correct command-line usage to standard error.

    private static void printUsage() {
        System.err.println("Usage: java hk.edu.polyu.comp.comp2021.clevis.Application "
                + "-html <html-log-path> -txt <txt-log-path> [-cli]," +
                "-> pls add -html log.html -txt log.txt in your application!!");
    }
}

