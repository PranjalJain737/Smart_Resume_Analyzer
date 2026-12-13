package org.example.analyzer;

import org.example.interfaces.ResumeAnalyzer;
import org.example.models.Candidate;
import org.example.models.Job;
import java.util.ArrayList;

public class ResumeAnalyzerImpl implements ResumeAnalyzer {
    // Calculate resume matching percentage
    @Override
    public double calculateMatchScore(Candidate candidate, Job job) {
        ArrayList<String> candidateSkills = candidate.getSkills();
        ArrayList<String> requiredSkills = job.getRequiredSkills();

        if (requiredSkills.isEmpty()) {
            return 0;
        }
        int matchedSkills = 0;

        for (String skill : requiredSkills) {

            for (String candidateSkill : candidateSkills) {

                if (skill.equalsIgnoreCase(candidateSkill)) {
                    matchedSkills++;
                    break;
                }
            }
        }
        double score = (matchedSkills * 100.0) / requiredSkills.size();
        return score;
    }

    // Find skills missing from the candidate's resume
    @Override
    public ArrayList<String> findMissingSkills(Candidate candidate, Job job) {
        ArrayList<String> missingSkills = new ArrayList<>();

        for (String skill : job.getRequiredSkills()) {
            boolean found = false;

            for (String candidateSkill : candidate.getSkills()) {

                if (skill.equalsIgnoreCase(candidateSkill)) {
                    found = true;
                    break;
                }
            }

            if (!found) {
                missingSkills.add(skill);
            }
        }
        return missingSkills;
    }
}