package ru.sfedu.chesssuccess.lab02;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class LoggingClientTest {

    @Test
    public void testLogBasicSystemInfoPositive() {
        LoggingClient client = new LoggingClient();
        Optional<String> javaVersion = client.logBasicSystemInfo();
        assertTrue(javaVersion.isPresent());
    }

    @Test
    public void testFilterModulesPositive() {
        LoggingClient client = new LoggingClient();
        List<String> result = client.filterModules(
                Arrays.asList("api-csv", "api-xml", "core-model"),
                "api-"
        );
        assertEquals(2, result.size());
    }
}
