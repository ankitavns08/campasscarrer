
package com.careercompass.service;

import com.careercompass.data.AppData;
import com.careercompass.dao.DatabaseConnection;
import com.careercompass.model.AssessmentResult;
import com.careercompass.model.Career;
import com.careercompass.model.Progress;
import com.careercompass.model.RoadmapItem;
import com.careercompass.model.Student;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class RoadmapService {

    public Career getRecommendedCareer(Student student) {
        if (student == null) {
            return null;
        }

        AssessmentResult result = student.getAssessmentResult();
        Career existingCareer = result != null ? result.getRecommendedCareer() : student.getRecommendedCareer();

        if (!DatabaseConnection.isConfigured()) {
            return existingCareer;
        }

        if (existingCareer != null) {
            return resolveDatabaseCareerId(existingCareer);
        }

        // Load the student's top recommendation from Supabase when no in-session assessment exists.
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT c.career_id, c.career_name, c.description, r.match_percentage " +
                     "FROM public.recommendations r " +
                     "JOIN public.careers c ON c.career_id = r.career_id " +
                     "WHERE r.student_id = ? " +
                     "ORDER BY r.match_percentage DESC NULLS LAST, " +
                     "r.recommended_at DESC " +
                     "LIMIT 1")) {

            ps.setLong(1, Long.parseLong(student.getId()));

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Career career = new Career();
                    career.setId(String.valueOf(rs.getLong("career_id")));
                    career.setTitle(rs.getString("career_name"));
                    career.setDescription(rs.getString("description"));
                    double match = rs.getDouble("match_percentage");
                    if (!rs.wasNull() && student.getCareerMatchPercentage() <= 0) {
                        student.setCareerMatchPercentage(match);
                    }
                    enrichFromCatalog(career);
                    return career;
                }
            }
        } catch (SQLException | NumberFormatException e) {
            System.err.println(
                    "Could not load recommended career from Supabase: "
                            + e.getMessage());
        }

        return null;
    }

    private Career resolveDatabaseCareerId(Career existingCareer) {
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT career_id, career_name, description " +
                     "FROM public.careers " +
                     "WHERE LOWER(career_name) = LOWER(?) " +
                     "LIMIT 1")) {

            ps.setString(1, existingCareer.getTitle());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Career career = new Career();
                    career.setId(String.valueOf(rs.getLong("career_id")));
                    career.setTitle(rs.getString("career_name"));
                    career.setDescription(rs.getString("description"));
                    career.setRequiredSkills(existingCareer.getRequiredSkills());
                    career.setRelatedInterests(existingCareer.getRelatedInterests());
                    enrichFromCatalog(career);
                    return career;
                }
            }
        } catch (SQLException e) {
            System.err.println(
                    "Could not match career in Supabase: " + e.getMessage());
        }
        return existingCareer;
    }

    private void enrichFromCatalog(Career career) {
        if (career == null || career.getTitle() == null) {
            return;
        }
        Career catalogMatch = AppData.getCareers().values().stream()
                .filter(candidate -> candidate.getTitle() != null
                        && candidate.getTitle().equalsIgnoreCase(career.getTitle()))
                .findFirst()
                .orElse(null);
        if (catalogMatch == null) {
            return;
        }
        if (career.getRequiredSkills() == null || career.getRequiredSkills().isEmpty()) {
            career.setRequiredSkills(catalogMatch.getRequiredSkills());
        }
        if (career.getRelatedInterests() == null || career.getRelatedInterests().isEmpty()) {
            career.setRelatedInterests(catalogMatch.getRelatedInterests());
        }
        if (career.getDescription() == null || career.getDescription().isBlank()) {
            career.setDescription(catalogMatch.getDescription());
        }
    }

    public ArrayList<RoadmapItem> getRoadmap(Student student) {
        return getProgress(student).getRoadmapItems();
    }

    public ArrayList<RoadmapItem> getRoadmap(Career career) {
        ArrayList<RoadmapItem> roadmap = new ArrayList<>();

        if (career == null || career.getId() == null) {
            return roadmap;
        }
        if (!DatabaseConnection.isConfigured()) {
            return getInMemoryRoadmap(null, career);
        }

        final long careerId;
        try {
            careerId = Long.parseLong(career.getId());
        } catch (NumberFormatException e) {
            return getInMemoryRoadmap(null, career);
        }

        String sql =
                "SELECT roadmap_id, stage, skill_name " +
                "FROM public.roadmap " +
                "WHERE career_id = ? " +
                "ORDER BY roadmap_id";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, careerId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String stage = rs.getString("stage");
                    String skill = rs.getString("skill_name");

                    roadmap.add(new RoadmapItem(
                            String.valueOf(rs.getLong("roadmap_id")),
                            skill,
                            "Learn and practice " + skill + ".",
                            stage,
                            2,
                            false
                    ));
                }
            }
        } catch (SQLException e) {
            System.err.println(
                    "Could not load roadmap from Supabase: " + e.getMessage());
        }

        return roadmap;
    }

    public Progress getProgress(Student student) {
        Progress progress = new Progress();

        progress.setStudent(student);
        progress.setRoadmapItems(new ArrayList<>());

        if (student == null) {
            progress.setCompletionPercentage(0.0);
            return progress;
        }

        Career career = getRecommendedCareer(student);

        if (career == null) {
            progress.setCompletionPercentage(0.0);
            student.setProgress(progress);
            return progress;
        }

        progress.setCareerId(career.getId());
        progress.setId(student.getId() + "-" + career.getId());

        ArrayList<RoadmapItem> roadmap = new ArrayList<>();
        String sql =
                "SELECT r.roadmap_id, r.stage, r.skill_name, p.status " +
                "FROM public.roadmap r " +
                "LEFT JOIN LATERAL (" +
                "SELECT status FROM public.progress " +
                "WHERE student_id = ? AND roadmap_id = r.roadmap_id " +
                "ORDER BY updated_date DESC NULLS LAST LIMIT 1" +
                ") p ON TRUE " +
                "WHERE r.career_id = ? " +
                "ORDER BY r.roadmap_id";

        if (DatabaseConnection.isConfigured()) {
            try (Connection con = DatabaseConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setLong(1, Long.parseLong(student.getId()));
                ps.setLong(2, Long.parseLong(career.getId()));

                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        String skill = rs.getString("skill_name");
                        RoadmapItem item = new RoadmapItem(
                                String.valueOf(rs.getLong("roadmap_id")),
                                skill,
                                "Learn and practice " + skill + ".",
                                rs.getString("stage"),
                                2,
                                "Completed".equalsIgnoreCase(rs.getString("status"))
                        );
                        roadmap.add(item);
                    }
                }
            } catch (SQLException | NumberFormatException e) {
                System.err.println(
                        "Could not load roadmap progress: " + e.getMessage());
            }
        }

        if (roadmap.isEmpty()) {
            roadmap = getInMemoryRoadmap(student, career);
        }
        progress.setRoadmapItems(roadmap);
        updateCompletionPercentage(progress);
        student.setProgress(progress);

        return progress;
    }

    public int getCompletedCount(Student student) {
        int completed = 0;

        for (RoadmapItem item : getRoadmap(student)) {
            if (item.isCompleted()) {
                completed++;
            }
        }

        return completed;
    }

    public double getCompletionPercentage(Student student) {
        return getProgress(student).getCompletionPercentage();
    }

    public boolean setItemCompleted(
            Student student, String itemId, boolean completed) {

        if (student == null || itemId == null) {
            return false;
        }

        final long studentId;
        final long roadmapId;

        try {
            studentId = Long.parseLong(student.getId());
            roadmapId = Long.parseLong(itemId);
        } catch (NumberFormatException e) {
            return updateInMemoryProgress(student, itemId, completed);
        }

        String status = completed ? "Completed" : "Not Started";

        String updateSql =
                "UPDATE public.progress " +
                "SET status = ?, updated_date = CURRENT_TIMESTAMP " +
                "WHERE student_id = ? AND roadmap_id = ?";

        try (Connection con = DatabaseConnection.getConnection()) {
            con.setAutoCommit(false);

            try {
                int updated;

                try (PreparedStatement ps =
                             con.prepareStatement(updateSql)) {
                    ps.setString(1, status);
                    ps.setLong(2, studentId);
                    ps.setLong(3, roadmapId);
                    updated = ps.executeUpdate();
                }

                if (updated == 0) {
                    String insertSql =
                            "INSERT INTO public.progress " +
                            "(student_id, roadmap_id, status, updated_date) " +
                            "VALUES (?, ?, ?, CURRENT_TIMESTAMP)";

                    try (PreparedStatement ps =
                                 con.prepareStatement(insertSql)) {
                        ps.setLong(1, studentId);
                        ps.setLong(2, roadmapId);
                        ps.setString(3, status);
                        ps.executeUpdate();
                    }
                }

                con.commit();
                return true;

            } catch (SQLException e) {
                con.rollback();
                throw e;
            } finally {
                con.setAutoCommit(true);
            }

        } catch (SQLException e) {
            System.err.println(
                    "Could not save progress to Supabase: " + e.getMessage());
            return false;
        }
    }

    private void updateCompletionPercentage(Progress progress) {
        ArrayList<RoadmapItem> items = progress.getRoadmapItems();

        int total = items.size();
        int completed = 0;

        for (RoadmapItem item : items) {
            if (item.isCompleted()) {
                completed++;
            }
        }

        progress.setCompletionPercentage(
                total == 0 ? 0.0 : completed * 100.0 / total);
    }

    private ArrayList<RoadmapItem> getInMemoryRoadmap(Student student, Career career) {
        Career localCareer = AppData.getCareer(career.getId());
        if (localCareer == null) {
            localCareer = AppData.getCareers().values().stream()
                    .filter(candidate -> candidate.getTitle().equalsIgnoreCase(career.getTitle()))
                    .findFirst()
                    .orElse(null);
        }
        if (localCareer == null) {
            return new ArrayList<>();
        }

        ArrayList<RoadmapItem> defaults = AppData.getRoadmapForCareer(localCareer.getId());
        ArrayList<RoadmapItem> roadmap = new ArrayList<>();
        if (defaults == null) {
            return roadmap;
        }

        Progress previousProgress = student == null ? null : student.getProgress();
        for (RoadmapItem item : defaults) {
            boolean completed = false;
            if (previousProgress != null) {
                for (RoadmapItem previousItem : previousProgress.getRoadmapItems()) {
                    if (item.getId().equals(previousItem.getId())) {
                        completed = previousItem.isCompleted();
                        break;
                    }
                }
            }
            roadmap.add(new RoadmapItem(
                    item.getId(), item.getTitle(), item.getDescription(), item.getCategory(),
                    item.getDurationWeeks(), completed));
        }
        return roadmap;
    }

    private boolean updateInMemoryProgress(Student student, String itemId, boolean completed) {
        Progress progress = student.getProgress();
        if (progress == null) {
            return false;
        }
        for (RoadmapItem item : progress.getRoadmapItems()) {
            if (itemId.equals(item.getId())) {
                item.setCompleted(completed);
                updateCompletionPercentage(progress);
                return true;
            }
        }
        return false;
    }
}
