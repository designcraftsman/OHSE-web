package com.ohse.OSHapp.service;

import com.ohse.OSHapp.model.CreateMedicalDocumentRequestDTO;
import com.ohse.OSHapp.model.Employee;
import com.ohse.OSHapp.model.MedicalDocument;
import com.ohse.OSHapp.model.MedicalDocumentResponseDTO;
import com.ohse.OSHapp.model.medicaldocument.AdditionalFile;
import com.ohse.OSHapp.repository.EmployeeRepository;
import com.ohse.OSHapp.repository.MedicalDocumentRepository;
import org.hibernate.Hibernate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

@Service
public class MedicalDocumentService {
    private final MedicalDocumentRepository medicalDocumentRepository;
    private final EmployeeRepository employeeRepository;

    @Autowired
    public MedicalDocumentService(MedicalDocumentRepository medicalDocumentRepository, EmployeeRepository employeeRepository) {
        this.medicalDocumentRepository = medicalDocumentRepository;
        this.employeeRepository = employeeRepository;
    }

    public Optional<MedicalDocument> getMedicalDocumentByEmployeeId(Long employeeId) {
        return medicalDocumentRepository.findByEmployeeIdWithCollections(employeeId);
    }

    public MedicalDocument createMedicalDocumentForEmployee(Long employeeId, CreateMedicalDocumentRequestDTO dto) {
        Optional<Employee> employeeOpt = employeeRepository.findById(employeeId);
        if (employeeOpt.isEmpty()) {
            return null;
        }
        Employee employee = employeeOpt.get();
        MedicalDocument doc = new MedicalDocument();
        doc.setEmployee(employee);
        doc.setFirstName(dto.getFirstName());
        doc.setLastName(dto.getLastName());
        doc.setGender(dto.getGender());
        doc.setBirthLocation(dto.getBirthLocation());
        doc.setBirthDate(dto.getBirthDate());
        doc.setJobTitle(dto.getJobTitle());
        doc.setRegistrationNumber(dto.getRegistrationNumber());
        doc.setCongenitalDisorders(dto.getCongenitalDisorders());
        doc.setDiseases(dto.getDiseases());
        doc.setSurgicalInterventions(dto.getSurgicalInterventions());
        doc.setWorkAccidents(dto.getWorkAccidents());
        doc.setOtherAccidents(dto.getOtherAccidents());
        doc.setNonCompensableOccupationalDiseases(dto.getNonCompensableOccupationalDiseases());
        doc.setCompensableOccupationalDiseases(dto.getCompensableOccupationalDiseases());
        doc.setPoisoningOtherThanOccupationalPoisonings(dto.getPoisoningOtherThanOccupationalPoisonings());
        doc.setAscendantsHistory(dto.getAscendantsHistory());
        doc.setSpouseHistory(dto.getSpouseHistory());
        doc.setChildrenHistory(dto.getChildrenHistory());
        doc.setCollateralsHistory(dto.getCollateralsHistory());
        doc.setMedicalExaminationDate(dto.getMedicalExaminationDate());
        doc.setDoctor(dto.getDoctor());
        doc.setTeeth(dto.getTeeth());
        doc.setInteguments(dto.getInteguments());
        doc.setHeight(dto.getHeight());
        doc.setWeight(dto.getWeight());
        doc.setLeftEarHearing(dto.getLeftEarHearing());
        doc.setRightEarHearing(dto.getRightEarHearing());
        doc.setLeftEyeFarVision(dto.getLeftEyeFarVision());
        doc.setRightEyeFarVision(dto.getRightEyeFarVision());
        doc.setLeftEyeNearVision(dto.getLeftEyeNearVision());
        doc.setRightEyeNearVision(dto.getRightEyeNearVision());
        doc.setMusculoskeletalSystem(dto.getMusculoskeletalSystem());
        doc.setRespiratorySystem(dto.getRespiratorySystem());
        doc.setCirculatorySystem(dto.getCirculatorySystem());
        doc.setSpleen(dto.getSpleen());
        doc.setLymphNodes(dto.getLymphNodes());
        doc.setEndocrinesGlands(dto.getEndocrinesGlands());
        doc.setNeuropsyche(dto.getNeuropsyche());
        doc.setTremor(dto.getTremor());
        doc.setBalance(dto.getBalance());
        doc.setTendons(dto.getTendons());
        doc.setEyepieces(dto.getEyepieces());
        doc.setContagiousDiseases(dto.getContagiousDiseases());
        doc.setSerologicalReactions(dto.getSerologicalReactions());
        doc.setSpecialExaminations(dto.getSpecialExaminations());
        doc.setVaccinations(dto.getVaccinations());
        doc.setRadiologicalExamination(dto.getRadiologicalExamination());
        doc.setWorkAbility(dto.getWorkAbility());
        doc.setSubjectPresenting(dto.getSubjectPresenting());
        doc.setMedicalConclusions(dto.getMedicalConclusions());
        doc.setDoctorObservations(dto.getDoctorObservations());
        doc.setBloodType(dto.getBloodType());
        doc.setBloodSign(dto.getBloodSign());
        doc.setWorkHistory(dto.getWorkHistory());
        doc.setAbdomenDetails(dto.getAbdomenDetails());
        doc.setGenitourinarySystemDetails(dto.getGenitourinarySystemDetails());
        doc.setIdentityNumber(dto.getIdentityNumber());
        doc.setPhone(dto.getPhone());
        doc.setFamilyHistoryNote(dto.getFamilyHistoryNote());
        doc.setEntryDateToCompany(dto.getEntryDateToCompany());
        doc.setAdditionalFiles(dto.getAdditionalFiles());
        doc.setWorkRecord(dto.getWorkRecord());
        return medicalDocumentRepository.save(doc);
    }

