package com.intelliheart.repository

import com.intelliheart.entity.MedicalRecord
import com.intelliheart.entity.Patient
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface MedicalRecordRepository : JpaRepository<MedicalRecord, Long> {
    fun findByPatientOrderByVisitDateDesc(patient: Patient): List<MedicalRecord>
}
