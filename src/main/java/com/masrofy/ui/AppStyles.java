package com.masrofy.ui;

/**
 * Central styling constants for Masrofy application.
 * Desktop-optimized GitHub-dark theme.
 * @author Team Coders
 * @version 2.0
 */
public class AppStyles {

    // ── Colors ──
    public static final String BG_PRIMARY    = "#0d1117";
    public static final String BG_SECONDARY  = "#161b22";
    public static final String BG_CARD       = "#1c2333";
    public static final String BG_CARD_HOVER = "#242f43";

    public static final String ACCENT_RED    = "#f85149";
    public static final String ACCENT_BLUE   = "#388bfd";
    public static final String ACCENT_CYAN   = "#79c0ff";
    public static final String ACCENT_GREEN  = "#3fb950";
    public static final String ACCENT_ORANGE = "#d29922";
    public static final String ACCENT_PURPLE = "#bc8cff";

    public static final String TEXT_PRIMARY   = "#e6edf3";
    public static final String TEXT_SECONDARY = "#8b949e";
    public static final String TEXT_MUTED     = "#484f58";

    public static final String BORDER_DEFAULT = "#30363d";
    public static final String BORDER_ACCENT  = "#388bfd";

    // ── Root Background ──
    public static final String ROOT_BG = """
        -fx-background-color: #0d1117;
    """;

    // ── Top Bar ──
    public static final String TOP_BAR = """
        -fx-background-color: #161b22;
        -fx-border-color: #21262d;
        -fx-border-width: 0 0 1 0;
        -fx-padding: 14 28 14 28;
        -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 8, 0, 0, 2);
    """;

    // ── Card Normal ──
    public static final String CARD = """
        -fx-background-color: #1c2333;
        -fx-background-radius: 12;
        -fx-border-radius: 12;
        -fx-border-color: #30363d;
        -fx-border-width: 1;
        -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 8, 0, 0, 2);
        -fx-padding: 20;
    """;

    // ── Card Hover ──
    public static final String CARD_HOVER = """
        -fx-background-color: #242f43;
        -fx-background-radius: 12;
        -fx-border-radius: 12;
        -fx-border-color: #388bfd;
        -fx-border-width: 1;
        -fx-effect: dropshadow(gaussian, rgba(56,139,253,0.25), 12, 0, 0, 4);
        -fx-padding: 20;
    """;

    // ── Primary Button (green - GitHub style) ──
    public static final String BTN_PRIMARY = """
        -fx-background-color: #238636;
        -fx-text-fill: white;
        -fx-font-size: 13;
        -fx-padding: 10 22;
        -fx-background-radius: 8;
        -fx-cursor: hand;
        -fx-font-weight: bold;
        -fx-border-color: #2ea043;
        -fx-border-radius: 8;
        -fx-border-width: 1;
    """;

    // ── Primary Button Hover ──
    public static final String BTN_PRIMARY_HOVER = """
        -fx-background-color: #2ea043;
        -fx-text-fill: white;
        -fx-font-size: 13;
        -fx-padding: 10 22;
        -fx-background-radius: 8;
        -fx-cursor: hand;
        -fx-font-weight: bold;
        -fx-border-color: #3fb950;
        -fx-border-radius: 8;
        -fx-border-width: 1;
        -fx-effect: dropshadow(gaussian, rgba(46,160,67,0.4), 8, 0, 0, 2);
    """;

    // ── Danger Button ──
    public static final String BTN_DANGER = """
        -fx-background-color: #da3633;
        -fx-text-fill: white;
        -fx-font-size: 13;
        -fx-padding: 10 22;
        -fx-background-radius: 8;
        -fx-cursor: hand;
        -fx-font-weight: bold;
        -fx-border-color: #f85149;
        -fx-border-radius: 8;
        -fx-border-width: 1;
    """;

    // ── Success Button (alias for primary) ──
    public static final String BTN_SUCCESS = BTN_PRIMARY;

    // ── Text Field ──
    public static final String TEXT_FIELD = """
        -fx-background-color: #0d1117;
        -fx-text-fill: #e6edf3;
        -fx-border-color: #30363d;
        -fx-border-radius: 8;
        -fx-background-radius: 8;
        -fx-padding: 10 14;
        -fx-font-size: 14;
        -fx-prompt-text-fill: #484f58;
    """;

    // ── Bottom Nav ──
    public static final String BOTTOM_NAV = """
        -fx-background-color: #161b22;
        -fx-border-color: #21262d;
        -fx-border-width: 1 0 0 0;
        -fx-padding: 6 0 6 0;
    """;

    // ── Scroll Pane ──
    public static final String SCROLL = """
        -fx-background-color: transparent;
        -fx-background: transparent;
    """;

    // ── Nav Button Active ──
    public static String navBtnActive() {
        return """
            -fx-background-color: rgba(56,139,253,0.1);
            -fx-text-fill: #79c0ff;
            -fx-font-size: 12;
            -fx-padding: 10 5;
            -fx-cursor: hand;
            -fx-background-radius: 8;
            -fx-font-weight: bold;
            -fx-border-color: transparent;
        """;
    }

    // ── Nav Button Inactive ──
    public static String navBtnInactive() {
        return """
            -fx-background-color: transparent;
            -fx-text-fill: #8b949e;
            -fx-font-size: 12;
            -fx-padding: 10 5;
            -fx-cursor: hand;
            -fx-background-radius: 8;
            -fx-border-color: transparent;
        """;
    }

    // ── Category Selected ──
    public static String catSelected() {
        return """
            -fx-background-color: #1f6feb;
            -fx-text-fill: white;
            -fx-background-radius: 8;
            -fx-border-radius: 8;
            -fx-border-color: #388bfd;
            -fx-border-width: 1;
            -fx-padding: 9 14;
            -fx-cursor: hand;
            -fx-font-size: 12;
            -fx-font-weight: bold;
        """;
    }

    // ── Category Unselected ──
    public static String catUnselected() {
        return """
            -fx-background-color: #0d1117;
            -fx-text-fill: #8b949e;
            -fx-border-color: #30363d;
            -fx-border-radius: 8;
            -fx-background-radius: 8;
            -fx-border-width: 1;
            -fx-padding: 9 14;
            -fx-cursor: hand;
            -fx-font-size: 12;
        """;
    }

    // ── Badge helper ──
    public static String badge(String color) {
        return "-fx-background-color: " + color + "22;" +
                "-fx-text-fill: " + color + ";" +
                "-fx-background-radius: 20;" +
                "-fx-padding: 3 10;" +
                "-fx-font-size: 11;" +
                "-fx-font-weight: bold;";
    }
}