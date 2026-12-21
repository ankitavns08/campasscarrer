package com.careercompass.data;

import com.careercompass.model.AssessmentQuestion;
import com.careercompass.model.Career;
import com.careercompass.model.RoadmapItem;
import com.careercompass.model.Skill;
import com.careercompass.model.Student;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

public final class AppData {
    private static final ArrayList<Student> REGISTERED_STUDENTS = new ArrayList<>();
    private static final LinkedHashMap<String, Career> CAREERS = new LinkedHashMap<>();
    private static final LinkedHashMap<String, ArrayList<Skill>> CAREER_REQUIRED_SKILLS = new LinkedHashMap<>();
    private static final ArrayList<AssessmentQuestion> ASSESSMENT_QUESTIONS = new ArrayList<>();
    private static final LinkedHashMap<String, ArrayList<RoadmapItem>> ROADMAPS = new LinkedHashMap<>();
        private static Student currentUser;

    static {
        initializeCareers();
        initializeAssessmentQuestions();
        initializeRoadmaps();
    }

    private AppData() {
    }

    public static ArrayList<Student> getRegisteredStudents() {
        return REGISTERED_STUDENTS;
    }

        public static Student getCurrentUser() {
                return currentUser;
        }

        public static void setCurrentUser(Student student) {
                currentUser = student;
        }

    public static LinkedHashMap<String, Career> getCareers() {
        return CAREERS;
    }

    public static Career getCareer(String careerId) {
        return CAREERS.get(careerId);
    }

    public static LinkedHashMap<String, ArrayList<Skill>> getCareerRequiredSkills() {
        return CAREER_REQUIRED_SKILLS;
    }

    public static ArrayList<AssessmentQuestion> getAssessmentQuestions() {
        return ASSESSMENT_QUESTIONS;
    }

    public static LinkedHashMap<String, ArrayList<RoadmapItem>> getRoadmaps() {
        return ROADMAPS;
    }

    public static ArrayList<RoadmapItem> getRoadmapForCareer(String careerId) {
        return ROADMAPS.get(careerId);
    }

    private static void initializeCareers() {
        addCareer(
                "software-developer",
                "Software Developer",
                "Designs, builds, tests, and maintains software applications.",
                List.of("Software design", "Problem solving", "Application development"),
                "Java", "OOP", "Data Structures and Algorithms", "Git", "REST API", "Software Testing"
        );
        addCareer(
                "data-analyst",
                "Data Analyst",
                "Collects, organizes, and interprets data to support decisions.",
                List.of("Data analysis", "Statistics", "Business insights"),
                "Statistics", "Python", "Spreadsheet Analysis", "Data Visualization", "Data Cleaning", "Critical Thinking"
        );
        addCareer(
                "ai-ml-engineer",
                "AI/ML Engineer",
                "Develops systems that learn from data and automate intelligent tasks.",
                List.of("Artificial intelligence", "Machine learning", "Mathematics"),
                "Python", "Mathematics", "Machine Learning", "Statistics", "Data Structures"
        );
        addCareer(
                "web-developer",
                "Web Developer",
                "Builds accessible, responsive websites and browser-based applications.",
                List.of("Website development", "User interfaces", "Digital experiences"),
                "HTML", "CSS", "JavaScript", "Responsive Design", "Web Accessibility", "Git"
        );
        addCareer(
                "cybersecurity-analyst",
                "Cybersecurity Analyst",
                "Protects computer systems and information by identifying and responding to security risks.",
                List.of("Cybersecurity", "Networks", "Digital forensics"),
                "Network Fundamentals", "Linux", "Security Analysis", "Cryptography", "Incident Response"
        );
    }

    private static void addCareer(String id, String title, String description,
                                  List<String> relatedInterests, String... skillNames) {
        ArrayList<Skill> requiredSkills = new ArrayList<>();
        for (String skillName : skillNames) {
            requiredSkills.add(new Skill(
                    id + "-" + toId(skillName),
                    skillName,
                    "A foundational skill for a " + title + ".",
                    title,
                    0
            ));
        }

        Career career = new Career(
                id,
                title,
                description,
                requiredSkills,
                new ArrayList<>(relatedInterests)
        );
        CAREERS.put(id, career);
        CAREER_REQUIRED_SKILLS.put(id, career.getRequiredSkills());
        ROADMAPS.put(id, new ArrayList<>());
    }

