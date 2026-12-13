package org.example.models;

import java.util.ArrayList;

public class Resume {

    private String candidateName;
    private String education;
    private int experience;
    private ArrayList<String> skills;

    // Constructor
    public Resume(String candidateName, String education,
                  int experience, ArrayList<String> skills) {

        this.candidateName = candidateName;
        this.education = education;
        this.experience = experience;
        this.skills = skills;
    }

    // Getter methods
    public String getCandidateName() {
        return candidateName;
    }

    public String getEducation() {
        return education;
    }

    public int getExperience() {
        return experience;
    }

    public ArrayList<String> getSkills() {
        return skills;
    }
}
