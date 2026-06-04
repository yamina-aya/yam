package com.yaminaaya.crowdfunding.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

public class ProjectBean implements Serializable {
    private static final long serialVersionUID = 1L;

    private long id;
    private String title;
    private String type;
    private String category;
    private String description;
    private BigDecimal estimatedBudget;
    private String currency;
    private String region;
    private LocalDate targetDate;
    private BigDecimal minContribution;
    private BigDecimal maxContribution;
    private String fundingModel;
    private String visibility;
    private boolean sharedProject;
    private Integer teamSize;
    private String contactPreference;
    private String websiteUrl;
    private String repositoryUrl;
    private String tags;
    private String status;
    private String ownerUsernames;

    
    
    
    
    
    
    
    private String preferredCurrency;

    public String getPreferredCurrency() {
        return preferredCurrency;
    }
    public void setPreferredCurrency(String preferredCurrency) {
        this.preferredCurrency = preferredCurrency;
    }
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getEstimatedBudget() {
        return estimatedBudget;
    }

    public void setEstimatedBudget(BigDecimal estimatedBudget) {
        this.estimatedBudget = estimatedBudget;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        this.region = region;
    }

    public LocalDate getTargetDate() {
        return targetDate;
    }

    public void setTargetDate(LocalDate targetDate) {
        this.targetDate = targetDate;
    }

    public BigDecimal getMinContribution() {
        return minContribution;
    }

    public void setMinContribution(BigDecimal minContribution) {
        this.minContribution = minContribution;
    }

    public BigDecimal getMaxContribution() {
        return maxContribution;
    }

    public void setMaxContribution(BigDecimal maxContribution) {
        this.maxContribution = maxContribution;
    }

    public String getFundingModel() {
        return fundingModel;
    }

    public void setFundingModel(String fundingModel) {
        this.fundingModel = fundingModel;
    }

    public String getVisibility() {
        return visibility;
    }

    public void setVisibility(String visibility) {
        this.visibility = visibility;
    }

    public boolean isSharedProject() {
        return sharedProject;
    }

    public void setSharedProject(boolean sharedProject) {
        this.sharedProject = sharedProject;
    }

    public Integer getTeamSize() {
        return teamSize;
    }

    public void setTeamSize(Integer teamSize) {
        this.teamSize = teamSize;
    }

    public String getContactPreference() {
        return contactPreference;
    }

    public void setContactPreference(String contactPreference) {
        this.contactPreference = contactPreference;
    }

    public String getWebsiteUrl() {
        return websiteUrl;
    }

    public void setWebsiteUrl(String websiteUrl) {
        this.websiteUrl = websiteUrl;
    }

    public String getRepositoryUrl() {
        return repositoryUrl;
    }

    public void setRepositoryUrl(String repositoryUrl) {
        this.repositoryUrl = repositoryUrl;
    }

    public String getTags() {
        return tags;
    }

    public void setTags(String tags) {
        this.tags = tags;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getOwnerUsernames() {
        return ownerUsernames;
    }

    public void setOwnerUsernames(String ownerUsernames) {
        this.ownerUsernames = ownerUsernames;
    }
}
