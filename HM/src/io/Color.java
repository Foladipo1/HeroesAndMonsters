
package src.io;

/**
 * Color.java
 * ANSI color codes for terminal output.
 *
 * @author Mofolaoluwarera Oladipo
 */

public class Color {
    // Reset
    public static final String RESET  = "\u001B[0m";
    public static final String BLACK   = "\u001B[30m";
    public static final String RED     = "\u001B[31m";
    public static final String GREEN   = "\u001B[32m";
    public static final String YELLOW  = "\u001B[33m";
    public static final String BLUE    = "\u001B[34m";
    public static final String MAGENTA = "\u001B[35m";
    public static final String CYAN    = "\u001B[36m";
    public static final String WHITE   = "\u001B[37m";
    public static final String BOLD         = "\u001B[1m";
    public static final String BRIGHT_RED   = "\u001B[91m";
    public static final String BRIGHT_GREEN = "\u001B[92m";
    public static final String BRIGHT_YELLOW= "\u001B[93m";
    public static final String BRIGHT_CYAN  = "\u001B[96m";
    public static final String BRIGHT_WHITE = "\u001B[97m";
    public static final String BG_RED    = "\u001B[41m";
    public static final String BG_GREEN  = "\u001B[42m";
    public static final String BG_BLUE   = "\u001B[44m";

    
    public static String hero(String s)    { return BOLD + BRIGHT_CYAN + s + RESET; }
    public static String monster(String s) { return BOLD + BRIGHT_RED + s + RESET; }
    public static String dragon(String s)  { return BOLD + RED + s + RESET; }
    public static String exo(String s)     { return BOLD + YELLOW + s + RESET; }
    public static String spirit(String s)  { return BOLD + MAGENTA + s + RESET; }
    public static String warrior(String s) { return BOLD + YELLOW + s + RESET; }
    public static String sorcerer(String s){ return BOLD + CYAN + s + RESET; }
    public static String paladin(String s) { return BOLD + MAGENTA + s + RESET; }
    public static String damage(String s)  { return BRIGHT_RED + s + RESET; }
    public static String heal(String s)    { return BRIGHT_GREEN + s + RESET; }
    public static String gold(String s)    { return BRIGHT_YELLOW + s + RESET; }
    public static String win(String s)     { return BOLD + BRIGHT_GREEN + s + RESET; }
    public static String lose(String s)    { return BOLD + BRIGHT_RED + s + RESET; }
    public static String market(String s)  { return BOLD + YELLOW + s + RESET; }
    public static String info(String s)    { return BOLD + WHITE + s + RESET; }
    public static String muted(String s)   { return BLACK + s + RESET; }
}