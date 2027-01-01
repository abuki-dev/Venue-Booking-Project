package evbms.ui;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/**
 * Console input/output helper with validation loops.
 */
public class ConsoleIO {
    private final Scanner scanner;

    /**
     * Creates a ConsoleIO wrapping the given Scanner.
     *
     * @param scanner input scanner
     */
    public ConsoleIO(Scanner scanner) {
        this.scanner = scanner;
    }

    /**
     * Prints a line to stdout.
     *
     * @param text text to print
     */
    public void println(String text) {
        System.out.println(text);
    }

    /**
     * Reads a trimmed line of text.
     *
     * @param prompt prompt text
     * @return trimmed input
     */
    public String readLine(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            return "";
        }
        return scanner.nextLine().trim();
    }

    /**
     * Reads a non-empty string.
     *
     * @param prompt prompt text
     * @return non-empty string
     */
    public String readNonBlank(String prompt) {
        while (true) {
            String line = readLine(prompt);
            if (!line.isEmpty()) {
                return line;
            }
            println("Input cannot be empty. Please try again.");
        }
    }

    /**
     * Reads an integer, looping on invalid input.
     *
     * @param prompt prompt text
     * @return parsed integer
     */
    public int readInt(String prompt) {
        while (true) {
            String line = readLine(prompt);
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                println("Invalid number. Please enter an integer.");
            }
        }
    }

    /**
     * Reads an optional integer (blank returns null).
     *
     * @param prompt prompt text
     * @return parsed integer or null
     */
    public Integer readOptionalInt(String prompt) {
        while (true) {
            String line = readLine(prompt);
            if (line.isEmpty()) {
                return null;
            }
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                println("Invalid number. Please enter an integer or leave blank.");
            }
        }
    }

    /**
     * Reads a double, looping on invalid input.
     *
     * @param prompt prompt text
     * @return parsed double
     */
    public double readDouble(String prompt) {
        while (true) {
            String line = readLine(prompt);
            try {
                return Double.parseDouble(line);
            } catch (NumberFormatException e) {
                println("Invalid amount. Please enter a valid number.");
            }
        }
    }

    /**
     * Reads an optional double (blank returns null).
     *
     * @param prompt prompt text
     * @return parsed double or null
     */
    public Double readOptionalDouble(String prompt) {
        while (true) {
            String line = readLine(prompt);
            if (line.isEmpty()) {
                return null;
            }
            try {
                return Double.parseDouble(line);
            } catch (NumberFormatException e) {
                println("Invalid amount. Please enter a valid number or leave blank.");
            }
        }
    }

    /**
     * Reads a LocalDate in YYYY-MM-DD format.
     *
     * @param prompt prompt text
     * @return parsed LocalDate
     */
    public LocalDate readDate(String prompt) {
        while (true) {
            String line = readLine(prompt + " (YYYY-MM-DD): ");
            try {
                return LocalDate.parse(line);
            } catch (DateTimeParseException e) {
                println("Invalid date format. Use YYYY-MM-DD.");
            }
        }
    }

    /**
     * Reads a LocalTime in HH:MM format.
     *
     * @param prompt prompt text
     * @return parsed LocalTime
     */
    public LocalTime readTime(String prompt) {
        while (true) {
            String line = readLine(prompt + " (HH:MM): ");
            try {
                return LocalTime.parse(line);
            } catch (DateTimeParseException e) {
                println("Invalid time format. Use HH:MM.");
            }
        }
    }

    /**
     * Reads a YearMonth in YYYY-MM format.
     *
     * @param prompt prompt text
     * @return parsed YearMonth
     */
    public YearMonth readYearMonth(String prompt) {
        while (true) {
            String line = readLine(prompt + " (YYYY-MM): ");
            try {
                return YearMonth.parse(line);
            } catch (DateTimeParseException e) {
                println("Invalid month format. Use YYYY-MM.");
            }
        }
    }

    /**
     * Reads a yes/no confirmation.
     *
     * @param prompt prompt text
     * @return true for yes
     */
    public boolean readConfirm(String prompt) {
        String ans = readLine(prompt + " (y/n): ");
        return ans.equalsIgnoreCase("y") || ans.equalsIgnoreCase("yes");
    }
}