    @Transactional
    public Optional<MedicalDocument> updateMedicalDocument(int documentId, CreateMedicalDocumentRequestDTO dto) {
        Optional<MedicalDocument> docOpt = medicalDocumentRepository.findByIdWithCollections(documentId);
        if (docOpt.isEmpty()) {
            return Optional.empty();
        }
        MedicalDocument doc = docOpt.get();
        // Update all fields except employee
        doc.setFirstName(dto.getFirstName());
        doc.setLastName(dto.getLastName());
        doc.setGender(dto.getGender());
        doc.setBirthLocation(dto.getBirthLocation());
        doc.setBirthDate(dto.getBirthDate());
        doc.setJobTitle(dto.getJobTitle());
        doc.setRegistrationNumber(dto.getRegistrationNumber());
        doc.setCongenitalDisorders(dto.getCongenitalDisorders());
        doc.setDiseases(dto.getDiseases());
        doc.setSurgicalInterventions(dto.getSurgicalInterventions());
        doc.setWorkAccidents(dto.getWorkAccidents());
        doc.setOtherAccidents(dto.getOtherAccidents());
        doc.setNonCompensableOccupationalDiseases(dto.getNonCompensableOccupationalDiseases());
        doc.setCompensableOccupationalDiseases(dto.getCompensableOccupationalDiseases());
        doc.setPoisoningOtherThanOccupationalPoisonings(dto.getPoisoningOtherThanOccupationalPoisonings());
        doc.setAscendantsHistory(dto.getAscendantsHistory());
        doc.setSpouseHistory(dto.getSpouseHistory());
        doc.setChildrenHistory(dto.getChildrenHistory());
        doc.setCollateralsHistory(dto.getCollateralsHistory());
        doc.setMedicalExaminationDate(dto.getMedicalExaminationDate());
        doc.setDoctor(dto.getDoctor());
        doc.setTeeth(dto.getTeeth());
        doc.setInteguments(dto.getInteguments());
        doc.setHeight(dto.getHeight());
        doc.setWeight(dto.getWeight());
        doc.setLeftEarHearing(dto.getLeftEarHearing());
        doc.setRightEarHearing(dto.getRightEarHearing());
        doc.setLeftEyeFarVision(dto.getLeftEyeFarVision());
        doc.setRightEyeFarVision(dto.getRightEyeFarVision());
        doc.setLeftEyeNearVision(dto.getLeftEyeNearVision());
        doc.setRightEyeNearVision(dto.getRightEyeNearVision());
        doc.setMusculoskeletalSystem(dto.getMusculoskeletalSystem());
        doc.setRespiratorySystem(dto.getRespiratorySystem());
        doc.setCirculatorySystem(dto.getCirculatorySystem());
        doc.setSpleen(dto.getSpleen());
        doc.setLymphNodes(dto.getLymphNodes());
        doc.setEndocrinesGlands(dto.getEndocrinesGlands());
        doc.setNeuropsyche(dto.getNeuropsyche());
        doc.setTremor(dto.getTremor());
        doc.setBalance(dto.getBalance());
        doc.setTendons(dto.getTendons());
        doc.setEyepieces(dto.getEyepieces());
        doc.setContagiousDiseases(dto.getContagiousDiseases());
        doc.setSerologicalReactions(dto.getSerologicalReactions());
        doc.setSpecialExaminations(dto.getSpecialExaminations());
        doc.setVaccinations(dto.getVaccinations());
        doc.setRadiologicalExamination(dto.getRadiologicalExamination());
        doc.setWorkAbility(dto.getWorkAbility());
        doc.setSubjectPresenting(dto.getSubjectPresenting());
        doc.setMedicalConclusions(dto.getMedicalConclusions());
        doc.setDoctorObservations(dto.getDoctorObservations());
        doc.setBloodType(dto.getBloodType());
        doc.setBloodSign(dto.getBloodSign());
        doc.setWorkHistory(dto.getWorkHistory());
        doc.setAbdomenDetails(dto.getAbdomenDetails());
        doc.setGenitourinarySystemDetails(dto.getGenitourinarySystemDetails());
        doc.setIdentityNumber(dto.getIdentityNumber());
        doc.setPhone(dto.getPhone());
        doc.setFamilyHistoryNote(dto.getFamilyHistoryNote());
        doc.setEntryDateToCompany(dto.getEntryDateToCompany());
        doc.setWorkRecord(dto.getWorkRecord());
        medicalDocumentRepository.save(doc);
        return Optional.of(doc);
    }

