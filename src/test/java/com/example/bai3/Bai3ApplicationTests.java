package com.example.bai3;

import com.example.bai3.entity.Prescription;
import com.example.bai3.entity.PrescriptionDetail;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class Bai3ApplicationTests {

    @Autowired
    private EntityManager entityManager;

    @Test
    void contextLoads() {
    }

    @Test
    void savingPrescriptionCascadesToDetails() {
        Prescription prescription = new Prescription("Nguyen Van A", "Dr. B", LocalDate.of(2026, 5, 12));
        prescription.addDetail(new PrescriptionDetail("Paracetamol", "500mg", 10, "After meals"));
        prescription.addDetail(new PrescriptionDetail("Vitamin C", "1000mg", 5, "Morning"));

        entityManager.persist(prescription);
        entityManager.flush();
        entityManager.clear();

        Prescription savedPrescription = entityManager.find(Prescription.class, prescription.getId());

        assertThat(savedPrescription).isNotNull();
        assertThat(savedPrescription.getDetails()).hasSize(2);
    }

    @Test
    void deletingPrescriptionCascadesToDetails() {
        Prescription prescription = new Prescription("Tran Thi C", "Dr. D", LocalDate.of(2026, 5, 12));
        prescription.addDetail(new PrescriptionDetail("Amoxicillin", "500mg", 21, "Every 8 hours"));

        entityManager.persist(prescription);
        entityManager.flush();
        Long prescriptionId = prescription.getId();
        Long detailId = prescription.getDetails().get(0).getId();
        entityManager.clear();

        Prescription savedPrescription = entityManager.find(Prescription.class, prescriptionId);
        entityManager.remove(savedPrescription);
        entityManager.flush();
        entityManager.clear();

        PrescriptionDetail deletedDetail = entityManager.find(PrescriptionDetail.class, detailId);

        assertThat(deletedDetail).isNull();
    }
}
