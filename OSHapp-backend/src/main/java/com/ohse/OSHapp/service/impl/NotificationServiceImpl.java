package com.ohse.OSHapp.service.impl;

import com.ohse.OSHapp.model.Notification;
import com.ohse.OSHapp.model.MedicalVisitRequest;
import com.ohse.OSHapp.model.Employee;
import com.ohse.OSHapp.repository.NotificationRepository;
import com.ohse.OSHapp.repository.EmployeeRepository;
import com.ohse.OSHapp.service.NotificationService;
import com.ohse.OSHapp.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final EmployeeRepository employeeRepository;
    private final EmailService emailService;

    @Override
    public List<Map<String, Object>> getAllNotifications() {
        List<Notification> notifications = notificationRepository.findAll();
        List<Map<String, Object>> result = new ArrayList<>();
        
        for (Notification notification : notifications) {
            Map<String, Object> notificationMap = new HashMap<>();
            notificationMap.put("id", notification.getId());
            notificationMap.put("title", notification.getType());
            notificationMap.put("message", notification.getMessage());
            notificationMap.put("type", notification.getType());
            notificationMap.put("read", notification.isRead());
            notificationMap.put("createdAt", notification.getCreatedAt());
            result.add(notificationMap);
        }
        
        return result;
    }

    @Override
    public Map<String, Object> sendNotificationToRoles(String title, String message, List<String> roles) {
        // Find all employees
        List<Employee> allEmployees = employeeRepository.findAll();
        int count = 0;
        for (Employee employee : allEmployees) {
            boolean isMedicalStaff = false;
            if (employee.getPosition() != null) {
                String position = employee.getPosition().toUpperCase();
                if (position.contains("INFIRMIER") || position.contains("MEDECIN") || position.contains("DOCTEUR") || position.contains("NURSE") || position.contains("DOCTOR") || position.contains("HSE")) {
                    isMedicalStaff = true;
                }
            }
            if (!isMedicalStaff && employee.getDepartment() != null) {
                String department = employee.getDepartment().toUpperCase();
                if (department.contains("MEDICAL") || department.contains("SANTE") || department.contains("HEALTH") || department.contains("HSE")) {
                    isMedicalStaff = true;
                }
            }
            if (isMedicalStaff && employee.getUser() != null && employee.getUser().getId() != null) {
                Notification notification = Notification.builder()
                        .userId(employee.getUser().getEmail()) // Use email as userId for frontend compatibility
                        .title(title)
                        .type("medical_visit_request")
                        .message(message)
                        .link("/demande-visite-medicale-infirmier")
                        .read(false)
                        .build();
                notificationRepository.save(notification);
                count++;
            }
        }
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "Notification sent to roles: " + roles + ", users notified: " + count);
        result.put("title", title);
        result.put("message", message);
        return result;
    }

    @Override
    public List<Notification> getUserNotifications(String userId) {
        return notificationRepository.findByUserId(userId);
    }

    @Override
    public long countUnreadNotifications(String userId) {
        return notificationRepository.countByUserIdAndReadFalse(userId);
    }

    @Override
    public Notification createNotification(Notification notification) {
        log.info("Creating notification: {}", notification.getMessage());
        return notificationRepository.save(notification);
    }

    @Override
    public void markAsRead(Long id) {
        Notification notification = notificationRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Notification not found with id: " + id));
        notification.setRead(true);
        notificationRepository.save(notification);
        log.info("Marked notification as read: {}", id);
    }

    @Override
    public void deleteNotification(Long id) {
        notificationRepository.deleteById(id);
        log.info("Deleted notification: {}", id);
    }

    @Override
    @Transactional
    public void clearAllNotifications(String userId) {
        notificationRepository.deleteByUserId(userId);
        log.info("Cleared all notifications for user: {}", userId);
    }

    @Override
    public void acceptNotification(Long id) {
        Notification notification = notificationRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Notification not found with id: " + id));
        // Add logic for accepting notification
        log.info("Accepted notification: {}", id);
    }

    @Override
    public void postponeNotification(Long id, String date) {
        Notification notification = notificationRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Notification not found with id: " + id));
        // Add logic for postponing notification
        log.info("Postponed notification: {} to date: {}", id, date);
    }

    @Override
    public void cleanupTestNotifications() {
        List<Notification> allNotifications = notificationRepository.findAll();
        int deletedCount = 0;
        
        for (Notification notification : allNotifications) {
            // Remove notifications that contain test data or are from development
            if (notification.getMessage() != null && 
                (notification.getMessage().contains("Test") || 
                 notification.getMessage().contains("test") ||
                 notification.getMessage().contains("simulation") ||
                 notification.getMessage().contains("Simulation"))) {
                notificationRepository.delete(notification);
                deletedCount++;
                log.info("Deleted test notification: {}", notification.getMessage());
            }
        }
        
        log.info("Cleanup completed. Deleted {} test notifications.", deletedCount);
    }

    @Override
    public void notifyMedicalStaffOfNewRequest(MedicalVisitRequest request) {
        String typeLabel = getVisitTypeLabel(request);
        String title = "Nouvelle demande de visite médicale " + typeLabel;
        String message = String.format(
                "Nouvelle demande de visite médicale %s de %s %s (%s) - Motif: %s",
            typeLabel,
            request.getEmployee().getFirstName(),
            request.getEmployee().getLastName(),
            request.getEmployee().getDepartment(),
            request.getMotif()
        );
        
        // Send notification to medical staff roles
        List<String> medicalRoles = List.of("INFIRMIER_ST", "MEDECIN_TRAVAIL");
        sendNotificationToRoles(title, message, medicalRoles);
        
        // Send emails to medical staff
        sendEmailsToMedicalStaff(request);
        
        // For spontaneous visits, also send confirmation email to employee
        if (request.getVisitType() == com.ohse.OSHapp.model.enums.MedicalVisitType.SPONTANEE) {
            if (request.getEmployee().getUser() != null && request.getEmployee().getUser().getEmail() != null) {
                emailService.sendMedicalVisitRequestEmail(
                    request.getEmployee().getUser().getEmail(),
                    request.getEmployee().getFirstName() + " " + request.getEmployee().getLastName(),
                    request.getMotif(),
                    request.getDateSouhaitee().toString(),
                    request.getHeureSouhaitee(),
                    request.getVisitType()
                );
                log.info("Sent confirmation email to employee for spontaneous visit request: {}", request.getId());
            }
        }
        
        log.info("Notified medical staff of new request: {}", request.getId());
    }
    
    @Override
    public void notifyEmployeeOfNewMedicalRequest(MedicalVisitRequest request) {
        // Only notify employee for non-spontaneous visits created by medical staff
        if (request.getVisitType() == com.ohse.OSHapp.model.enums.MedicalVisitType.SPONTANEE) {
            log.info("Skipping employee notification for spontaneous visit request: {}", request.getId());
            return;
        }
        
        String typeLabel = getVisitTypeLabel(request);
        String title = "Demande de visite médicale " + typeLabel;
        String message = String.format(
            "Vous avez reçu une demande pour visite médicale %s. Veuillez accepter ou refuser ce créneau.",
            typeLabel
        );
        
        // Create notification for the employee
        if (request.getEmployee().getUser() != null && request.getEmployee().getUser().getEmail() != null) {
            Notification notification = Notification.builder()
                .userId(request.getEmployee().getUser().getEmail())
                .title(title)
                .message(message)
                .type("MEDICAL_VISIT_REQUEST")
                .link("/demande-visite-medicale")
                .read(false)
                .build();
            createNotification(notification);
            
            // Send email notification (assigned request with type label)
            emailService.sendEmployeeAssignedMedicalVisitEmail(
                request.getEmployee().getUser().getEmail(),
                request.getEmployee().getFirstName() + " " + request.getEmployee().getLastName(),
                typeLabel,
                request.getDateSouhaitee() != null ? request.getDateSouhaitee().toString() : "",
                request.getHeureSouhaitee() != null ? request.getHeureSouhaitee() : "",
                request.getNotes()
            );
            
            log.info("Notified employee of new medical request: {}", request.getId());
        }
    }
    
    @Override
    public void notifyManagersOfNewMedicalRequest(MedicalVisitRequest request) {
        // Only notify managers for non-spontaneous visits created by medical staff
        if (request.getVisitType() == com.ohse.OSHapp.model.enums.MedicalVisitType.SPONTANEE) {
            log.info("Skipping manager notification for spontaneous visit request: {}", request.getId());
            return;
        }
        
        String typeLabel = getVisitTypeLabel(request);
        String title = "Demande de visite médicale pour un employé";
        String message = String.format(
            "L'employé %s %s a reçu une demande de visite médicale %s. Vous pouvez consulter cette demande dans votre espace.",
            request.getEmployee().getFirstName(),
            request.getEmployee().getLastName(),
            typeLabel
        );
        
        // Notify N+1 manager
        if (request.getEmployee().getManager1() != null && 
            request.getEmployee().getManager1().getUser() != null && 
            request.getEmployee().getManager1().getUser().getEmail() != null) {
            
            Notification notification = Notification.builder()
                .userId(request.getEmployee().getManager1().getUser().getEmail())
                .title(title)
                .message(message)
                .type("MEDICAL_VISIT_MANAGER_INFO")
                .link("/manager/visites")
                .read(false)
                .build();
            createNotification(notification);
            
            // Send email notification
            emailService.sendManagerMedicalRequestNotificationEmail(
                request.getEmployee().getManager1().getUser().getEmail(),
                request.getEmployee().getManager1().getFirstName() + " " + request.getEmployee().getManager1().getLastName(),
                request.getEmployee().getFirstName() + " " + request.getEmployee().getLastName(),
                typeLabel,
                request.getMotif()
            );
            
            log.info("Notified N+1 manager of medical request: {}", request.getId());
        }
        
        // Notify N+2 manager
        if (request.getEmployee().getManager2() != null && 
            request.getEmployee().getManager2().getUser() != null && 
            request.getEmployee().getManager2().getUser().getEmail() != null) {
            
            Notification notification = Notification.builder()
                .userId(request.getEmployee().getManager2().getUser().getEmail())
                .title(title)
                .message(message)
                .type("MEDICAL_VISIT_MANAGER_INFO")
                .link("/manager/visites")
                .read(false)
                .build();
            createNotification(notification);
            
            // Send email notification
            emailService.sendManagerMedicalRequestNotificationEmail(
                request.getEmployee().getManager2().getUser().getEmail(),
                request.getEmployee().getManager2().getFirstName() + " " + request.getEmployee().getManager2().getLastName(),
                request.getEmployee().getFirstName() + " " + request.getEmployee().getLastName(),
                typeLabel,
                request.getMotif()
            );
            
            log.info("Notified N+2 manager of medical request: {}", request.getId());
        }
    }

    private void sendEmailsToMedicalStaff(MedicalVisitRequest request) {
        try {
            // Get all employees and filter for medical staff
            List<Employee> allEmployees = employeeRepository.findAll();
            List<Employee> medicalStaff = allEmployees.stream()
                .filter(employee -> {
                    // In a real implementation, you would check the user's roles from Keycloak
                    // For now, we'll identify medical staff by their position or department
                    if (employee.getPosition() != null) {
                        String position = employee.getPosition().toUpperCase();
                        return position.contains("INFIRMIER") || 
                               position.contains("MEDECIN") || 
                               position.contains("DOCTEUR") ||
                               position.contains("NURSE") ||
                               position.contains("DOCTOR") ||
                               position.contains("HSE");
                    }
                    if (employee.getDepartment() != null) {
                        String department = employee.getDepartment().toUpperCase();
                        return department.contains("MEDICAL") || 
                               department.contains("SANTE") ||
                               department.contains("HEALTH") ||
                               department.contains("HSE");
                    }
                    return false;
                })
                .collect(Collectors.toList());
            
            // If no medical staff found, log a warning
            if (medicalStaff.isEmpty()) {
                log.warn("No medical staff found. Sending notification to all employees as fallback.");
                medicalStaff = allEmployees;
            }
            
            for (Employee staff : medicalStaff) {
                if (staff.getUser() != null && staff.getUser().getEmail() != null) {
                    // Send email to medical staff
                    emailService.sendMedicalStaffNotificationEmail(
                        staff.getUser().getEmail(),
                        staff.getFirstName() + " " + staff.getLastName(),
                        request.getEmployee().getFirstName() + " " + request.getEmployee().getLastName(),
                        request.getEmployee().getDepartment(),
                        request.getMotif(),
                        request.getDateSouhaitee().toString(),
                        request.getHeureSouhaitee(),
                        request.getVisitType()
                    );
                    
                    log.info("Sent medical staff notification email to: {}", staff.getUser().getEmail());
                }
            }
        } catch (Exception e) {
            log.error("Error sending emails to medical staff", e);
        }
    }

    @Override
    public void notifyEmployeeOfProposal(MedicalVisitRequest request) {
        String title = "Votre créneau n'a pas été retenu - Nouvelle proposition";
        String message = String.format(
            "Votre créneau initial (%s à %s) n'a pas été retenu. Le service médical vous propose: %s à %s",
            request.getDateSouhaitee(),
            request.getHeureSouhaitee(),
            request.getProposedDate(),
            request.getProposedTime()
        );
        
        // Create notification for the specific employee (use email as userId)
        Notification notification = Notification.builder()
            .userId(request.getEmployee().getUser().getEmail())
            .title(title)
            .message(message)
            .type("MEDICAL_VISIT_PROPOSAL")
            .read(false)
            .build();
        createNotification(notification);
        
        // Send email notification
        if (request.getEmployee().getUser() != null && request.getEmployee().getUser().getEmail() != null) {
            emailService.sendAlternativeSlotProposalEmail(
                request.getEmployee().getUser().getEmail(),
                request.getEmployee().getFirstName() + " " + request.getEmployee().getLastName(),
                request.getDateSouhaitee().toString(),
                request.getHeureSouhaitee(),
                request.getProposedDate().toString(),
                request.getProposedTime(),
                request.getVisitType()
            );
        }
        
        log.info("Notified employee of alternative proposal: {}", request.getId());
    }

    @Override
    public void notifyStakeholdersOnMedicalProposal(MedicalVisitRequest request) {
        try {
            // Notify RH (using AdminController employees list we assume RH identified by department/position)
            // For now, send to medical staff roles already; extend to RH/managers via direct notifications to users
            // Notify N+1 / N+2 if configured
            Employee m1 = request.getEmployee().getManager1();
            Employee m2 = request.getEmployee().getManager2();
            String title = "Créneau planifié (proposition médicale)";
            String message = String.format(
                "Un créneau a été proposé pour %s %s: %s à %s",
                request.getEmployee().getFirstName(),
                request.getEmployee().getLastName(),
                request.getProposedDate(),
                request.getProposedTime()
            );
            if (m1 != null && m1.getUser() != null && m1.getUser().getEmail() != null) {
                createNotification(Notification.builder()
                    .userId(m1.getUser().getEmail())
                    .title(title)
                    .message(message)
                    .type("MEDICAL_VISIT_PROPOSAL_INFO")
                    .read(false)
                    .build());
            }
            if (m2 != null && m2.getUser() != null && m2.getUser().getEmail() != null) {
                createNotification(Notification.builder()
                    .userId(m2.getUser().getEmail())
                    .title(title)
                    .message(message)
                    .type("MEDICAL_VISIT_PROPOSAL_INFO")
                    .read(false)
                    .build());
            }
        } catch (Exception e) {
            log.error("Error notifying stakeholders on medical proposal", e);
        }
    }

    @Override
    public void notifyEmployeeOfConfirmation(MedicalVisitRequest request) {
        String title = "Votre visite a été confirmée";
        String message = String.format(
            "Votre visite médicale a été confirmée pour le %s à %s",
            request.getConfirmedDate(),
            request.getConfirmedTime()
        );
        
        // Create notification for the specific employee (use email as userId)
        Notification notification = Notification.builder()
            .userId(request.getEmployee().getUser().getEmail())
            .title(title)
            .message(message)
            .type("MEDICAL_VISIT_CONFIRMED")
            .read(false)
            .build();
        createNotification(notification);
        
        // Send email notification
        if (request.getEmployee().getUser() != null && request.getEmployee().getUser().getEmail() != null) {
            emailService.sendConfirmationEmail(
                request.getEmployee().getUser().getEmail(),
                request.getEmployee().getFirstName() + " " + request.getEmployee().getLastName(),
                request.getConfirmedDate().toString(),
                request.getConfirmedTime(),
                request.getNotes(),
                request.getVisitType()
            );
        }
        
        // For REPRISE visits, also notify RH and managers
        if (request.getVisitType() == com.ohse.OSHapp.model.enums.MedicalVisitType.REPRISE) {
            notifyRHAndManagersOfRepriseConfirmation(request);
        }
        
        // For EMBAUCHE visits, also notify RH and managers
        if (request.getVisitType() == com.ohse.OSHapp.model.enums.MedicalVisitType.EMBAUCHE) {
            notifyRHAndManagersOfEmbaucheConfirmation(request);
        }
        
        log.info("Notified employee of confirmation: {}", request.getId());
    }
    
    private void notifyRHAndManagersOfRepriseConfirmation(MedicalVisitRequest request) {
        String title = "Visite médicale de reprise confirmée";
        String message = String.format(
            "La visite médicale de reprise pour %s %s a été confirmée pour le %s à %s",
            request.getEmployee().getFirstName(),
            request.getEmployee().getLastName(),
            request.getConfirmedDate(),
            request.getConfirmedTime()
        );
        
        // Notify N+1 manager
        if (request.getEmployee().getManager1() != null && 
            request.getEmployee().getManager1().getUser() != null && 
            request.getEmployee().getManager1().getUser().getEmail() != null) {
            
            Notification notification = Notification.builder()
                .userId(request.getEmployee().getManager1().getUser().getEmail())
                .title(title)
                .message(message)
                .type("MEDICAL_VISIT_REPRISE_CONFIRMED")
                .link("/manager/visites")
                .read(false)
                .build();
            createNotification(notification);
            
            log.info("Notified N+1 manager of reprise confirmation: {}", request.getId());
        }
        
        // Notify N+2 manager
        if (request.getEmployee().getManager2() != null && 
            request.getEmployee().getManager2().getUser() != null && 
            request.getEmployee().getManager2().getUser().getEmail() != null) {
            
            Notification notification = Notification.builder()
                .userId(request.getEmployee().getManager2().getUser().getEmail())
                .title(title)
                .message(message)
                .type("MEDICAL_VISIT_REPRISE_CONFIRMED")
                .link("/manager/visites")
                .read(false)
                .build();
            createNotification(notification);
            
            log.info("Notified N+2 manager of reprise confirmation: {}", request.getId());
        }
        
        // Notify RH users directly
        List<Employee> allEmployees = employeeRepository.findAll();
        for (Employee employee : allEmployees) {
            if (employee.getUser() != null && employee.getUser().getEmail() != null) {
                // Check if employee is RH based on position or department
                boolean isRH = false;
                if (employee.getPosition() != null) {
                    String position = employee.getPosition().toUpperCase();
                    if (position.contains("RH") || position.contains("RESSOURCES HUMAINES") || position.contains("HUMAN RESOURCES")) {
                        isRH = true;
                    }
                }
                if (!isRH && employee.getDepartment() != null) {
                    String department = employee.getDepartment().toUpperCase();
                    if (department.contains("RH") || department.contains("RESSOURCES HUMAINES") || department.contains("HUMAN RESOURCES")) {
                        isRH = true;
                    }
                }
                
                if (isRH) {
                    Notification notification = Notification.builder()
                        .userId(employee.getUser().getEmail())
                        .title(title)
                        .message(message)
                        .type("MEDICAL_VISIT_REPRISE_CONFIRMED")
                        .link("/rh/visites")
                        .read(false)
                        .build();
                    createNotification(notification);
                    
                    log.info("Notified RH user {} of reprise confirmation: {}", employee.getUser().getEmail(), request.getId());
                }
            }
        }
        
        log.info("Notified RH and managers of reprise confirmation: {}", request.getId());
    }
    
    private void notifyRHAndManagersOfEmbaucheConfirmation(MedicalVisitRequest request) {
        String title = "Visite médicale d'embauche confirmée";
        String message = String.format(
            "La visite médicale d'embauche pour %s %s a été confirmée pour le %s à %s",
            request.getEmployee().getFirstName(),
            request.getEmployee().getLastName(),
            request.getConfirmedDate(),
            request.getConfirmedTime()
        );
        
        // Notify N+1 manager
        if (request.getEmployee().getManager1() != null && 
            request.getEmployee().getManager1().getUser() != null && 
            request.getEmployee().getManager1().getUser().getEmail() != null) {
            
            Notification notification = Notification.builder()
                .userId(request.getEmployee().getManager1().getUser().getEmail())
                .title(title)
                .message(message)
                .type("MEDICAL_VISIT_EMBAUCHE_CONFIRMED")
                .link("/manager/visites")
                .read(false)
                .build();
            createNotification(notification);
            
            log.info("Notified N+1 manager of embauche confirmation: {}", request.getId());
        }
        
        // Notify N+2 manager
        if (request.getEmployee().getManager2() != null && 
            request.getEmployee().getManager2().getUser() != null && 
            request.getEmployee().getManager2().getUser().getEmail() != null) {
            
            Notification notification = Notification.builder()
                .userId(request.getEmployee().getManager2().getUser().getEmail())
                .title(title)
                .message(message)
                .type("MEDICAL_VISIT_EMBAUCHE_CONFIRMED")
                .link("/manager/visites")
                .read(false)
                .build();
            createNotification(notification);
            
            log.info("Notified N+2 manager of embauche confirmation: {}", request.getId());
        }
        
        // Notify RH users directly
        List<Employee> allEmployees = employeeRepository.findAll();
        for (Employee employee : allEmployees) {
            if (employee.getUser() != null && employee.getUser().getEmail() != null) {
                // Check if employee is RH based on position or department
                boolean isRH = false;
                if (employee.getPosition() != null) {
                    String position = employee.getPosition().toUpperCase();
                    if (position.contains("RH") || position.contains("RESSOURCES HUMAINES") || position.contains("HUMAN RESOURCES")) {
                        isRH = true;
                    }
                }
                if (!isRH && employee.getDepartment() != null) {
                    String department = employee.getDepartment().toUpperCase();
                    if (department.contains("RH") || department.contains("RESSOURCES HUMAINES") || department.contains("HUMAN RESOURCES")) {
                        isRH = true;
                    }
                }
                
                if (isRH) {
                    Notification notification = Notification.builder()
                        .userId(employee.getUser().getEmail())
                        .title(title)
                        .message(message)
                        .type("MEDICAL_VISIT_EMBAUCHE_CONFIRMED")
                        .link("/rh/visites")
                        .read(false)
                        .build();
                    createNotification(notification);
                    
                    log.info("Notified RH user {} of embauche confirmation: {}", employee.getUser().getEmail(), request.getId());
                }
            }
        }
        
        log.info("Notified RH and managers of embauche confirmation: {}", request.getId());
    }

    @Override
    public void notifyMedicalStaffOfResponse(MedicalVisitRequest request) {
        String typeLabel = getVisitTypeLabel(request);
        String title = "Réponse à la proposition de visite médicale " + typeLabel;
        String message = String.format(
            "L'employé %s %s a répondu à la proposition de créneau pour la visite médicale %s",
            request.getEmployee().getFirstName(),
            request.getEmployee().getLastName(),
            typeLabel
        );
        
        // Send notification to medical staff roles
        List<String> medicalRoles = List.of("INFIRMIER_ST", "MEDECIN_TRAVAIL");
        sendNotificationToRoles(title, message, medicalRoles);
        
        // Send emails to medical staff
        sendEmailsToMedicalStaff(request);
        
        log.info("Notified medical staff of response: {}", request.getId());
    }

    @Override
    public void notifyMedicalStaffOfNewProposal(MedicalVisitRequest request) {
        String typeLabel = getVisitTypeLabel(request);
        String title = "Nouvelle proposition de créneau par le salarié - Visite médicale " + typeLabel;
        String message = String.format(
                "Le salarié %s %s (%s) a proposé un nouveau créneau pour sa visite médicale %s : %s à %s. Merci de traiter cette proposition.",
            request.getEmployee().getFirstName(),
            request.getEmployee().getLastName(),
            request.getEmployee().getDepartment(),
            typeLabel,
            request.getProposedDate(),
            request.getProposedTime()
        );
        List<String> medicalRoles = List.of("INFIRMIER_ST", "MEDECIN_TRAVAIL");
        sendNotificationToRoles(title, message, medicalRoles);
        sendEmailsToMedicalStaff(request, title, message);
        log.info("Notified medical staff of new slot proposal by salarie: {}", request.getId());
    }

    private String getVisitTypeLabel(MedicalVisitRequest request) {
        if (request == null || request.getVisitType() == null) {
            return "spontanée";
        }
        return switch (request.getVisitType()) {
            case EMBAUCHE -> "d'embauche";
            case PERIODIQUE -> "périodique";
            case SURVEILLANCE_PARTICULIERE -> "de surveillance particulière";
            case REPRISE -> "de reprise";
            case APPEL_MEDECIN -> "à l'appel du médecin";
            case SPONTANEE -> "spontanée";
        };
    }

    // Overload sendEmailsToMedicalStaff to accept custom title/message
    private void sendEmailsToMedicalStaff(MedicalVisitRequest request, String customTitle, String customMessage) {
        try {
            List<Employee> allEmployees = employeeRepository.findAll();
            List<Employee> medicalStaff = allEmployees.stream()
                .filter(employee -> {
                    if (employee.getPosition() != null) {
                        String position = employee.getPosition().toUpperCase();
                        return position.contains("INFIRMIER") || 
                               position.contains("MEDECIN") || 
                               position.contains("DOCTEUR") ||
                               position.contains("NURSE") ||
                               position.contains("DOCTOR");
                    }
                    if (employee.getDepartment() != null) {
                        String department = employee.getDepartment().toUpperCase();
                        return department.contains("MEDICAL") || 
                               department.contains("SANTE") ||
                               department.contains("HEALTH");
                    }
                    return false;
                })
                .toList();
            if (medicalStaff.isEmpty()) {
                log.warn("No medical staff found. Sending notification to all employees as fallback.");
                medicalStaff = allEmployees;
            }
            for (Employee staff : medicalStaff) {
                if (staff.getUser() != null && staff.getUser().getEmail() != null) {
                    emailService.sendCustomMedicalStaffNotificationEmail(
                        staff.getUser().getEmail(),
                        staff.getFirstName() + " " + staff.getLastName(),
                        customTitle,
                        customMessage
                    );
                    log.info("Sent custom medical staff notification email to: {}", staff.getUser().getEmail());
                }
            }
        } catch (Exception e) {
            log.error("Error sending custom medical staff notification emails", e);
        }
    }
    
    @Override
    public void notifyEmployeeOfSlotProposal(MedicalVisitRequest request) {
        String typeLabel = getVisitTypeLabel(request);
        String title = "Nouveau créneau proposé pour visite médicale " + typeLabel;
        String message = String.format(
            "Un nouveau créneau a été proposé pour votre visite médicale %s: %s à %s. Veuillez accepter ou refuser.",
            typeLabel,
            request.getProposedDate(),
            request.getProposedTime()
        );
        
        if (request.getEmployee().getUser() != null && request.getEmployee().getUser().getEmail() != null) {
            Notification notification = Notification.builder()
                .userId(request.getEmployee().getUser().getEmail())
                .title(title)
                .message(message)
                .type("MEDICAL_VISIT_SLOT_PROPOSAL")
                .link("/demande-visite-medicale")
                .read(false)
                .build();
            createNotification(notification);
            
            // Send email notification
            emailService.sendSlotProposalEmail(
                request.getEmployee().getUser().getEmail(),
                request.getEmployee().getFirstName() + " " + request.getEmployee().getLastName(),
                typeLabel,
                request.getProposedDate().toString(),
                request.getProposedTime(),
                request.getNotes()
            );
            
            log.info("Notified employee of slot proposal: {}", request.getId());
        }
    }
    
    @Override
    public void notifyManagersOfSlotProposal(MedicalVisitRequest request) {
        String typeLabel = getVisitTypeLabel(request);
        String title = "Nouveau créneau proposé pour un employé";
        String message = String.format(
            "Un nouveau créneau a été proposé pour %s %s (visite médicale %s): %s à %s. Vous pouvez proposer un autre créneau si nécessaire.",
            request.getEmployee().getFirstName(),
            request.getEmployee().getLastName(),
            typeLabel,
            request.getProposedDate(),
            request.getProposedTime()
        );
        
        // Notify N+1 manager
        if (request.getEmployee().getManager1() != null && 
            request.getEmployee().getManager1().getUser() != null && 
            request.getEmployee().getManager1().getUser().getEmail() != null) {
            
            Notification notification = Notification.builder()
                .userId(request.getEmployee().getManager1().getUser().getEmail())
                .title(title)
                .message(message)
                .type("MEDICAL_VISIT_MANAGER_SLOT_PROPOSAL")
                .link("/manager/visites")
                .read(false)
                .build();
            createNotification(notification);
            
            // Send email notification
            emailService.sendManagerSlotProposalNotificationEmail(
                request.getEmployee().getManager1().getUser().getEmail(),
                request.getEmployee().getManager1().getFirstName() + " " + request.getEmployee().getManager1().getLastName(),
                request.getEmployee().getFirstName() + " " + request.getEmployee().getLastName(),
                typeLabel,
                request.getProposedDate().toString(),
                request.getProposedTime()
            );
            
            log.info("Notified N+1 manager of slot proposal: {}", request.getId());
        }
        
        // Notify N+2 manager
        if (request.getEmployee().getManager2() != null && 
            request.getEmployee().getManager2().getUser() != null && 
            request.getEmployee().getManager2().getUser().getEmail() != null) {
            
            Notification notification = Notification.builder()
                .userId(request.getEmployee().getManager2().getUser().getEmail())
                .title(title)
                .message(message)
                .type("MEDICAL_VISIT_MANAGER_SLOT_PROPOSAL")
                .link("/manager/visites")
                .read(false)
                .build();
            createNotification(notification);
            
            // Send email notification
            emailService.sendManagerSlotProposalNotificationEmail(
                request.getEmployee().getManager2().getUser().getEmail(),
                request.getEmployee().getManager2().getFirstName() + " " + request.getEmployee().getManager2().getLastName(),
                request.getEmployee().getFirstName() + " " + request.getEmployee().getLastName(),
                typeLabel,
                request.getProposedDate().toString(),
                request.getProposedTime()
            );
            
            log.info("Notified N+2 manager of slot proposal: {}", request.getId());
        }
    }
    
    @Override
    public void notifyMedicalStaffOfEmployeeResponse(MedicalVisitRequest request, String response) {
        String typeLabel = getVisitTypeLabel(request);
        String title = "Réponse de l'employé à la proposition de créneau";
        String message = String.format(
            "L'employé %s %s a %s la proposition de créneau pour la visite médicale %s (%s à %s).",
            request.getEmployee().getFirstName(),
            request.getEmployee().getLastName(),
            response.equals("ACCEPTED") ? "accepté" : "refusé",
            typeLabel,
            request.getProposedDate(),
            request.getProposedTime()
        );
        
        // Send notification to medical staff roles
        List<String> medicalRoles = List.of("INFIRMIER_ST", "MEDECIN_TRAVAIL");
        sendNotificationToRoles(title, message, medicalRoles);
        
        // Send emails to medical staff
        sendEmailsToMedicalStaff(request);
        
        log.info("Notified medical staff of employee response: {}", request.getId());
    }

    @Override
    public void notifyManagersOfEmployeeResponse(MedicalVisitRequest request, String response) {
        try {
            String typeLabel = getVisitTypeLabel(request);
            String title = "Réponse de l'employé à la proposition de visite médicale " + typeLabel;
            String message = String.format(
                "L'employé %s %s a %s la proposition de créneau pour la visite médicale %s",
                request.getEmployee().getFirstName(),
                request.getEmployee().getLastName(),
                response.equalsIgnoreCase("ACCEPTED") ? "accepté" : "refusé",
                typeLabel
            );

            // Notify N+1
            if (request.getEmployee().getManager1() != null &&
                request.getEmployee().getManager1().getUser() != null &&
                request.getEmployee().getManager1().getUser().getEmail() != null) {
                createNotification(Notification.builder()
                    .userId(request.getEmployee().getManager1().getUser().getEmail())
                    .title(title)
                    .message(message)
                    .type("MEDICAL_VISIT_MANAGER_EMPLOYEE_RESPONSE")
                    .link("/manager/visites")
                    .read(false)
                    .build());
            }

            // Notify N+2
            if (request.getEmployee().getManager2() != null &&
                request.getEmployee().getManager2().getUser() != null &&
                request.getEmployee().getManager2().getUser().getEmail() != null) {
                createNotification(Notification.builder()
                    .userId(request.getEmployee().getManager2().getUser().getEmail())
                    .title(title)
                    .message(message)
                    .type("MEDICAL_VISIT_MANAGER_EMPLOYEE_RESPONSE")
                    .link("/manager/visites")
                    .read(false)
                    .build());
            }

            // Emails to managers
            if (request.getEmployee().getManager1() != null && request.getEmployee().getManager1().getUser() != null && request.getEmployee().getManager1().getUser().getEmail() != null) {
                emailService.sendManagerEmployeeResponseEmail(
                    request.getEmployee().getManager1().getUser().getEmail(),
                    request.getEmployee().getManager1().getFirstName() + " " + request.getEmployee().getManager1().getLastName(),
                    request.getEmployee().getFirstName() + " " + request.getEmployee().getLastName(),
                    typeLabel,
                    response.equals("ACCEPTED") ? "accepté" : "refusé",
                    request.getProposedDate() != null ? request.getProposedDate().toString() : (request.getConfirmedDate() != null ? request.getConfirmedDate().toString() : ""),
                    request.getProposedTime() != null ? request.getProposedTime() : (request.getConfirmedTime() != null ? request.getConfirmedTime() : "")
                );
            }
            if (request.getEmployee().getManager2() != null && request.getEmployee().getManager2().getUser() != null && request.getEmployee().getManager2().getUser().getEmail() != null) {
                emailService.sendManagerEmployeeResponseEmail(
                    request.getEmployee().getManager2().getUser().getEmail(),
                    request.getEmployee().getManager2().getFirstName() + " " + request.getEmployee().getManager2().getLastName(),
                    request.getEmployee().getFirstName() + " " + request.getEmployee().getLastName(),
                    typeLabel,
                    response.equals("ACCEPTED") ? "accepté" : "refusé",
                    request.getProposedDate() != null ? request.getProposedDate().toString() : (request.getConfirmedDate() != null ? request.getConfirmedDate().toString() : ""),
                    request.getProposedTime() != null ? request.getProposedTime() : (request.getConfirmedTime() != null ? request.getConfirmedTime() : "")
                );
            }

            log.info("Notified managers of employee response: {}", request.getId());
        } catch (Exception e) {
            log.error("Error notifying managers of employee response", e);
        }
    }
    
    @Override
    public void notifyEmployeeOfRepriseRequest(MedicalVisitRequest request) {
        String typeLabel = getVisitTypeLabel(request);
        String title = "Demande de visite médicale de reprise";
        String message = String.format(
            "Vous avez reçu une demande pour visite médicale de reprise. Le service médical vous contactera pour proposer un créneau.",
            typeLabel
        );
        
        // Create notification for the employee
        if (request.getEmployee().getUser() != null && request.getEmployee().getUser().getEmail() != null) {
            Notification notification = Notification.builder()
                .userId(request.getEmployee().getUser().getEmail())
                .title(title)
                .message(message)
                .type("MEDICAL_VISIT_REPRISE_REQUEST")
                .link("/demande-visite-medicale")
                .read(false)
                .build();
            createNotification(notification);
            
            // Send email notification for reprise request
            emailService.sendRepriseRequestNotificationEmail(
                request.getEmployee().getUser().getEmail(),
                request.getEmployee().getFirstName() + " " + request.getEmployee().getLastName(),
                request.getRepriseCategory(),
                request.getRepriseDetails(),
                request.getDueDate() != null ? request.getDueDate().toString() : "",
                request.getNotes()
            );
            
            log.info("Notified employee of reprise request: {}", request.getId());
        }
    }
    
    @Override
    public void notifyEmployeeOfEmbaucheRequest(MedicalVisitRequest request) {
        String typeLabel = getVisitTypeLabel(request);
        String title = "Demande de visite médicale d'embauche";
        String message = String.format(
            "Vous avez reçu une demande pour visite médicale d'embauche. Le service médical vous contactera pour proposer un créneau.",
            typeLabel
        );
        
        // Create notification for the employee
        if (request.getEmployee().getUser() != null && request.getEmployee().getUser().getEmail() != null) {
            Notification notification = Notification.builder()
                .userId(request.getEmployee().getUser().getEmail())
                .title(title)
                .message(message)
                .type("MEDICAL_VISIT_EMBAUCHE_REQUEST")
                .link("/demande-visite-medicale")
                .read(false)
                .build();
            createNotification(notification);
            
            // Send email notification for embauche request
            emailService.sendEmbaucheRequestNotificationEmail(
                request.getEmployee().getUser().getEmail(),
                request.getEmployee().getFirstName() + " " + request.getEmployee().getLastName(),
                request.getDueDate() != null ? request.getDueDate().toString() : "",
                request.getNotes()
            );
            
            log.info("Notified employee of embauche request: {}", request.getId());
        }
    }
} 