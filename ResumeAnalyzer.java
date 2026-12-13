package org.example.interfaces;

import org.example.models.Candidate;
import org.example.models.Job;
import java.util.ArrayList;

public interface ResumeAnalyzer {
    double calculateMatchScore(Candidate candidate, Job job);
    ArrayList<String> findMissingSkills(Candidate candidate, Job job);
}
