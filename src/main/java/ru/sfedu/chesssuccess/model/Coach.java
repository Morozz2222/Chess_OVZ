package ru.sfedu.chesssuccess.model;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Сущность шахматного тренера/педагога (наследуется от Person).
 */
public class Coach extends Person {

    private String specialization;
    private int experienceYears;
    private double rating;
    private String education;
    private String sportsTitle;
    private String certificates;
    private double hourlyRate;

    public Coach() {
    }

    public Coach(long id, String firstName, String lastName, String middleName,
                 LocalDate birthDate, String phone, String email,
                 String passportData, LocalDate registrationDate, String status,
                 String specialization, int experienceYears, double rating,
                 String education, String sportsTitle, String certificates, double hourlyRate) {
        super(id, firstName, lastName, middleName, birthDate, phone, email,
                passportData, registrationDate, status);
        this.specialization = specialization;
        this.experienceYears = experienceYears;
        this.rating = rating;
        this.education = education;
        this.sportsTitle = sportsTitle;
        this.certificates = certificates;
        this.hourlyRate = hourlyRate;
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

    public double getRating() {
        return rating;
    }

    public void setRating(double rating) {
        this.rating = rating;
    }

    public String getEducation() {
        return education;
    }

    public void setEducation(String education) {
        this.education = education;
    }

    public String getSportsTitle() {
        return sportsTitle;
    }

    public void setSportsTitle(String sportsTitle) {
        this.sportsTitle = sportsTitle;
    }

    public String getCertificates() {
        return certificates;
    }

    public void setCertificates(String certificates) {
        this.certificates = certificates;
    }

    public double getHourlyRate() {
        return hourlyRate;
    }

    public void setHourlyRate(double hourlyRate) {
        this.hourlyRate = hourlyRate;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Coach)) return false;
        if (!super.equals(o)) return false;
        Coach coach = (Coach) o;
        return experienceYears == coach.experienceYears &&
                Double.compare(coach.rating, rating) == 0 &&
                Objects.equals(specialization, coach.specialization) &&
                Objects.equals(sportsTitle, coach.sportsTitle);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), specialization, experienceYears, rating, sportsTitle);
    }

    @Override
    public String toString() {
        return "Coach{" +
                "id=" + getId() +
                ", fullName='" + getLastName() + " " + getFirstName() + '\'' +
                ", sportsTitle='" + sportsTitle + '\'' +
                ", rating=" + rating +
                '}';
    }
}