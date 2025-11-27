package org.example.service.impl;

import org.example.dao.ProjectScopeDao;
import org.example.exception.IncompleteScopeException;
import org.example.exception.InvalidDateRangeException;
import org.example.exception.MissingRemarksException;
import org.example.model.ProjectScope;
import org.example.model.TrainingStatus;
import org.example.service.ProjectService;

import java.time.LocalDate;
import java.util.List;


public class ProjectScopeServiceImpl implements ProjectService {

    @Override
    public int addProject(ProjectScope projectScope) {
        return ProjectScopeDao.createProjectScope(projectScope);
    }

    @Override
    public List<ProjectScope> getAllProjects() throws Exception {
        return dao.findAll();
    }

    @Override
    public ProjectScope searchProjectById(Long projectId) throws Exception {
        ProjectScope p = dao.findById(projectId);
        if (p != null && p.getEndDate().isBefore(LocalDate.now())) {
            p.setTrainingStatus(TrainingStatus.COMPLETED);
            dao.update(p);
        }
        return p;
    }

    @Override
    public List<ProjectScope> searchProjectByTrainerName(String trainerName) throws Exception {
        return dao.findByTrainer(trainerName);    }

    @Override
    public boolean updateProject(ProjectScope projectScope) throws Exception {
        validate(projectScope, true);
        return dao.update(projectScope);
    }

    @Override
    public boolean deleteProject(Long projectId) throws Exception {
        return dao.delete(projectId);    }

    @Override
    public List<ProjectScope> sortProjectsByTitle(String projectTitle) {
        return List.of();
    }

    @Override
    public List<ProjectScope> sortProjectByStatus(String status) {
        return List.of();
    }

    private final ProjectScopeDao dao = new ProjectScopeDao();

    private void validate(ProjectScope p, boolean isUpdate) throws Exception {
        if (p.getStartDate().isAfter(p.getEndDate()) || p.getStartDate().isEqual(p.getEndDate())) {
            throw new InvalidDateRangeException("startDate must be before endDate.");
        }

        if (p.getEndDate().isBefore(LocalDate.now())) {
            p.setTrainingStatus(TrainingStatus.COMPLETED);
        }

        if (p.getTrainingStatus() == TrainingStatus.CANCELLED) {
            if (p.getRemarks() == null || p.getRemarks().trim().isEmpty()) {
                throw new MissingRemarksException("remarks are mandatory when status is Cancelled.");
            }
        }

        if (p.getDeliverables() == null || p.getDeliverables().isEmpty()
                || p.getMilestones() == null || p.getMilestones().isEmpty()) {
            throw new IncompleteScopeException("At least one deliverable and one milestone required.");
        }

    }
}
