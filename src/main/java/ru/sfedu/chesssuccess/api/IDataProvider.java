package ru.sfedu.chesssuccess.api;

import ru.sfedu.chesssuccess.model.Achievement;
import ru.sfedu.chesssuccess.model.Feedback;
import ru.sfedu.chesssuccess.model.PsychologistNote;
import ru.sfedu.chesssuccess.model.Registration;

import java.util.List;
import java.util.Optional;

/**
 * Единый интерфейс провайдера данных информационной системы «Шах к успеху».
 */
public interface IDataProvider {

    boolean saveRegistration(Registration registration);

    List<Registration> findAllRegistrations();

    Optional<Registration> findRegistrationById(long id);

    boolean saveAchievement(Achievement achievement);

    List<Achievement> findAllAchievements();

    boolean savePsychologistNote(PsychologistNote note);

    List<PsychologistNote> findAllPsychologistNotes();

    boolean saveFeedback(Feedback feedback);

    List<Feedback> findAllFeedbacks();
}