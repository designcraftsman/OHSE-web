package com.ohse.OSHapp.repository;

import com.ohse.OSHapp.model.MedicalDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MedicalDocumentRepository extends JpaRepository<MedicalDocument, Integer>, JpaSpecificationExecutor<MedicalDocument> {
    @Query("SELECT md FROM MedicalDocument md " +
           "LEFT JOIN FETCH md.specialExaminations " +
           "LEFT JOIN FETCH md.vaccinations " +
           "LEFT JOIN FETCH md.workHistory " +
           "WHERE md.employee.id = :employeeId")
    Optional<MedicalDocument> findByEmployeeIdWithCollections(@Param("employeeId") Long employeeId);

    @Query("SELECT DISTINCT md FROM MedicalDocument md " +
           "LEFT JOIN FETCH md.specialExaminations " +
           "LEFT JOIN FETCH md.vaccinations " +
           "LEFT JOIN FETCH md.workHistory")
    List<MedicalDocument> findAllWithCollections();

    @Query("SELECT DISTINCT md FROM MedicalDocument md " +
            "LEFT JOIN FETCH md.specialExaminations " +
            "LEFT JOIN FETCH md.vaccinations " +
            "LEFT JOIN FETCH md.workHistory " +
            "WHERE md.id = :documentId")
    Optional<MedicalDocument> findByIdWithCollections(@Param("documentId") Integer documentId);
}
