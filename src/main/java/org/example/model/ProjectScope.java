package org.example.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProjectScope {

    private Long projectId;
    private String projectTitle;
    private String trainerName;
    private List<String> technologies;

    private LocalDate startDate;
    private LocalDate endDate;
    private String deliveryMode;
    private int participantCount;
    private TrainingStatus trainingStatus;
    private List<String> deliverables;
    private List<String> milestones;
    private String risks;
    private String remarks;
}
