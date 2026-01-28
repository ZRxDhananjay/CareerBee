package com.example.careerbee1.Model;

public class JobApplicationModel {

    private String name;
    private String email;
    private String skills;
    private String experience;
    private String education;
    private String linkedIn;
    private String resume;

    // Required empty constructor for Firebase
    public JobApplicationModel() { }

    public JobApplicationModel(String name, String email, String skills, String experience,
                               String education, String linkedIn, String resume) {
        this.name = name;
        this.email = email;
        this.skills = skills;
        this.experience = experience;
        this.education = education;
        this.linkedIn = linkedIn;
        this.resume = resume;
    }

    // Getters and setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getSkills() { return skills; }
    public void setSkills(String skills) { this.skills = skills; }

    public String getExperience() { return experience; }
    public void setExperience(String experience) { this.experience = experience; }

    public String getEducation() { return education; }
    public void setEducation(String education) { this.education = education; }

    public String getLinkedIn() { return linkedIn; }
    public void setLinkedIn(String linkedIn) { this.linkedIn = linkedIn; }

    public String getResume() { return resume; }
    public void setResume(String resume) { this.resume = resume; }
}
