package ru.sfedu.chesssuccess.lab02;

import org.apache.log4j.Logger;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

// Учебный клиент для проверки log4j: без System.out.println, весь вывод через логгер
public class LoggingClient {

    private static final Logger log = Logger.getLogger(LoggingClient.class);

    public LoggingClient() {
        // Фиксируем старт клиента при создании экземпляра
        log.debug("LoggingClient[0]: starting application");
    }

    public Optional<String> logBasicSystemInfo() {
        log.debug("logBasicSystemInfo[0]: collecting system properties");
        try {
            log.info("Launching the application...");
            log.info("OS: " + System.getProperty("os.name") + " " + System.getProperty("os.version"));
            log.info("JRE: " + System.getProperty("java.version"));
            log.info("Java home: " + System.getProperty("java.home"));
            log.info("Working dir: " + System.getProperty("user.dir"));
            return Optional.ofNullable(System.getProperty("java.version"));
        } catch (Exception e) {
            // При сбое пишем ERROR и возвращаем пустой Optional вместо падения вызывающего кода
            log.error("logBasicSystemInfo[1]: failed to read system properties", e);
            return Optional.empty();
        }
    }

    public List<String> filterModules(List<String> modules, String prefix) {
        log.debug("filterModules[0]: prefix=" + prefix);
        if (modules == null || prefix == null) {
            return List.of();
        }
        return modules.stream()
                .filter(m -> m != null && m.startsWith(prefix))
                .collect(Collectors.toList());
    }
}
