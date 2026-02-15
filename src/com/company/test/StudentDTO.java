package com.company.test;

import java.util.List;

// Completer
public class StudentDTO {
    private int id;
    private String firsName;
    private String lastName;
    private int age;
    private String gender;
    private List<CoursDTO> inscriptions;

    public StudentDTO() {
    }

    // Getters / Setters

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getFirstName() {
        return firsName;
    }

    public void setFirstName(String firstName) {
        this.firsName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public List<CoursDTO> getInscriptions() {
        return inscriptions;
    }

    public void setInscriptions(List<CoursDTO> inscriptions) {
        this.inscriptions = inscriptions;
    }

}