package org.example.dao;

import org.example.config.DBUtil;
import org.example.model.ProjectScope;
import org.example.model.TrainingStatus;

import java.sql.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ProjectScopeDao {

    public static void createTableIfNotExists() {
        String sql = "CREATE TABLE IF NOT EXISTS project_scopes (" +
                "id SERIAL PRIMARY KEY, " +
                "project_title VARCHAR(255) NOT NULL, " +
                "trainer_name VARCHAR(255) NOT NULL, " +
                "technologies TEXT[], " +
                "start_date DATE, " +
                "end_date DATE, " +
                "delivery_mode VARCHAR(50), " +
                "participants_count INT, " +
                "training_status VARCHAR(50), " +
                "deliverables TEXT[], " +
                "milestones TEXT[], " +
                "risks TEXT, " +
                "remarks TEXT" +
                ");";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement psmt = conn.prepareStatement(sql)) {
            psmt.execute();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public static int createProjectScope(ProjectScope projectScope) {
        String sql="INSERT INTO project_scopes " +
                "(project_title, trainer_name, technologies, start_date, end_date, delivery_mode, participants_count, " +
                "training_status, deliverables, milestones, risks, remarks) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try(Connection conn=DBUtil.getConnection();
            PreparedStatement psmt=conn.prepareStatement(sql)) {
            psmt.setString(1, projectScope.getProjectTitle());
            psmt.setString(2, projectScope.getTrainerName());
            psmt.setArray(3, conn.createArrayOf("VARCHAR", projectScope.getTechnologies().toArray()));
            psmt.setObject(4, projectScope.getStartDate());
            psmt.setObject(5, projectScope.getEndDate());
            psmt.setString(6, projectScope.getDeliveryMode());
            psmt.setInt(7, projectScope.getParticipantCount());
            psmt.setString(8, projectScope.getTrainingStatus().name());
            psmt.setArray(9, conn.createArrayOf("VARCHAR", projectScope.getDeliverables().toArray()));
            psmt.setArray(10, conn.createArrayOf("VARCHAR", projectScope.getMilestones().toArray()));
            psmt.setString(11, projectScope.getRisks());
            psmt.setString(12, projectScope.getRemarks());

            int rows=psmt.executeUpdate();
            System.out.println("Rows inserted: "+rows);
            return rows;

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<ProjectScope> findAll() throws Exception {
        String sql = "SELECT * FROM project_scopes ORDER BY id";
//        String sql = "SELECT * FROM project_scopes";

        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<ProjectScope> list = new ArrayList<>();
            while (rs.next()) list.add(mapRow(rs));
            return list;
        }
    }

    public ProjectScope findById(Long id) throws Exception {
        String sql = "SELECT * FROM project_scopes WHERE id = ?";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public List<ProjectScope> findByTrainer(String trainer) throws Exception {
        String sql = "SELECT * FROM project_scopes WHERE LOWER(trainer_name) = LOWER(?) ORDER BY id";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, trainer);
            try (ResultSet rs = ps.executeQuery()) {
                List<ProjectScope> list = new ArrayList<>();
                while (rs.next()) list.add(mapRow(rs));
                return list;
            }
        }
    }

    public boolean update(ProjectScope p) throws Exception {
        String sql = "UPDATE project_scopes SET " +
                "project_title=?, trainer_name=?, technologies=?, start_date=?, end_date=?, delivery_mode=?, " +
                "participants_count=?, training_status=?, deliverables=?, milestones=?, risks=?, remarks=? " +
                "WHERE id=?";

        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getProjectTitle());
            ps.setString(2, p.getTrainerName());
            ps.setString(3, join(p.getTechnologies()));
            ps.setDate(4, Date.valueOf(p.getStartDate()));
            ps.setDate(5, Date.valueOf(p.getEndDate()));
            ps.setString(6, p.getDeliveryMode());
            ps.setInt(7, p.getParticipantCount());
            ps.setString(8, p.getTrainingStatus().name());
            ps.setString(9, join(p.getDeliverables()));
            ps.setString(10, join(p.getMilestones()));
            ps.setString(11, p.getRisks());
            ps.setString(12, p.getRemarks());
            ps.setLong(13, p.getProjectId());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(Long id) throws Exception {
        String sql = "DELETE FROM project_scopes WHERE id = ?";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public List<ProjectScope> sortByStartDate() throws Exception {
        String sql = "SELECT * FROM project_scopes ORDER BY start_date";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<ProjectScope> list = new ArrayList<>();
            while (rs.next()) list.add(mapRow(rs));
            return list;
        }
    }
    public List<ProjectScope> sortByStatus() throws Exception {
        String sql = "SELECT * FROM project_scopes ORDER BY training_status, end_date";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<ProjectScope> list = new ArrayList<>();
            while (rs.next()) list.add(mapRow(rs));
            return list;
        }
    }

    public List<ProjectScope> sortByTitle() throws Exception {
        String sql = "SELECT * FROM project_scopes ORDER BY LOWER(project_title)";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<ProjectScope> list = new ArrayList<>();
            while (rs.next()) list.add(mapRow(rs));
            return list;
        }
    }


    private ProjectScope mapRow(ResultSet rs) throws Exception {
        ProjectScope p = new ProjectScope();
        p.setProjectId(rs.getLong("id"));
        p.setProjectTitle(rs.getString("project_title"));
        p.setTrainerName(rs.getString("trainer_name"));
        p.setTechnologies(split(rs.getString("technologies")));
        p.setStartDate(rs.getDate("start_date").toLocalDate());
        p.setEndDate(rs.getDate("end_date").toLocalDate());
        p.setDeliveryMode(rs.getString("delivery_mode"));
        p.setParticipantCount(rs.getInt("participants_count"));
        p.setTrainingStatus(TrainingStatus.valueOf(rs.getString("training_status")));
        p.setDeliverables(split(rs.getString("deliverables")));
        p.setMilestones(split(rs.getString("milestones")));
        p.setRisks(rs.getString("risks"));
        p.setRemarks(rs.getString("remarks"));
        return p;
    }

    private static List<String> split(String s) {
        if (s == null || s.trim().isEmpty()) return new ArrayList<>();
        return new ArrayList<>(Arrays.asList(s.split("\\|")));
    }

    private static final String joinKey = "|";

    private static String join(List<String> list) {
        return list==null ?"":String.join(joinKey, list);
    }


}
