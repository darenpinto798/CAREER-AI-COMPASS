package com.careercompass.model;

/**
 * Represents a skill-aligned and career-aligned industry certification recommendation from certifications.csv.
 */
public class CertificationRecommendation {

    private final String certificationId;
    private final String certificationName;
    private final String provider;
    private final String careerTrack;
    private final String skill;
    private final String level; // Entry, Associate, Professional
    private final String description;
    private final String officialUrl;

    public CertificationRecommendation(String certificationId, String certificationName, String provider,
                                       String careerTrack, String skill, String level,
                                       String description, String officialUrl) {
        this.certificationId = certificationId;
        this.certificationName = certificationName;
        this.provider = provider;
        this.careerTrack = careerTrack;
        this.skill = skill;
        this.level = level;
        this.description = description;
        this.officialUrl = officialUrl;
    }

    public String getCertificationId() {
        return certificationId;
    }

    public String getCertificationName() {
        return certificationName;
    }

    public String getProvider() {
        return provider;
    }

    public String getCareerTrack() {
        return careerTrack;
    }

    public String getSkill() {
        return skill;
    }

    public String getLevel() {
        return level;
    }

    public String getDescription() {
        return description;
    }

    public String getOfficialUrl() {
        return officialUrl;
    }
}
