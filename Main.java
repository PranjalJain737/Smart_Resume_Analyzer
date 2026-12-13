package org.example;

import org.example.models.User;
import org.example.models.Candidate;
import org.example.services.AuthService;
import org.example.utilities.ResumeInput;
import org.example.utilities.ResumeFileWriter;
import org.example.database.DatabaseManager;
import org.example.models.Recruiter;
import org.example.models.Job;
import org.example.utilities.JobInput;
import org.example.analyzer.ResumeAnalyzerImpl;
import org.example.interfaces.ResumeAnalyzer;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ExecutionException;
import java.util.ArrayList;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        AuthService authService = new AuthService();
        System.out.println("\n===== SMART RESUME ANALYZER =====");
        System.out.println("1. Register");
        System.out.println("2. Login");
        System.out.print("Enter choice: ");
        int choice = sc.nextInt();
        sc.nextLine();

        if (choice == 1) {
            System.out.print("Enter username: ");
            String username = sc.nextLine();
            System.out.print("Enter password: ");
            String password = sc.nextLine();
            authService.registerCandidate(username, password);
        }

        else if (choice == 2) {
            System.out.print("Enter username: ");
            String username = sc.nextLine();
            System.out.print("Enter password: ");
            String password = sc.nextLine();
            User user = authService.login(username, password);
            // CANDIDATE DASHBOARD

            if (user instanceof Candidate) {
                Candidate loggedInCandidate = (Candidate) user;
                boolean running = true;

                while (running) {
                    loggedInCandidate.showDashboard();
                    System.out.print("Enter choice: ");
                    int dashboardChoice = sc.nextInt();
                    sc.nextLine();

                    // Upload Resume
                    if (dashboardChoice == 1) {
                        ResumeInput resumeInput = new ResumeInput();
                        Candidate candidate = resumeInput.collectResume(sc, loggedInCandidate.getUserId());
                        ResumeFileWriter writer = new ResumeFileWriter();
                        writer.saveResume(candidate);
                        DatabaseManager database = new DatabaseManager();
                        database.saveCandidateProfile(candidate);
                    }

                    // Find Matching Jobs
                    else if (dashboardChoice == 2) {
                        DatabaseManager database = new DatabaseManager();
                        database.displayPublicJobs();
                        System.out.print("\nEnter Job ID to check your match: ");
                        int jobId = sc.nextInt();
                        sc.nextLine();
                        Candidate profile = database.getCandidateProfile(loggedInCandidate.getUserId());
                        Job job = database.getJobById(jobId);

                        if (profile == null) {
                            System.out.println("Please upload your resume first.");
                        }

                        else if (job == null) {
                            System.out.println("Invalid Job ID!");
                        }

                        else {
                            ResumeAnalyzer analyzer = new ResumeAnalyzerImpl();
                            double score = analyzer.calculateMatchScore(profile, job);
                            System.out.println("\n===== JOB MATCH RESULT =====");
                            System.out.println("Job: " + job.getJobTitle());
                            System.out.println("Company: " + job.getCompanyName());
                            System.out.println("Your Matching Score: " + score + "%");
                        }
                    }

                    // View Profile
                    else if (dashboardChoice == 3) {
                        DatabaseManager database = new DatabaseManager();
                        Candidate profile = database.getCandidateProfile(loggedInCandidate.getUserId());

                        if (profile != null) {
                            System.out.println("\n===== MY PROFILE =====");
                            System.out.println("Name: " + profile.getCandidateName());
                            System.out.println("Education: " + profile.getEducation());
                            System.out.println("Experience: " + profile.getExperience() + " years");
                            System.out.println("Skills: " + String.join(", ", profile.getSkills()));
                        }

                        else {
                            System.out.println("No resume profile found. Please upload your resume first.");
                        }
                    }

                    // Logout
                    else if (dashboardChoice == 4) {
                        System.out.println("Logged out successfully!");
                        running = false;
                    }

                    else {
                        System.out.println("This feature will be added in the next steps.");
                    }
                }
            }

            // RECRUITER DASHBOARD
            else if (user instanceof Recruiter) {
                boolean running = true;

                while (running) {
                    user.showDashboard();
                    System.out.print("Enter choice: ");
                    int dashboardChoice = sc.nextInt();
                    sc.nextLine();

                    // Post Job
                    if (dashboardChoice == 1) {
                        JobInput jobInput = new JobInput();
                        Job job = jobInput.collectJob(sc);
                        DatabaseManager database = new DatabaseManager();
                        database.saveJob(job, user.getUserId());
                    }

                    // View Candidates
                    else if (dashboardChoice == 2) {
                        DatabaseManager database = new DatabaseManager();
                        ArrayList<Candidate> candidates = database.getAllCandidateProfiles();
                        System.out.println("\n===== REGISTERED CANDIDATES =====");

                        if (candidates.isEmpty()) {
                            System.out.println("No candidates found.");
                        }

                        else {

                            for (Candidate candidate : candidates) {
                                System.out.println("\n----------------------------");
                                System.out.println("Candidate Name: " + candidate.getCandidateName());
                                System.out.println("Education: " + candidate.getEducation());
                                System.out.println("Experience: " + candidate.getExperience() + " years");
                                System.out.println("Skills: " + String.join(", ", candidate.getSkills()));
                            }
                            System.out.println("\n----------------------------");
                        }
                    }

                    // Rank Candidates
                    else if (dashboardChoice == 3) {
                        DatabaseManager database = new DatabaseManager();
                        database.displayPublicJobs();
                        System.out.print("\nEnter Job ID to rank candidates: ");
                        int jobId = sc.nextInt();
                        sc.nextLine();
                        Job job = database.getJobById(jobId);

                        if (job == null) {
                            System.out.println("Invalid Job ID!");
                        }

                        else {
                            ArrayList<Candidate> candidates = database.getAllCandidateProfiles();

                            if (candidates.isEmpty()) {
                                System.out.println("No candidates found.");
                            }

                            else {
                                ResumeAnalyzer analyzer = new ResumeAnalyzerImpl();
                                ArrayList<Double> scores = new ArrayList<>();
                                // Create a thread pool
                                ExecutorService executor = Executors.newFixedThreadPool(
                                        Math.min(candidates.size(), 3)
                                );

                                try {
                                    ArrayList<Future<Double>> results = new ArrayList<>();
                                    // Submit score calculations as separate tasks
                                    for (Candidate candidate : candidates) {
                                        Future<Double> result = executor.submit(
                                                () -> analyzer.calculateMatchScore(candidate, job)
                                        );
                                        results.add(result);
                                    }

                                    // Collect the calculated scores
                                    for (Future<Double> result : results) {
                                        scores.add(result.get());
                                    }

                                } catch (InterruptedException e) {
                                    Thread.currentThread().interrupt();
                                    System.out.println("Score calculation was interrupted.");

                                } catch (ExecutionException e) {
                                    System.out.println("Error calculating candidate scores: " + e.getMessage());

                                } finally {
                                    executor.shutdown();
                                }

                                // Sort candidates by score (highest first)
                                for (int i = 0; i < candidates.size() - 1; i++) {

                                    for (int j = 0; j < candidates.size() - i - 1; j++) {

                                        if (scores.get(j) < scores.get(j + 1)) {
                                            double tempScore = scores.get(j);
                                            scores.set(j, scores.get(j + 1));
                                            scores.set(j + 1, tempScore);
                                            Candidate tempCandidate = candidates.get(j);
                                            candidates.set(j, candidates.get(j + 1));
                                            candidates.set(j + 1, tempCandidate);
                                        }
                                    }
                                }

                                // Display ranking
                                System.out.println("\n===== CANDIDATE RANKING =====");
                                System.out.println("Job: " + job.getJobTitle());
                                System.out.println("Company: " + job.getCompanyName());

                                for (int i = 0; i < candidates.size(); i++) {
                                    System.out.println("\nRank: " + (i + 1));
                                    System.out.println("Candidate: " + candidates.get(i).getCandidateName());
                                    System.out.println("Matching Score: " + scores.get(i) + "%");
                                }
                            }
                        }
                    }

                    // View Reports
                    else if (dashboardChoice == 4) {
                        DatabaseManager database = new DatabaseManager();
                        int totalCandidates = database.getTotalCandidates();
                        int totalJobs = database.getTotalJobs();
                        System.out.println("\n===== RECRUITER REPORT =====");
                        System.out.println("Total Registered Candidates: " + totalCandidates);
                        System.out.println("Total Jobs Posted: " + totalJobs);

                        if (totalCandidates > 0 && totalJobs > 0) {
                            database.displayPublicJobs();
                            System.out.print("\nEnter Job ID for report: ");
                            int jobId = sc.nextInt();
                            sc.nextLine();
                            Job job = database.getJobById(jobId);

                            if (job == null) {
                                System.out.println("Invalid Job ID!");
                            }

                            else {
                                ArrayList<Candidate> candidates = database.getAllCandidateProfiles();
                                ResumeAnalyzer analyzer = new ResumeAnalyzerImpl();
                                double totalScore = 0;
                                double highestScore = -1;
                                Candidate bestCandidate = null;

                                for (Candidate candidate : candidates) {
                                    double score = analyzer.calculateMatchScore(candidate, job);
                                    totalScore = totalScore + score;

                                    if (score > highestScore) {
                                        highestScore = score;
                                        bestCandidate = candidate;
                                    }
                                }
                                double averageScore = totalScore / candidates.size();
                                System.out.println("\n===== JOB ANALYSIS REPORT =====");
                                System.out.println("Job Title: " + job.getJobTitle());
                                System.out.println("Company: " + job.getCompanyName());
                                System.out.println("Average Matching Score: " + averageScore + "%");
                                System.out.println("Highest Matching Score: " + highestScore + "%");

                                if (bestCandidate != null) {
                                    System.out.println("Best Matched Candidate: " +
                                            bestCandidate.getCandidateName());
                                }
                            }
                        }

                        else {
                            System.out.println(
                                    "Not enough candidate profiles or jobs to generate a report.");
                        }
                    }

                    // Logout
                    else if (dashboardChoice == 5) {
                        System.out.println("Logged out successfully!");
                        running = false;
                    }

                    else {
                        System.out.println("This feature will be added in the next steps.");
                    }
                }
            }
        }

        else {
            System.out.println("Invalid choice!");
        }

        sc.close();
    }
}
