package utils;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Thread-safe configuration reader that resolves system properties (-D flags)
 * before falling back to src/test/resources/config.properties.
 */
public final class ConfigReader {

    private static final Properties PROPERTIES = new Properties();

    static {
        try (InputStream input = ConfigReader.class.getClassLoader()
                .getResourceAsStream("config.properties")) {
            if (input == null) {
                throw new IllegalStateException("config.properties not found on classpath");
            }
            PROPERTIES.load(input);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load config.properties", e);
        }
    }

    private ConfigReader() {
    }

    /**
     * Returns the value for the given key, giving precedence to JVM system properties.
     */
    public static String get(String key) {
        String sysValue = System.getProperty(key);
        if (sysValue != null && !sysValue.trim().isEmpty()) {
            return sysValue.trim();
        }
        String propValue = PROPERTIES.getProperty(key);
        if (propValue == null) {
            throw new IllegalArgumentException("Missing configuration property: " + key);
        }
        return propValue.trim();
    }

    public static int getInt(String key) {
        return Integer.parseInt(get(key));
    }

    public static boolean getBoolean(String key) {
        return Boolean.parseBoolean(get(key));
    }
}
