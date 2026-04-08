package Valor.src.io;

/**
 * Color.java
 * Utility class for ANSI color codes in console output.
 *
 * @author Mofolaoluwarera Oladipo
 */
public class Color {

    public static final String RESET = "\u001B[0m";
    public static final String BOLD = "\u001B[1m";
    public static final String CYAN = "\u001B[36m";
    public static final String GREEN = "\u001B[32m";
    public static final String BRIGHT_GREEN = "\u001B[92m";
    public static final String RED = "\u001B[31m";
    public static final String YELLOW = "\u001B[33m";
    public static final String BLUE = "\u001B[34m";
    public static final String WHITE = "\u001B[37m";

    public static String hero(String text) { return BOLD + BLUE + text + RESET; }
    public static String monster(String text) { return BOLD + RED + text + RESET; }
    public static String damage(String text) { return BOLD + YELLOW + text + RESET; }
    public static String win(String text) { return BOLD + GREEN + text + RESET; }
    public static String lose(String text) { return BOLD + RED + text + RESET; }
    public static String muted(String text) { return CYAN + text + RESET; }
    public static String info(String text) { return BOLD + CYAN + text + RESET; }
    public static String market(String text) { return BOLD + YELLOW + text + RESET; }
    public static String gold(String text) { return BOLD + YELLOW + text + RESET; }
}
