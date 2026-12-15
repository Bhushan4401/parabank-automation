package config;

/**
 * Saari settings ek jagah. Command line se badal sakte ho:
 *   -Dheadless=true   (browser dikhaye bina chalao)
 *   -Dbrowser=chrome|edge|firefox
 *   -Dbase.url=https://parabank.parasoft.com/parabank
 *   -Dretry=1         (fail hone par kitni baar dobara try)
 */
public final class Config {

    private Config() {
    }

    public static final String BASE_URL =
            stripSlash(System.getProperty("base.url", "https://parabank.parasoft.com/parabank"));
    public static final String BROWSER = System.getProperty("browser", "chrome").toLowerCase();
    public static final boolean HEADLESS = Boolean.parseBoolean(System.getProperty("headless", "false"));
    public static final int TIMEOUT_SECONDS = Integer.getInteger("timeout", 30);
    public static final int PAGE_LOAD_SECONDS = 60;
    public static final int RETRY_COUNT = Integer.getInteger("retry", 1);

    public static String url(String path) {
        return BASE_URL + "/" + path;
    }

    private static String stripSlash(String s) {
        return s.endsWith("/") ? s.substring(0, s.length() - 1) : s;
    }
}
