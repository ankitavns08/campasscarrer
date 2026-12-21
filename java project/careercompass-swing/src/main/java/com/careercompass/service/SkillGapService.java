package com.careercompass.service;

import com.careercompass.data.AppData;
import com.careercompass.model.AssessmentResult;
import com.careercompass.model.Career;
import com.careercompass.model.Skill;
import com.careercompass.model.Student;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

public class SkillGapService {
    private static final int NEXT_SKILL_LIMIT = 3;

    public Analysis analyze(Student student) {
        ArrayList<Skill> currentSkills = new ArrayList<>();
        if (student != null && student.getSkills() != null) {
            currentSkills.addAll(student.getSkills());
        }

        Career targetCareer = getAssessedCareer(student);
        if (targetCareer == null) {
            return new Analysis(null, currentSkills, new ArrayList<>(), new ArrayList<>());
        }

        ArrayList<Skill> requiredSkills = resolveRequiredSkills(targetCareer);

        Set<String> currentSkillNames = new HashSet<>();
        for (Skill skill : currentSkills) {
            if (skill != null && skill.getName() != null) {
                currentSkillNames.add(normalize(skill.getName()));
            }
        }

        ArrayList<Skill> missingSkills = new ArrayList<>();
        for (Skill requiredSkill : requiredSkills) {
            if (requiredSkill != null && requiredSkill.getName() != null
                    && !currentSkillNames.contains(normalize(requiredSkill.getName()))) {
                missingSkills.add(requiredSkill);
            }
        }

        ArrayList<Skill> nextSkills = new ArrayList<>(
                missingSkills.subList(0, Math.min(NEXT_SKILL_LIMIT, missingSkills.size()))
        );
        return new Analysis(targetCareer, currentSkills, missingSkills, nextSkills);
    }

    private ArrayList<Skill> resolveRequiredSkills(Career targetCareer) {
        ArrayList<Skill> requiredSkills = AppData.getCareerRequiredSkills().get(targetCareer.getId());
        if (requiredSkills != null && !requiredSkills.isEmpty()) {
            return requiredSkills;
        }
        if (targetCareer.getRequiredSkills() != null && !targetCareer.getRequiredSkills().isEmpty()) {
            return targetCareer.getRequiredSkills();
        }
        if (targetCareer.getTitle() != null) {
            for (Career candidate : AppData.getCareers().values()) {
                if (candidate.getTitle() != null
                        && candidate.getTitle().equalsIgnoreCase(targetCareer.getTitle())) {
                    return candidate.getRequiredSkills();
                }
            }
        }
        return new ArrayList<>();
    }

    private Career getAssessedCareer(Student student) {
        if (student == null) {
            return null;
        }
        AssessmentResult result = student.getAssessmentResult();
        if (result != null && result.getRecommendedCareer() != null) {
            return result.getRecommendedCareer();
        }
        if (student.getRecommendedCareer() != null) {
            return student.getRecommendedCareer();
        }
        return new RoadmapService().getRecommendedCareer(student);
    }

    private String normalize(String skillName) {
        return skillName.trim().toLowerCase(java.util.Locale.ROOT);
    }

    public static final class Analysis {
        private final Career targetCareer;
        private final ArrayList<Skill> currentSkills;
        private final ArrayList<Skill> missingSkills;
        private final ArrayList<Skill> recommendedSkills;

        private Analysis(Career targetCareer, ArrayList<Skill> currentSkills,
                         ArrayList<Skill> missingSkills, ArrayList<Skill> recommendedSkills) {
            this.targetCareer = targetCareer;
            this.currentSkills = new ArrayList<>(currentSkills);
            this.missingSkills = new ArrayList<>(missingSkills);
            this.recommendedSkills = new ArrayList<>(recommendedSkills);
        }

        public Career getTargetCareer() {
            return targetCareer;
        }

        public ArrayList<Skill> getCurrentSkills() {
            return new ArrayList<>(currentSkills);
        }

        public ArrayList<Skill> getMissingSkills() {
            return new ArrayList<>(missingSkills);
        }

        public ArrayList<Skill> getRecommendedSkills() {
            return new ArrayList<>(recommendedSkills);
        }

        public int getMissingSkillCount() {
            return missingSkills.size();
        }
    }
}
