package utils;

import pages.BaseClass;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;

/**
 * Loads config.properties (src/main/resources) into BaseClass.properties.
 *
 * Any key can be overridden for one run with a JVM property of the same name,
 * e.g. mvn test -Dbrowser=firefox -Dheadless=true
 */
public class PropertyLoader {

    // Name of the file on the classpath (Maven copies src/main/resources to target/classes)
    static final String CONFIG_FILE = "config.properties";

    /**
     * Reads the file, then applies -D overrides.
     *
     * @throws IllegalStateException when config.properties is not on the classpath
     * @throws UncheckedIOException  when it cannot be read
     */
    public PropertyLoader() {
        // Read from the classpath, not from a path relative to the working directory:
        // an IDE run started from another folder then finds the same file as "mvn test".
        // A missing file stops the run here with its name, instead of a later
        // "null" URL in driver.get().
        try (InputStream configFile = PropertyLoader.class.getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (configFile == null) {
                throw new IllegalStateException(CONFIG_FILE + " was not found on the classpath"
                        + " (expected in src/main/resources)");
            }
            BaseClass.properties.load(configFile);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read " + CONFIG_FILE, e);
        }
        // A -D value with the same key wins over the file
        for (String key : BaseClass.properties.stringPropertyNames()) {
            String override = System.getProperty(key);
            if (override != null && !override.isEmpty()) {
                BaseClass.properties.setProperty(key, override);
            }
        }
    }
}
