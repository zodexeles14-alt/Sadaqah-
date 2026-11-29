package com.zodexele.sadaqah;


import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

    @Entity
    @Table(name = "projects")
    public class Project {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        @Column(name = "title", nullable = false, length = 200)
        private String title;

        @Column(name = "slug", nullable = false, unique = true, length = 220)
        private String slug;

        @Column(name = "category", nullable = false, length = 80)
        private String category;

        @Column(name = "short_summary", nullable = false, length = 500)
        private String shortSummary;

        @Column(name = "full_description", nullable = false, columnDefinition = "TEXT")
        private String fullDescription;

        @Column(name = "target_amount", nullable = false, precision = 14, scale = 2)
        private BigDecimal targetAmount;

        @Column(name = "raised_amount", nullable = false, precision = 14, scale = 2)
        private BigDecimal raisedAmount;

        @Column(name = "currency", nullable = false, length = 10)
        private String currency;

        @Column(name = "unit_cost", precision = 14, scale = 2)
        private BigDecimal unitCost;

        @Column(name = "unit_label", length = 100)
        private String unitLabel;

        @Column(name = "impact_count", nullable = false)
        private Integer impactCount;

        @Column(name = "show_impact_stat", nullable = false)
        private Boolean showImpactStat;

        @Column(name = "is_active", nullable = false)
        private Boolean isActive;

        @Column(name = "created_at", nullable = false, updatable = false)
        private OffsetDateTime createdAt;

        @Column(name = "updated_at", nullable = false)
        private OffsetDateTime updatedAt;

        public Project() {
        }

        public Project(String title, String slug, String category, String shortSummary,
                       String fullDescription, BigDecimal targetAmount, String currency,
                       BigDecimal unitCost, String unitLabel) {
            this.title = title;
            this.slug = slug;
            this.category = category;
            this.shortSummary = shortSummary;
            this.fullDescription = fullDescription;
            this.targetAmount = targetAmount;
            this.currency = currency;
            this.unitCost = unitCost;
            this.unitLabel = unitLabel;
        }

        @PrePersist
        protected void onCreate() {
            OffsetDateTime now = OffsetDateTime.now();
            if (this.raisedAmount == null) {
                this.raisedAmount = BigDecimal.ZERO;
            }
            if (this.currency == null) {
                this.currency = "UGX";
            }
            if (this.impactCount == null) {
                this.impactCount = 0;
            }
            if (this.showImpactStat == null) {
                this.showImpactStat = false;
            }
            if (this.isActive == null) {
                this.isActive = true;
            }
            if (this.createdAt == null) {
                this.createdAt = now;
            }
            if (this.updatedAt == null) {
                this.updatedAt = now;
            }
        }

        @PreUpdate
        protected void onUpdate() {
            this.updatedAt = OffsetDateTime.now();
            if (this.impactCount != null && this.impactCount > 0) {
                this.showImpactStat = true;
            }
        }

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public String getSlug() {
            return slug;
        }

        public void setSlug(String slug) {
            this.slug = slug;
        }

        public String getCategory() {
            return category;
        }

        public void setCategory(String category) {
            this.category = category;
        }

        public String getShortSummary() {
            return shortSummary;
        }

        public void setShortSummary(String shortSummary) {
            this.shortSummary = shortSummary;
        }

        public String getFullDescription() {
            return fullDescription;
        }

        public void setFullDescription(String fullDescription) {
            this.fullDescription = fullDescription;
        }

        public BigDecimal getTargetAmount() {
            return targetAmount;
        }

        public void setTargetAmount(BigDecimal targetAmount) {
            this.targetAmount = targetAmount;
        }

        public BigDecimal getRaisedAmount() {
            return raisedAmount;
        }

        public void setRaisedAmount(BigDecimal raisedAmount) {
            this.raisedAmount = raisedAmount;
        }

        public String getCurrency() {
            return currency;
        }

        public void setCurrency(String currency) {
            this.currency = currency;
        }

        public BigDecimal getUnitCost() {
            return unitCost;
        }

        public void setUnitCost(BigDecimal unitCost) {
            this.unitCost = unitCost;
        }

        public String getUnitLabel() {
            return unitLabel;
        }

        public void setUnitLabel(String unitLabel) {
            this.unitLabel = unitLabel;
        }

        public Integer getImpactCount() {
            return impactCount;
        }

        public void setImpactCount(Integer impactCount) {
            this.impactCount = impactCount;
            if (impactCount != null && impactCount > 0) {
                this.showImpactStat = true;
            }
        }

        public Boolean getShowImpactStat() {
            return showImpactStat;
        }

        public void setShowImpactStat(Boolean showImpactStat) {
            this.showImpactStat = showImpactStat;
        }

        public Boolean getIsActive() {
            return isActive;
        }

        public void setIsActive(Boolean isActive) {
            this.isActive = isActive;
        }

        public OffsetDateTime getCreatedAt() {
            return createdAt;
        }

        public void setCreatedAt(OffsetDateTime createdAt) {
            this.createdAt = createdAt;
        }

        public OffsetDateTime getUpdatedAt() {
            return updatedAt;
        }

        public void setUpdatedAt(OffsetDateTime updatedAt) {
            this.updatedAt = updatedAt;
        }
    }