    private static void initializeAssessmentQuestions() {
        addQuestion("q1", "Which activity sounds most enjoyable to you?", "Interests",
                "Building an application", "Finding patterns in data", "Training an intelligent system", "Protecting a network");
        addQuestion("q2", "What kind of problem would you most like to solve?", "Problem Solving",
                "Fixing a software bug", "Explaining a trend with data", "Teaching a system to recognize patterns", "Investigating a security alert");
        addQuestion("q3", "Which task would you choose for a class project?", "Projects",
                "Create a desktop tool", "Analyze a public dataset", "Build a prediction model", "Review a system for risks");
        addQuestion("q4", "Which subject do you enjoy most?", "Academic Interests",
                "Programming", "Statistics", "Mathematics", "Computer networks");
        addQuestion("q5", "How do you prefer to work with information?", "Work Style",
                "Turn requirements into working software", "Summarize and visualize findings", "Experiment with models", "Inspect systems for weaknesses");
        addQuestion("q6", "Which result would feel most rewarding?", "Motivation",
                "A reliable application", "A clear, useful insight", "An accurate model", "A safer computer system");
        addQuestion("q7", "What would you most like to learn next?", "Learning Goals",
                "Software architecture", "Data visualization", "Machine learning", "Incident response");
        addQuestion("q8", "Which role in a team fits you best?", "Work Style",
                "Implementing features", "Checking evidence", "Experimenting with approaches", "Monitoring and investigating");
        addQuestion("q9", "Which challenge would keep you curious?", "Motivation",
                "Improving application performance", "Understanding why metrics changed", "Improving a model's predictions", "Tracing the cause of an intrusion");
        addQuestion("q10", "What do you enjoy creating most?", "Interests",
                "Programs and tools", "Charts and reports", "Predictive prototypes", "Security plans");
        addQuestion("q11", "Which work environment appeals to you?", "Work Preferences",
                "A product development team", "A research or business team", "An experimental technology team", "A security operations team");
        addQuestion("q12", "When learning a new technology, what do you do first?", "Learning Style",
                "Build a small working example", "Explore sample data", "Test a model or algorithm", "Study its risks and protections");
    }

    private static void addQuestion(String id, String questionText, String category, String... options) {
        ASSESSMENT_QUESTIONS.add(new AssessmentQuestion(
                id,
                questionText,
                category,
                new ArrayList<>(List.of(options))
        ));
    }

    private static void initializeRoadmaps() {
        addRoadmapItem("software-developer", "sd-1", "Java and Programming Foundations",
                "Practice Java syntax, methods, classes, and basic problem solving.", "Foundations", 4);
        addRoadmapItem("software-developer", "sd-2", "Object-Oriented Design and DSA",
                "Apply object-oriented principles and study core data structures and algorithms.", "Core Skills", 8);
        addRoadmapItem("software-developer", "sd-3", "Build and Test a Java Application",
                "Create a small application, use version control, and write tests.", "Portfolio Project", 6);

        addRoadmapItem("data-analyst", "da-1", "Statistics and Spreadsheet Skills",
                "Review descriptive statistics and organize data in spreadsheets.", "Foundations", 4);
        addRoadmapItem("data-analyst", "da-2", "Python Data Analysis and Visualization",
                "Clean datasets and communicate findings through clear visualizations.", "Core Skills", 8);
        addRoadmapItem("data-analyst", "da-3", "Complete an Exploratory Analysis",
                "Analyze a dataset and present evidence-based conclusions in a report.", "Portfolio Project", 5);

        addRoadmapItem("ai-ml-engineer", "ml-1", "Python and Mathematics Foundations",
                "Strengthen Python, linear algebra, probability, and calculus basics.", "Foundations", 6);
        addRoadmapItem("ai-ml-engineer", "ml-2", "Statistics and Machine Learning",
                "Study model evaluation, supervised learning, and core algorithms.", "Core Skills", 10);
        addRoadmapItem("ai-ml-engineer", "ml-3", "Train and Evaluate a Model",
                "Build a small machine-learning project and document its evaluation.", "Portfolio Project", 6);

        addRoadmapItem("web-developer", "web-1", "HTML and CSS Foundations",
                "Create structured pages and style them for different screen sizes.", "Foundations", 4);
        addRoadmapItem("web-developer", "web-2", "JavaScript and Browser Interfaces",
                "Build interactive, accessible browser experiences with JavaScript.", "Core Skills", 8);
        addRoadmapItem("web-developer", "web-3", "Publish a Responsive Website",
                "Design and implement a complete responsive site for a portfolio project.", "Portfolio Project", 5);

        addRoadmapItem("cybersecurity-analyst", "cy-1", "Networking and Linux Foundations",
                "Learn networking concepts, command-line use, and system fundamentals.", "Foundations", 6);
        addRoadmapItem("cybersecurity-analyst", "cy-2", "Security Monitoring and Analysis",
                "Practice threat identification, log analysis, and security fundamentals.", "Core Skills", 8);
        addRoadmapItem("cybersecurity-analyst", "cy-3", "Investigate a Security Scenario",
                "Document a simulated incident, findings, and recommended mitigations.", "Portfolio Project", 5);
    }

    private static void addRoadmapItem(String careerId, String id, String title,
                                       String description, String category, int durationWeeks) {
        ROADMAPS.get(careerId).add(new RoadmapItem(
                id,
                title,
                description,
                category,
                durationWeeks,
                false
        ));
    }

    private static String toId(String value) {
        return value.toLowerCase().replaceAll("[^a-z0-9]+", "-").replaceAll("(^-|-$)", "");
    }
}
