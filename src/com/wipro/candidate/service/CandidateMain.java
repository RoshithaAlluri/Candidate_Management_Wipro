package com.wipro.candidate.service;

import java.util.ArrayList;
import java.util.Scanner;
import com.wipro.candidate.bean.CandidateBean;
import com.wipro.candidate.dao.CandidateDAO;
import com.wipro.candidate.util.WrongDataException;

public class CandidateMain {

    // --- 1. Business Logic: Add Candidate (unchanged core logic) ---
    public String addCandidate(CandidateBean candBean) {
        try {
            // Validation: Check Null or Empty Name
            if (candBean == null || candBean.getName() == null || candBean.getName().trim().length() < 2) {
                throw new WrongDataException();
            }
            // Validation: Check Marks Range (0 is valid, implies Absent)
            if (candBean.getM1() < 0 || candBean.getM1() > 100 || 
                candBean.getM2() < 0 || candBean.getM2() > 100 || 
                candBean.getM3() < 0 || candBean.getM3() > 100) {
                throw new WrongDataException();
            }

            CandidateDAO dao = new CandidateDAO();

            // Generate ID
            String generatedId = dao.generateCandidateId(candBean.getName());
            if (generatedId == null || generatedId.isEmpty()) return "Error: ID Generation Failed";
            candBean.setId(generatedId);

            // Compute Result and Grade (Based on Total)
            int total = candBean.getM1() + candBean.getM2() + candBean.getM3();
            if (total >= 240) {
                candBean.setResult("PASS");
                candBean.setGrade("Distinction");
            } else if (total >= 180) {
                candBean.setResult("PASS");
                candBean.setGrade("First Class");
            } else if (total >= 150) {
                candBean.setResult("PASS");
                candBean.setGrade("Second Class");
            } else if (total >= 105) {
                candBean.setResult("PASS");
                candBean.setGrade("Third Class");
            } else {
                candBean.setResult("FAIL");
                candBean.setGrade("No Grade");
            }

            // Save to DB
            String dbStatus = dao.addCandidate(candBean);

            if ("SUCCESS".equals(dbStatus)) {
                return candBean.getId() + ":" + candBean.getResult();
            } else {
                return "Error";
            }

        } catch (WrongDataException e) {
            return e.toString();
        }
    }

    // --- 2. Business Logic: Display Candidates ---
    public ArrayList<CandidateBean> displayAll(String criteria) {
        try {
            if ("PASS".equals(criteria) || "FAIL".equals(criteria) || "ALL".equals(criteria)) {
                return new CandidateDAO().getByResult(criteria);
            } else {
                throw new WrongDataException();
            }
        } catch (WrongDataException e) {
            return null;
        }
    }

    // --- 3. MAIN METHOD (Dynamic User Input) ---
    public static void main(String[] args) {
        CandidateMain service = new CandidateMain();
        Scanner sc = new Scanner(System.in);
        int choice = 0;
        final int SUBJECT_PASS_MARK = 35; // Standard passing mark for individual subjects

        System.out.println("--- CANDIDATE MANAGEMENT SYSTEM STARTED ---");

        do {
            System.out.println("\n--------------------------------");
            System.out.println("1. Add New Candidate");
            System.out.println("2. Display Candidates (ALL/PASS/FAIL)");
            System.out.println("3. Exit");
            System.out.print("Enter Choice: ");

            if (sc.hasNextInt()) {
                choice = sc.nextInt();
            } else {
                sc.next(); // Clear invalid input
                System.out.println("Invalid Input! Please enter a number.");
                continue;
            }

            switch (choice) {
                case 1:
                    // --- Case 1: Manual Entry with New Edge Cases ---
                    try {
                        System.out.print("Enter Name: ");
                        String name = sc.next();
                        
                        System.out.print("Enter Marks 1: ");
                        int m1 = sc.nextInt();
                        System.out.print("Enter Marks 2: ");
                        int m2 = sc.nextInt();
                        System.out.print("Enter Marks 3: ");
                        int m3 = sc.nextInt();

                        // --- NEW LOGIC: Check Attendance (0 Marks) ---
                        if (m1 == 0) System.out.println(">> Alert: Subject 1 not attended.");
                        if (m2 == 0) System.out.println(">> Alert: Subject 2 not attended.");
                        if (m3 == 0) System.out.println(">> Alert: Subject 3 not attended.");

                        // --- NEW LOGIC: Display Per-Subject Pass/Fail ---
                        System.out.println("\n--- Subject Status ---");
                        System.out.println("Subject 1: " + m1 + " [" + (m1 >= SUBJECT_PASS_MARK ? "PASS" : "FAIL") + "]");
                        System.out.println("Subject 2: " + m2 + " [" + (m2 >= SUBJECT_PASS_MARK ? "PASS" : "FAIL") + "]");
                        System.out.println("Subject 3: " + m3 + " [" + (m3 >= SUBJECT_PASS_MARK ? "PASS" : "FAIL") + "]");
                        System.out.println("----------------------");

                        CandidateBean cb = new CandidateBean();
                        cb.setName(name);
                        cb.setM1(m1);
                        cb.setM2(m2);
                        cb.setM3(m3);

                        // Call Service Method to Store in DB
                        String result = service.addCandidate(cb);
                        System.out.println(">> Final Database Result: " + result);
                        
                    } catch (Exception e) {
                        System.out.println(">> Error: Please enter valid numbers for marks.");
                        sc.nextLine(); // Clear buffer
                    }
                    break;

                case 2:
                    // --- Case 2: Display Records ---
                    System.out.print("Enter Criteria (ALL / PASS / FAIL): ");
                    String criteria = sc.next().toUpperCase();

                    ArrayList<CandidateBean> list = service.displayAll(criteria);

                    if (list == null || list.isEmpty()) {
                        System.out.println(">> No records found or Invalid Criteria.");
                    } else {
                        System.out.println("\nID\tNAME\tRESULT\tGRADE");
                        System.out.println("------------------------------------");
                        for (CandidateBean c : list) {
                            System.out.println(c.getId() + "\t" + c.getName() + "\t" + c.getResult() + "\t" + c.getGrade());
                        }
                    }
                    break;

                case 3:
                    System.out.println("Exiting Application...");
                    break;

                default:
                    System.out.println("Invalid Choice. Try 1, 2, or 3.");
            }

        } while (choice != 3);

        sc.close();
    }
}