package ru.sfedu.chesssuccess.utils;

import org.junit.Test;
import ru.sfedu.chesssuccess.model.PsychologistNote;
import ru.sfedu.chesssuccess.security.Role;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Модульные тесты маскирования ПДн и изоляции закрытого контура психолога (152-ФЗ).
 */
public class SecurityUtilsTest {

    @Test
    public void maskPiiShouldHideMiddleCharacters() {
        assertEquals("+791***8681", SecurityUtils.maskPhone("+79185878681"));
        assertEquals("Иванов А***", SecurityUtils.maskFullName("Иванов Алексей"));
        assertEquals("***", SecurityUtils.maskPhone(""));
    }

    @Test
    public void filterNoteByRoleShouldAllowOnlyPsychologist() {
        PsychologistNote confidentialNote = new PsychologistNote();
        confidentialNote.setId(1L);
        confidentialNote.setConfidential(true);
        confidentialNote.setNoteText("Снижение тревожности");

        assertTrue(SecurityUtils.filterNoteByRole(confidentialNote, Role.PSYCHOLOGIST).isPresent());
        assertFalse(SecurityUtils.filterNoteByRole(confidentialNote, Role.COORDINATOR).isPresent());
        assertFalse(SecurityUtils.filterNoteByRole(confidentialNote, Role.COACH).isPresent());
        assertFalse(SecurityUtils.filterNoteByRole(confidentialNote, Role.ADMIN).isPresent());
        assertFalse(SecurityUtils.filterNoteByRole(confidentialNote, Role.PUBLIC).isPresent());
    }

    @Test
    public void canManageAchievementsShouldAllowStaffOnly() {
        assertTrue(SecurityUtils.canManageAchievements(Role.COACH));
        assertTrue(SecurityUtils.canManageAchievements(Role.COORDINATOR));
        assertTrue(SecurityUtils.canManageAchievements(Role.ADMIN));
        assertFalse(SecurityUtils.canManageAchievements(Role.PUBLIC));
        assertFalse(SecurityUtils.canManageAchievements(Role.PSYCHOLOGIST));
    }
}