package org.malenikajkat.promo.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class PropertiesLoader {
    public static Properties load(String fileName) {
        Properties props = new Properties();
        try (InputStream input = PropertiesLoader.class.getClassLoader().getResourceAsStream(fileName)) {
            if (input == null) {
                throw new RuntimeException("Unable to find " + fileName);
            }
            props.load(input);
        } catch (IOException ex) {
            throw new RuntimeException("Error loading " + fileName, ex);
        }
        return props;
    }
}