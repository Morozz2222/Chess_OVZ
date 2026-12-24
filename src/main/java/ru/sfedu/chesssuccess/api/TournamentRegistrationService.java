package ru.sfedu.chesssuccess.api;

import org.apache.log4j.Logger;
import ru.sfedu.chesssuccess.constants.Constants;
import ru.sfedu.chesssuccess.dto.TournamentRegistrationRequest;
import ru.sfedu.chesssuccess.model.Registration;
import ru.sfedu.chesssuccess.utils.SecurityUtils;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Сервис обработки, валидации и сохранения заявок «Карты доступности».
 */
public class TournamentRegistrationService {

    private static final Logger log = Logger.getLogger(TournamentRegistrationService.class);

    private final IDataProvider dataProvider;
    private final AtomicLong idGenerator;
    private final AtomicLong childIdGenerator;

    public TournamentRegistrationService() {
        this(new DataProviderCsv());
    }

    public TournamentRegistrationService(IDataProvider dataProvider) {
        this.dataProvider = dataProvider;
        List<Registration> existing = safeLoadRegistrations();
        long maxRegId = existing.stream().mapToLong(Registration::getId).max().orElse(0L);
        long maxChildId = existing.stream().mapToLong(Registration::getChildId).max().orElse(1002L);
        this.idGenerator = new AtomicLong(maxRegId + 1L);
        this.childIdGenerator = new AtomicLong(Math.max(1003L, maxChildId + 1L));
    }

    /**
     * Генерирует следующий уникальный идентификатор участника (с учётом сохранённых в CSV).
     */
    public long nextChildId() {
        return childIdGenerator.getAndIncrement();
    }

    /**
     * Валидирует входящую заявку, проверяет дубли и сохраняет сущность Registration.
     */
    public Optional<Registration> createRegistration(TournamentRegistrationRequest request,
                                                     long childId,
                                                     long eventId) {
        log.debug("createRegistration[0]: старт обработки заявки, childId=" + childId + ", eventId=" + eventId);
        try {
            if (request == null) {
                log.error("createRegistration[1]: передан пустой запрос (null)");
                return Optional.empty();
            }
            if (isBlank(request.getChildFullName()) || !SecurityUtils.isValidPhone(request.getParentPhone())) {
                log.error("createRegistration[2]: некорректные ФИО ребёнка или телефон родителя");
                return Optional.empty();
            }

            boolean duplicateExists = safeLoadRegistrations().stream()
                    .anyMatch(r -> r.getChildId() == childId && r.getEventId() == eventId);
            if (duplicateExists) {
                log.error("createRegistration[3]: дубликат заявки для childId=" + childId + ", eventId=" + eventId);
                return Optional.empty();
            }

            Registration registration = new Registration();
            registration.setId(idGenerator.getAndIncrement());
            registration.setChildId(childId);
            registration.setEventId(eventId);
            registration.setSpecialNeeds(
                    isBlank(request.getSpecialNeeds())
                            ? Constants.DEFAULT_NO_SPECIAL_NEEDS
                            : request.getSpecialNeeds().trim()
            );
            registration.setNeedsAccompaniment(request.isNeedsAccompaniment());
            registration.setDietaryRestrictions(Constants.DEFAULT_DIETARY_RESTRICTIONS);
            registration.setStatus(Constants.STATUS_NEW);
            registration.setCreatedAt(LocalDateTime.now());

            if (!dataProvider.saveRegistration(registration)) {
                log.error("createRegistration[4]: не удалось сохранить заявку в провайдер данных");
                return Optional.empty();
            }

            log.info("createRegistration[5]: заявка сохранена, id=" + registration.getId()
                    + ", needsAccompaniment=" + registration.isNeedsAccompaniment());
            return Optional.of(registration);
        } catch (Exception e) {
            log.error("createRegistration[6]: непредвиденная ошибка при обработке заявки", e);
            return Optional.empty();
        }
    }

    /**
     * Возвращает все сохранённые заявки из провайдера данных.
     */
    public List<Registration> getAllRegistrations() {
        log.debug("getAllRegistrations[0]: получение списка всех заявок");
        return safeLoadRegistrations();
    }

    /**
     * Подсчитывает количество заявок, где ребёнку требуется сопровождающий.
     */
    public long countAccompanimentRequired() {
        log.debug("countAccompanimentRequired[0]: подсчёт заявок с сопровождением");
        try {
            return safeLoadRegistrations().stream()
                    .filter(Registration::isNeedsAccompaniment)
                    .count();
        } catch (Exception e) {
            log.error("countAccompanimentRequired[1]: ошибка подсчёта", e);
            return 0L;
        }
    }

    private List<Registration> safeLoadRegistrations() {
        try {
            return dataProvider.findAllRegistrations();
        } catch (Exception e) {
            log.error("safeLoadRegistrations[0]: ошибка чтения заявок", e);
            return Collections.emptyList();
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}