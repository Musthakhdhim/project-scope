package org.example.service;

import org.example.model.ProjectScope;

import java.util.List;

public interface ProjectService {

    public int addProject(ProjectScope projectScope);
    public List<ProjectScope> getAllProjects() throws Exception;
    public ProjectScope searchProjectById(Long projectId) throws Exception;
    public List<ProjectScope> searchProjectByTrainerName(String trainerName) throws Exception;
    public boolean updateProject(ProjectScope projectScope) throws Exception;
    public boolean deleteProject(Long projectId) throws Exception;
    public List<ProjectScope> sortProjectsByTitle(String projectTitle);
    public List<ProjectScope> sortProjectByStatus(String status);

}
