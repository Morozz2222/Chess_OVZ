package ru.sfedu.chesssuccess.utils;

import org.apache.log4j.Logger;
import ru.sfedu.chesssuccess.model.PsychologistNote;
import ru.sfedu.chesssuccess.security.Role;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Optional;

/**
 * Утилитарный класс для защиты персональных данных (152-ФЗ), маскирования и RBAC.
 */
public final class SecurityUtils {

    private static final Logger log = Logger.getLogger(SecurityUtils.class);

    private SecurityUtils() {
        // Утилитарный класс
    }

    /**
     * Маскирует номер телефона для безопасного вывода в логи (например, +791***8681).
     */
    public static String maskPhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return "***";
        }
        String digits = phone.trim();
        if (digits.length() <= 6) {
            return "***";
        }
        return digits.substring(0, 4) + "***" + digits.substring(digits.length() - 4);
    }

    /**
     * Маскирует ФИО для безопасного логирования (например, "Иванов Алексей" -> "Иванов А***").
     */
    public static String maskFullName(String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) {
            return "***";
        }
        String[] parts = fullName.trim().split("\\s+");
        if (parts.length == 1) {
            return parts[0].charAt(0) + "***";
        }
        return parts[0] + " " + parts[1].charAt(0) + "***";
    }

    /**
     * Проверяет, содержит ли строка от 7 до 15 цифр для телефонного номера.
     */
    public static boolean isValidPhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return false;
        }
        String digitsOnly = phone.replaceAll("\\D", "");
        return digitsOnly.length() >= 7 && digitsOnly.length() <= 15;
    }

    /**
     * Проверяет доступ к закрытой записи психолога (строго только роль PSYCHOLOGIST).
     */
    public static Optional<PsychologistNote> filterNoteByRole(PsychologistNote note, Role role) {
        log.debug("filterNoteByRole[0]: проверка доступа для роли " + role);
        if (note == null || role == null) {
            return Optional.empty();
        }
        if (note.isConfidential() && role != Role.PSYCHOLOGIST) {
            log.error("filterNoteByRole[1]: отказ в доступе к конфиденциальной записи id="
                    + note.getId() + " для роли " + role);
            return Optional.empty();
        }
        return Optional.of(note);
    }

    /**
     * Проверяет право роли вносить и подтверждать достижения в портфолио.
     */
    public static boolean canManageAchievements(Role role) {
        return role == Role.COACH || role == Role.COORDINATOR || role == Role.ADMIN;
    }

    /**
     * Безопасное сравнение секретных ключей за постоянное время.
     */
    public static boolean constantTimeEquals(String expected, String actual) {
        if (expected == null || actual == null) {
            return false;
        }
        byte[] a = expected.getBytes(StandardCharsets.UTF_8);
        byte[] b = actual.getBytes(StandardCharsets.UTF_8);
        return MessageDigest.isEqual(a, b);
    }
}