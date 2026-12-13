package org.example.models;

import java.util.ArrayList;
public class Job {
    private int jobId;
    private String jobTitle;
    private String companyName;
    private String description;
    private ArrayList<String> requiredSkills;
    private int minimumExperience;
    public Job(int jobId, String jobTitle, String companyName, String description, ArrayList<String> requiredSkills, int minimumExperience)
    {
        this.jobId = jobId;
        this.jobTitle = jobTitle;
        this.companyName = companyName;
        this.description = description;
        this.requiredSkills = requiredSkills;
        this.minimumExperience = minimumExperience;
    }
    public int getJobId() {
        return jobId;
    }
    public String getJobTitle() {
        return jobTitle;
    }
    public String getCompanyName() {
        return companyName;
    }
    public String getDescription() {
        return description;
    }
    public ArrayList<String> getRequiredSkills() {
        return requiredSkills;
    }
    public int getMinimumExperience() {
        return minimumExperience;
    }
}