    public Optional<MedicalDocument> updateMedicalDocumentByEmployeeId(Long employeeId, CreateMedicalDocumentRequestDTO dto) {
        Optional<MedicalDocument> docOpt = medicalDocumentRepository.findByEmployeeIdWithCollections(employeeId);
        if (docOpt.isEmpty()) {
            return Optional.empty();
        }
        MedicalDocument doc = docOpt.get();
        // Update all fields except employee
        doc.setFirstName(dto.getFirstName());
        doc.setLastName(dto.getLastName());
        doc.setGender(dto.getGender());
        doc.setBirthLocation(dto.getBirthLocation());
        doc.setBirthDate(dto.getBirthDate());
        doc.setJobTitle(dto.getJobTitle());
        doc.setRegistrationNumber(dto.getRegistrationNumber());
        doc.setCongenitalDisorders(dto.getCongenitalDisorders());
        doc.setDiseases(dto.getDiseases());
        doc.setSurgicalInterventions(dto.getSurgicalInterventions());
        doc.setWorkAccidents(dto.getWorkAccidents());
        doc.setOtherAccidents(dto.getOtherAccidents());
        doc.setNonCompensableOccupationalDiseases(dto.getNonCompensableOccupationalDiseases());
        doc.setCompensableOccupationalDiseases(dto.getCompensableOccupationalDiseases());
        doc.setPoisoningOtherThanOccupationalPoisonings(dto.getPoisoningOtherThanOccupationalPoisonings());
        doc.setAscendantsHistory(dto.getAscendantsHistory());
        doc.setSpouseHistory(dto.getSpouseHistory());
        doc.setChildrenHistory(dto.getChildrenHistory());
        doc.setCollateralsHistory(dto.getCollateralsHistory());
        doc.setMedicalExaminationDate(dto.getMedicalExaminationDate());
        doc.setDoctor(dto.getDoctor());
        doc.setTeeth(dto.getTeeth());
        doc.setInteguments(dto.getInteguments());
        doc.setHeight(dto.getHeight());
        doc.setWeight(dto.getWeight());
        doc.setLeftEarHearing(dto.getLeftEarHearing());
        doc.setRightEarHearing(dto.getRightEarHearing());
        doc.setLeftEyeFarVision(dto.getLeftEyeFarVision());
        doc.setRightEyeFarVision(dto.getRightEyeFarVision());
        doc.setLeftEyeNearVision(dto.getLeftEyeNearVision());
        doc.setRightEyeNearVision(dto.getRightEyeNearVision());
        doc.setMusculoskeletalSystem(dto.getMusculoskeletalSystem());
        doc.setRespiratorySystem(dto.getRespiratorySystem());
        doc.setCirculatorySystem(dto.getCirculatorySystem());
        doc.setSpleen(dto.getSpleen());
        doc.setLymphNodes(dto.getLymphNodes());
        doc.setEndocrinesGlands(dto.getEndocrinesGlands());
        doc.setNeuropsyche(dto.getNeuropsyche());
        doc.setTremor(dto.getTremor());
        doc.setBalance(dto.getBalance());
        doc.setTendons(dto.getTendons());
        doc.setEyepieces(dto.getEyepieces());
        doc.setContagiousDiseases(dto.getContagiousDiseases());
        doc.setSerologicalReactions(dto.getSerologicalReactions());
        doc.setSpecialExaminations(dto.getSpecialExaminations());
        doc.setVaccinations(dto.getVaccinations());
        doc.setRadiologicalExamination(dto.getRadiologicalExamination());
        doc.setWorkAbility(dto.getWorkAbility());
        doc.setSubjectPresenting(dto.getSubjectPresenting());
        doc.setMedicalConclusions(dto.getMedicalConclusions());
        doc.setDoctorObservations(dto.getDoctorObservations());
        doc.setBloodType(dto.getBloodType());
        doc.setBloodSign(dto.getBloodSign());
        doc.setWorkHistory(dto.getWorkHistory());
        doc.setAbdomenDetails(dto.getAbdomenDetails());
        doc.setGenitourinarySystemDetails(dto.getGenitourinarySystemDetails());
        doc.setIdentityNumber(dto.getIdentityNumber());
        doc.setPhone(dto.getPhone());
        doc.setFamilyHistoryNote(dto.getFamilyHistoryNote());
        doc.setEntryDateToCompany(dto.getEntryDateToCompany());
        doc.setWorkRecord(dto.getWorkRecord());
        medicalDocumentRepository.save(doc);
        return Optional.of(doc);
    }

