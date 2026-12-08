
package com.jobportal.model;

public class Company {

    private int companyId;
    private int recruiterId;
    private String companyName;
    private String description;
    private String website;
    private String location;

    public Company() {
    }

    public Company(int recruiterId, String companyName,
                   String description, String website,
                   String location) {
        this.recruiterId = recruiterId;
        this.companyName = companyName;
        this.description = description;
        this.website = website;
        this.location = location;
    }

    public int getCompanyId() {
        return companyId;
    }

    public void setCompanyId(int companyId) {
        this.companyId = companyId;
    }

    public int getRecruiterId() {
        return recruiterId;
    }

    public void setRecruiterId(int recruiterId) {
        this.recruiterId = recruiterId;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getWebsite() {
        return website;
    }

    public void setWebsite(String website) {
        this.website = website;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }
}
