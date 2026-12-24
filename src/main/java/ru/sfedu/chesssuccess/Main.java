package ru.sfedu.chesssuccess;

import org.apache.log4j.Logger;
import ru.sfedu.chesssuccess.api.ClubEcosystemService;
import ru.sfedu.chesssuccess.api.DataProviderCsv;
import ru.sfedu.chesssuccess.api.IDataProvider;
import ru.sfedu.chesssuccess.api.TildaWebhookServer;
import ru.sfedu.chesssuccess.api.TournamentRegistrationService;
import ru.sfedu.chesssuccess.constants.Constants;

/**
 * Точка входа информационной системы «Шах к успеху».
 */
public class Main {

    private static final Logger log = Logger.getLogger(Main.class);

    public static void main(String[] args) {
        log.debug("main[0]: инициализация системы «Шах к успеху»");
        try {
            int port = resolvePort();
            IDataProvider dataProvider = new DataProviderCsv();
            TournamentRegistrationService registrationService = new TournamentRegistrationService(dataProvider);
            ClubEcosystemService ecosystemService = new ClubEcosystemService(dataProvider);

            TildaWebhookServer server = new TildaWebhookServer(port, registrationService, ecosystemService);
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                log.info("shutdownHook: корректная остановка сервера");
                server.stop(1);
            }));

            server.start();
            log.info("main[1]: система готова к работе. Откройте http://localhost:" + port + "/");
        } catch (Exception e) {
            log.error("main[2]: критическая ошибка при запуске системы", e);
        }
    }

    private static int resolvePort() {
        String rawPort = System.getProperty(Constants.SERVER_PORT_KEY);
        if (rawPort == null || rawPort.trim().isEmpty()) {
            return Constants.DEFAULT_SERVER_PORT;
        }
        try {
            int parsed = Integer.parseInt(rawPort.trim());
            return (parsed > 0 && parsed <= 65535) ? parsed : Constants.DEFAULT_SERVER_PORT;
        } catch (NumberFormatException e) {
            log.error("resolvePort[0]: некорректный порт '" + rawPort + "', используется "
                    + Constants.DEFAULT_SERVER_PORT, e);
            return Constants.DEFAULT_SERVER_PORT;
        }
    }
}