    @Transactional
    public List<MedicalDocument> getAllMedicalDocuments() {
        return medicalDocumentRepository.findAllWithCollections();
    }

    @Transactional(readOnly = true)
    public Optional<MedicalDocumentResponseDTO> getMedicalDocumentDtoById(Integer documentId) {
        return medicalDocumentRepository.findByIdWithCollections(documentId)
                .map(MedicalDocumentResponseDTO::fromEntity);
    }

    @Transactional(readOnly = true)
    public Optional<MedicalDocumentResponseDTO> getMedicalDocumentDtoByEmployeeId(Long employeeId) {
        return medicalDocumentRepository.findByEmployeeIdWithCollections(employeeId)
                .map(MedicalDocumentResponseDTO::fromEntity);
    }

    @Transactional(readOnly = true)
    public List<MedicalDocumentResponseDTO> searchMedicalDocuments(String firstName,
                                                                   String lastName,
                                                                   String registrationNumber,
                                                                   String jobTitle,
                                                                   String gender) {
        Specification<MedicalDocument> spec = Specification.where(null);
        if (firstName != null && !firstName.isBlank()) {
            spec = spec.and((root, query, cb) -> cb.like(cb.lower(root.get("firstName")), "%" + firstName.toLowerCase() + "%"));
        }
        if (lastName != null && !lastName.isBlank()) {
            spec = spec.and((root, query, cb) -> cb.like(cb.lower(root.get("lastName")), "%" + lastName.toLowerCase() + "%"));
        }
        if (registrationNumber != null && !registrationNumber.isBlank()) {
            spec = spec.and((root, query, cb) -> cb.like(cb.lower(root.get("registrationNumber")), "%" + registrationNumber.toLowerCase() + "%"));
        }
        if (jobTitle != null && !jobTitle.isBlank()) {
            spec = spec.and((root, query, cb) -> cb.like(cb.lower(root.get("jobTitle")), "%" + jobTitle.toLowerCase() + "%"));
        }
        if (gender != null && !gender.isBlank()) {
            spec = spec.and((root, query, cb) -> cb.equal(cb.lower(root.get("gender")), gender.toLowerCase()));
        }
        List<MedicalDocument> results = medicalDocumentRepository.findAll(spec);
        // Force initialize lazy collections inside the transaction
        for (MedicalDocument d : results) {
            if (d.getSpecialExaminations() != null) Hibernate.initialize(d.getSpecialExaminations());
            if (d.getVaccinations() != null) Hibernate.initialize(d.getVaccinations());
            if (d.getWorkHistory() != null) Hibernate.initialize(d.getWorkHistory());
        }
        return results.stream().map(MedicalDocumentResponseDTO::fromEntity).toList();
    }

