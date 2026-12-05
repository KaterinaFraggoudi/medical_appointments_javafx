package com.example.project1;

public class UserProfile {
    private final String fullName;
    private final int age;
    private final String amka;
    private final String phone;
    private final String specialtyOrOccupation;
    private final String roleType; // "PATIENT" ή "DOCTOR"

    public UserProfile(String fullName,
                       int age,
                       String amka,
                       String phone,
                       String specialtyOrOccupation,
                       String roleType) {
        this.fullName = fullName;
        this.age = age;
        this.amka = amka;
        this.phone = phone;
        this.specialtyOrOccupation = specialtyOrOccupation;
        this.roleType = roleType;
    }

    public String getFullName() {
        return fullName;
    }

    public int getAge() {
        return age;
    }

    public String getAmka() {
        return amka;
    }

    public String getPhone() {
        return phone;
    }

    public String getSpecialtyOrOccupation() {
        return specialtyOrOccupation;
    }

    public String getRoleType() {
        return roleType;
    }
}