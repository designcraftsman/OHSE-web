package com.ohse.OSHapp.repository;

import com.ohse.OSHapp.model.MedicalCertificate;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MedicalCertificateRepository extends MongoRepository<MedicalCertificate, String> {
    
    List<MedicalCertificate> findByVisitRequestId(Long visitRequestId);
    
    List<MedicalCertificate> findByEmployeeId(Long employeeId);
    
    @Query("{'visitRequestId': ?0, 'certificateType': ?1}")
    List<MedicalCertificate> findByVisitRequestIdAndCertificateType(Long visitRequestId, String certificateType);
    
    @Query("{'employeeId': ?0, 'certificateType': ?1}")
    List<MedicalCertificate> findByEmployeeIdAndCertificateType(Long employeeId, String certificateType);
    
    void deleteByVisitRequestId(Long visitRequestId);
    
    void deleteByEmployeeId(Long employeeId);
}
