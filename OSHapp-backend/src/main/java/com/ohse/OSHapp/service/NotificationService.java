package com.ohse.OSHapp.service;

import com.ohse.OSHapp.model.Notification;
import com.ohse.OSHapp.model.MedicalVisitRequest;

import java.util.List;
import java.util.Map;

public interface NotificationService {
    
    List<Map<String, Object>> getAllNotifications();
    
    Map<String, Object> sendNotificationToRoles(String title, String message, List<String> roles);
    
    // Methods for NotificationController
    List<Notification> getUserNotifications(String userId);
    
    long countUnreadNotifications(String userId);
    
    Notification createNotification(Notification notification);
    
    void markAsRead(Long id);
    
    void deleteNotification(Long id);
    
    void clearAllNotifications(String userId);
    
    void acceptNotification(Long id);
    
    void postponeNotification(Long id, String date);
    
    void cleanupTestNotifications();
    
    // Medical Visit Request specific notifications
    void notifyMedicalStaffOfNewRequest(MedicalVisitRequest request);
    
    // New notification flow for medical visit requests
    void notifyEmployeeOfNewMedicalRequest(MedicalVisitRequest request);
    
    void notifyManagersOfNewMedicalRequest(MedicalVisitRequest request);
    
    void notifyEmployeeOfProposal(MedicalVisitRequest request);
    
    void notifyEmployeeOfConfirmation(MedicalVisitRequest request);
    
    void notifyMedicalStaffOfResponse(MedicalVisitRequest request);
    
    void notifyMedicalStaffOfNewProposal(MedicalVisitRequest request);

    // Extended: notify RH and managers when medical staff proposes
    void notifyStakeholdersOnMedicalProposal(MedicalVisitRequest request);
    
    // New methods for the complete flow
    void notifyEmployeeOfSlotProposal(MedicalVisitRequest request);
    
    void notifyManagersOfSlotProposal(MedicalVisitRequest request);
    
    void notifyMedicalStaffOfEmployeeResponse(MedicalVisitRequest request, String response);

    // Notify N+1 and N+2 managers when employee accepts or rejects a proposal
    void notifyManagersOfEmployeeResponse(MedicalVisitRequest request, String response);
    
    // New method for REPRISE visit notifications
    void notifyEmployeeOfRepriseRequest(MedicalVisitRequest request);
    
    // New method for EMBAUCHE visit notifications
    void notifyEmployeeOfEmbaucheRequest(MedicalVisitRequest request);
} 