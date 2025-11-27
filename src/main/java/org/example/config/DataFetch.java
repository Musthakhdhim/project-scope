package org.example.config;

import org.example.model.ProjectScope;
import org.example.model.TrainingStatus;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;

public class DataFetch {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    public static ProjectScope promptProject(Scanner sc, Long existingId) {
        System.out.print("Project Title: ");
        String title = sc.nextLine().trim();

        System.out.print("Trainer Name: ");
        String trainer = sc.nextLine().trim();

        System.out.print("Technologies (comma separated): ");
        List<String> tech = toList(sc.nextLine());

        System.out.print("Start Date (DD-MM-YYYY): ");
        String start = sc.nextLine().trim();

        System.out.print("End Date (DD-MM-YYYY): ");
        String end = sc.nextLine().trim();

        System.out.print("Delivery Mode (ONLINE/OFFLINE/HYBRID): ");
        String mode = sc.nextLine().trim();

        System.out.print("Participants Count: ");
        int participants = Integer.parseInt(sc.nextLine().trim());

        System.out.print("Training Status (PENDING/ONGOING/COMPLETED/CANCELLED): ");
        String status = sc.nextLine().trim();

        System.out.print("Deliverables (comma separated): ");
        List<String> deliverables = toList(sc.nextLine());

        System.out.print("Milestones (comma separated): ");
        List<String> milestones = toList(sc.nextLine());

        System.out.print("Risks (comma separated, optional): ");
        String risks = sc.nextLine();

        System.out.print("Remarks (optional/mandatory if Cancelled): ");
        String remarks = sc.nextLine();

        ProjectScope p = fromFields(title, trainer, tech, start, end, mode, participants, status, deliverables, milestones, risks, remarks);
        if (existingId != null) p.setProjectId(existingId);
        return p;
    }

    public static ProjectScope fromFields(
            String title, String trainer, List<String> technologies,
            String start, String end, String mode,
            int participants, String status,
            List<String> deliverables, List<String> milestones, String risks,
            String remarks) {

        ProjectScope p = new ProjectScope();
        p.setProjectTitle(title);
        p.setTrainerName(trainer);
        p.setTechnologies(technologies);
        p.setStartDate(LocalDate.parse(start, FMT));
        p.setEndDate(LocalDate.parse(end, FMT));
        p.setDeliveryMode(mode);
        p.setParticipantCount(participants);
        p.setTrainingStatus(TrainingStatus.valueOf(status));
        p.setDeliverables(deliverables);
        p.setMilestones(milestones);
        p.setRisks(risks == null ? " " : risks);
        p.setRemarks(remarks);
        return p;
    }

    private static List<String> toList(String s) {
        if (s == null || s.trim().isEmpty()) return Arrays.asList();
        return Arrays.stream(s.split(","))
                .map(String::trim)
                .filter(x -> !x.isEmpty())
                .collect(Collectors.toList());
    }
}
