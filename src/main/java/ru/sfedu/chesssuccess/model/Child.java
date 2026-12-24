package ru.sfedu.chesssuccess.model;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Сущность ребёнка — участника программ и мероприятий НКО.
 */
public class Child extends Person {

    private String disabilityType;
    private String cognitiveLevel;
    private String parentName;
    private String parentPhone;
    private String birthCertificateNumber;
    private String medicalInsurance;
    private String schoolOrKindergarten;
    private String medicalNotes;

    public Child() {
    }

    public Child(long id, String firstName, String lastName, String middleName,
                 LocalDate birthDate, String phone, String email,
                 String passportData, LocalDate registrationDate, String status,
                 String disabilityType, String cognitiveLevel, String parentName,
                 String parentPhone, String birthCertificateNumber,
                 String medicalInsurance, String schoolOrKindergarten, String medicalNotes) {
        super(id, firstName, lastName, middleName, birthDate, phone, email,
                passportData, registrationDate, status);
        this.disabilityType = disabilityType;
        this.cognitiveLevel = cognitiveLevel;
        this.parentName = parentName;
        this.parentPhone = parentPhone;
        this.birthCertificateNumber = birthCertificateNumber;
        this.medicalInsurance = medicalInsurance;
        this.schoolOrKindergarten = schoolOrKindergarten;
        this.medicalNotes = medicalNotes;
    }

    public String getDisabilityType() {
        return disabilityType;
    }

    public void setDisabilityType(String disabilityType) {
        this.disabilityType = disabilityType;
    }

    public String getCognitiveLevel() {
        return cognitiveLevel;
    }

    public void setCognitiveLevel(String cognitiveLevel) {
        this.cognitiveLevel = cognitiveLevel;
    }

    public String getParentName() {
        return parentName;
    }

    public void setParentName(String parentName) {
        this.parentName = parentName;
    }

    public String getParentPhone() {
        return parentPhone;
    }

    public void setParentPhone(String parentPhone) {
        this.parentPhone = parentPhone;
    }

    public String getBirthCertificateNumber() {
        return birthCertificateNumber;
    }

    public void setBirthCertificateNumber(String birthCertificateNumber) {
        this.birthCertificateNumber = birthCertificateNumber;
    }

    public String getMedicalInsurance() {
        return medicalInsurance;
    }

    public void setMedicalInsurance(String medicalInsurance) {
        this.medicalInsurance = medicalInsurance;
    }

    public String getSchoolOrKindergarten() {
        return schoolOrKindergarten;
    }

    public void setSchoolOrKindergarten(String schoolOrKindergarten) {
        this.schoolOrKindergarten = schoolOrKindergarten;
    }

    public String getMedicalNotes() {
        return medicalNotes;
    }

    public void setMedicalNotes(String medicalNotes) {
        this.medicalNotes = medicalNotes;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Child)) return false;
        if (!super.equals(o)) return false;
        Child child = (Child) o;
        return Objects.equals(disabilityType, child.disabilityType) &&
                Objects.equals(parentPhone, child.parentPhone) &&
                Objects.equals(birthCertificateNumber, child.birthCertificateNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), disabilityType, parentPhone, birthCertificateNumber);
    }

    @Override
    public String toString() {
        return "Child{" +
                "id=" + getId() +
                ", fullName='" + getLastName() + " " + getFirstName() + '\'' +
                ", disabilityType='" + disabilityType + '\'' +
                ", status='" + getStatus() + '\'' +
                '}';
    }
}