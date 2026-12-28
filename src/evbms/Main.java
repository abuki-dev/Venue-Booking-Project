package evbms;

import evbms.service.AppContext;
import evbms.service.DataImporter;
import evbms.service.SeedData;
import evbms.ui.ConsoleApp;
import evbms.ui.ConsoleIO;
import java.nio.file.Paths;
import java.util.Scanner;

/**
 * Entry point for the EVBMS console application.
 */
public class Main {
    /**
     * Application main method.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        AppContext ctx = new AppContext();
        SeedData.load(ctx);
        DataImporter.importUsers(ctx, Paths.get("src", "data", "users.csv"));
        DataImporter.importVenues(ctx, Paths.get("src", "data", "venues.csv"));
        ConsoleIO io = new ConsoleIO(new Scanner(System.in));
        new ConsoleApp(ctx, io).run();
    }
}
