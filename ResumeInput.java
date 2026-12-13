package org.example.utilities;

import org.example.models.Candidate;
import java.util.ArrayList;
import java.util.Scanner;
public class ResumeInput {
    public Candidate collectResume(Scanner sc, int candidateId) {
        System.out.println("\n===== ENTER YOUR RESUME DETAILS =====");
        System.out.print("Enter your full name: ");
        String name = sc.nextLine();
        System.out.print("Enter your education: ");
        String education = sc.nextLine();
        System.out.print("Enter your years of experience: ");
        int experience = sc.nextInt();
        sc.nextLine();
        System.out.print("Enter your skills (separate with commas): ");
        String skillInput = sc.nextLine();
        ArrayList<String> skills = new ArrayList<>();
        String[] skillArray = skillInput.split(",");

        for (String skill : skillArray) {
            skills.add(skill.trim());
        }
        Candidate candidate = new Candidate(candidateId, name, education, experience, skills);
        return candidate;
    }
}
