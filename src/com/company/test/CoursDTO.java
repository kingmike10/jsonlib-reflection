package com.company.test;

import com.company.jsonlib.annotations.Ignore;

// Completer
public class CoursDTO {
    private String code;
    private String name;
    private String description;
    @Ignore
    private int maxStudents;

    public CoursDTO() {
    }
    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getMaxStudents() {
        return maxStudents;
    }

    public void setMaxStudents(int maxStudents) {
        this.maxStudents = maxStudents;
    }

}
