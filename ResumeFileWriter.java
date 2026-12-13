package org.example.utilities;

import org.example.models.Candidate;
import java.io.FileWriter;
import java.io.IOException;
public class ResumeFileWriter {
    public void saveResume(Candidate candidate) {
        String fileName = "resumes/" + candidate.getCandidateName().replace(" ", "_") + ".txt";

        try {
            FileWriter writer = new FileWriter(fileName);
            writer.write("Name: " + candidate.getCandidateName() + "\n");
            writer.write("Education: " + candidate.getEducation() + "\n");
            writer.write("Experience: " + candidate.getExperience() + "\n");
            writer.write("Skills: " + String.join(", ", candidate.getSkills()) + "\n");
            writer.close();
            System.out.println("Resume saved successfully!");
            System.out.println("File location: " + fileName);
        }

        catch (IOException e) {
            System.out.println("Error saving resume!");
            System.out.println(e.getMessage());
        }
    }
}
