package org.example.utilities;

import org.example.models.Job;
import java.util.ArrayList;
import java.util.Scanner;
public class JobInput {
    public Job collectJob(Scanner sc) {
        System.out.println("\n===== POST A NEW JOB =====");
        System.out.print("Enter job title: ");
        String title = sc.nextLine();
        System.out.print("Enter company name: ");
        String company = sc.nextLine();
        System.out.print("Enter job description: ");
        String description = sc.nextLine();
        System.out.print("Enter required skills (separate with commas): ");
        String skillInput = sc.nextLine();
        ArrayList<String> skills = new ArrayList<>();
        String[] skillArray = skillInput.split(",");
        for (String skill : skillArray) {
            skills.add(skill.trim());
        }
        System.out.print("Enter minimum experience in years: ");
        int experience = sc.nextInt();
        sc.nextLine();
        Job job = new Job(0, title, company, description, skills, experience);
        return job;
    }
}