    @Transactional
    public Optional<MedicalDocument> getMedicalDocumentById(Integer documentId) {
        return medicalDocumentRepository.findByIdWithCollections(documentId);
    }

    @Transactional
    public boolean addAdditionalFile(Integer documentId, AdditionalFile additionalFile) {
        Optional<MedicalDocument> docOpt = medicalDocumentRepository.findByIdWithCollections(documentId);
        if (docOpt.isEmpty()) return false;
        MedicalDocument doc = docOpt.get();
        if (doc.getAdditionalFiles() == null) doc.setAdditionalFiles(new HashSet<>());
        doc.getAdditionalFiles().add(additionalFile);
        medicalDocumentRepository.save(doc);
        return true;
    }

    @Transactional
    public boolean addAdditionalFiles(Integer documentId, List<AdditionalFile> additionalFiles) {
        Optional<MedicalDocument> docOpt = medicalDocumentRepository.findByIdWithCollections(documentId);
        if (docOpt.isEmpty()) return false;
        MedicalDocument doc = docOpt.get();
        if (doc.getAdditionalFiles() == null) doc.setAdditionalFiles(new HashSet<>());
        doc.getAdditionalFiles().addAll(additionalFiles);
        medicalDocumentRepository.save(doc);
        return true;
    }

    public boolean deleteMedicalDocument(Integer documentId) {
        if (medicalDocumentRepository.existsById(documentId)) {
            medicalDocumentRepository.deleteById(documentId);
            return true;
        }
        return false;
    }

    @Transactional
    public MedicalDocumentResponseDTO deleteAdditionalFiles(Integer documentId, List<AdditionalFile> filesToDelete) {
        Optional<MedicalDocument> docOpt = medicalDocumentRepository.findByIdWithCollections(documentId);
        if (docOpt.isEmpty()) return null;
        MedicalDocument doc = docOpt.get();
        if (doc.getAdditionalFiles() != null && filesToDelete != null) {
            doc.getAdditionalFiles().removeAll(filesToDelete);
            medicalDocumentRepository.save(doc);
        }
        return MedicalDocumentResponseDTO.fromEntity(doc);
    }
}
