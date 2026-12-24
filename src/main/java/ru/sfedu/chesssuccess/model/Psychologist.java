package ru.sfedu.chesssuccess.model;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Сущность клинического/сопровождающего психолога (наследуется от Person).
 */
public class Psychologist extends Person {

    private String licenseNumber;
    private String specialization;
    private int experienceYears;
    private String therapyApproach;
    private String medicalCategory;
    private int supervisionHours;

    public Psychologist() {
    }

    public Psychologist(long id, String firstName, String lastName, String middleName,
                        LocalDate birthDate, String phone, String email,
                        String passportData, LocalDate registrationDate, String status,
                        String licenseNumber, String specialization, int experienceYears,
                        String therapyApproach, String medicalCategory, int supervisionHours) {
        super(id, firstName, lastName, middleName, birthDate, phone, email,
                passportData, registrationDate, status);
        this.licenseNumber = licenseNumber;
        this.specialization = specialization;
        this.experienceYears = experienceYears;
        this.therapyApproach = therapyApproach;
        this.medicalCategory = medicalCategory;
        this.supervisionHours = supervisionHours;
    }

    public String getLicenseNumber() {
        return licenseNumber;
    }

    public void setLicenseNumber(String licenseNumber) {
        this.licenseNumber = licenseNumber;
    }

    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }

    public int getExperienceYears() {
        return experienceYears;
    }

    public void setExperienceYears(int experienceYears) {
        this.experienceYears = experienceYears;
    }

    public String getTherapyApproach() {
        return therapyApproach;
    }

    public void setTherapyApproach(String therapyApproach) {
        this.therapyApproach = therapyApproach;
    }

    public String getMedicalCategory() {
        return medicalCategory;
    }

    public void setMedicalCategory(String medicalCategory) {
        this.medicalCategory = medicalCategory;
    }

    public int getSupervisionHours() {
        return supervisionHours;
    }

    public void setSupervisionHours(int supervisionHours) {
        this.supervisionHours = supervisionHours;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Psychologist)) return false;
        if (!super.equals(o)) return false;
        Psychologist that = (Psychologist) o;
        return experienceYears == that.experienceYears &&
                supervisionHours == that.supervisionHours &&
                Objects.equals(licenseNumber, that.licenseNumber) &&
                Objects.equals(specialization, that.specialization);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), licenseNumber, specialization, experienceYears, supervisionHours);
    }

    @Override
    public String toString() {
        return "Psychologist{" +
                "id=" + getId() +
                ", fullName='" + getLastName() + " " + getFirstName() + '\'' +
                ", specialization='" + specialization + '\'' +
                '}';
    }
}