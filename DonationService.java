package com.zodexele.sadaqah;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;

@Service
public class DonationService {


        private DonationRepository donationRepository;
        private ProjectRepository projectRepository;

        @Autowired
        public void setDonationRepository(DonationRepository donationRepository) {
            this.donationRepository = donationRepository;
        }

        @Autowired
        public void setProjectRepository(ProjectRepository projectRepository) {
            this.projectRepository = projectRepository;
        }

        @Transactional
        public Donation initiateDonation(Long projectId,
                                         String donorName,
                                         String donorEmail,
                                         String donorPhone,
                                         BigDecimal amount,
                                         String currency,
                                         String paymentGateway,
                                         String transactionId) {
            if (donationRepository.existsByTransactionId(transactionId)) {
                throw new IllegalStateException("Duplicate transactionId: " + transactionId);
            }

            Donation donation = new Donation();
            donation.setDonorName(donorName);
            donation.setDonorEmail(donorEmail);
            donation.setDonorPhone(donorPhone);
            donation.setAmount(amount);
            donation.setCurrency(currency);
            donation.setPaymentGateway(paymentGateway);
            donation.setTransactionId(transactionId);
            donation.setStatus("pending");

            if (projectId != null) {
                Project project = projectRepository.findById(projectId)
                        .orElseThrow(() -> new IllegalArgumentException("Project not found with id: " + projectId));
                donation.setProject(project);
            }

            return donationRepository.save(donation);
        }

        @Transactional
        public Donation markCompletedFromWebhook(String transactionId) {
            Donation donation = donationRepository.findByTransactionId(transactionId)
                    .orElseThrow(() -> new IllegalArgumentException("Donation not found for transactionId: " + transactionId));

            // Prevent double-counting if webhook fires more than once
            if ("completed".equalsIgnoreCase(donation.getStatus())) {
                return donation;
            }

            donation.setStatus("completed");
            Donation savedDonation = donationRepository.save(donation);

            Project project = savedDonation.getProject();
            if (project != null) {
                BigDecimal currentRaised = Optional.ofNullable(project.getRaisedAmount()).orElse(BigDecimal.ZERO);
                BigDecimal updatedRaised = currentRaised.add(savedDonation.getAmount());
                project.setRaisedAmount(updatedRaised);

                if (project.getUnitCost() != null && project.getUnitCost().compareTo(BigDecimal.ZERO) > 0) {
                    int unitsFunded = savedDonation.getAmount()
                            .divide(project.getUnitCost(), 0, RoundingMode.DOWN)
                            .intValue();
                    int currentImpact = Optional.ofNullable(project.getImpactCount()).orElse(0);
                    project.setImpactCount(currentImpact + unitsFunded);
                }

                projectRepository.save(project);
            }

            return savedDonation;
        }
    }

