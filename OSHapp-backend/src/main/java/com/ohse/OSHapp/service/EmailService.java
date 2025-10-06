package com.ohse.OSHapp.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import com.ohse.OSHapp.model.enums.MedicalVisitType;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Value("${keycloak.auth-server-url:http://localhost:8080}")
    private String keycloakUrl;

    @Value("${keycloak.realm:oshapp}")
    private String realm;

    public boolean sendPasswordResetEmail(String toEmail, String userName, String resetToken) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            helper.setSubject("Réinitialisation de mot de passe - OHSE Capital");
            
            String resetUrl = keycloakUrl + "/realms/" + realm + "/login-actions/reset-credentials?client_id=oshapp-backend&tabID=" + resetToken;
            
            String htmlContent = createPasswordResetEmailHtml(userName, resetUrl);
            helper.setText(htmlContent, true);
            
            mailSender.send(message);
            log.info("Password reset email sent successfully to: {}", toEmail);
            return true;
            
        } catch (Exception e) {
            log.error("Failed to send password reset email to: {}", toEmail, e);
            return false;
        }
    }

    public boolean sendPasswordResetNotification(String toEmail, String userName) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            helper.setSubject("Réinitialisation de mot de passe - OHSE Capital");
            
            // Generate a secure password change URL with email parameter
            String resetUrl = "http://localhost:3000/auth/change-password?email=" + java.net.URLEncoder.encode(toEmail, "UTF-8");
            
            String htmlContent = createPasswordResetNotificationHtml(userName, resetUrl);
            helper.setText(htmlContent, true);
            
            mailSender.send(message);
            log.info("Password reset notification email sent successfully to: {}", toEmail);
            return true;
            
        } catch (Exception e) {
            log.error("Failed to send password reset notification email to: {}", toEmail, e);
            return false;
        }
    }
    
    // New email methods for medical visit notifications
    public boolean sendManagerMedicalRequestNotificationEmail(String toEmail, String managerName, String employeeName, String visitType, String motif) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            helper.setSubject("Demande de visite médicale pour un employé - OHSE Capital");
            
            String htmlContent = createManagerMedicalRequestEmailHtml(managerName, employeeName, visitType, motif);
            helper.setText(htmlContent, true);
            
            mailSender.send(message);
            log.info("Manager medical request notification email sent successfully to: {}", toEmail);
            return true;
            
        } catch (Exception e) {
            log.error("Failed to send manager medical request notification email to: {}", toEmail, e);
            return false;
        }
    }
    
    public boolean sendManagerSlotProposalNotificationEmail(String toEmail, String managerName, String employeeName, String visitType, String proposedDate, String proposedTime) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            helper.setSubject("Nouveau créneau proposé pour un employé - OHSE Capital");
            
            String htmlContent = createManagerSlotProposalEmailHtml(managerName, employeeName, visitType, proposedDate, proposedTime);
            helper.setText(htmlContent, true);
            
            mailSender.send(message);
            log.info("Manager slot proposal notification email sent successfully to: {}", toEmail);
            return true;
            
        } catch (Exception e) {
            log.error("Failed to send manager slot proposal notification email to: {}", toEmail, e);
            return false;
        }
    }

    public boolean sendManagerEmployeeResponseEmail(String toEmail, String managerName, String employeeName, String visitType, String response, String date, String time) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            String subject = "Réponse du salarié — Visite " + visitType + " - OHSE Capital";
            helper.setSubject(subject);
            String htmlContent = String.format("""
                <!DOCTYPE html>
                <html lang=\"fr\">
                <head>
                    <meta charset=\"UTF-8\">
                    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">
                    <title>%s</title>
                    <style>
                        body { font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; background:#f8fafc; color:#1f2937; padding:20px; }
                        .card { max-width:600px; margin:0 auto; background:#ffffff; border-radius:16px; box-shadow:0 10px 25px -10px rgba(0,0,0,0.2); overflow:hidden; }
                        .header { background:linear-gradient(135deg, #8B4513, #A0522D); color:#fff; padding:24px; text-align:center; }
                        .content { padding:24px; }
                        .box { background:#fef3c7; border:2px solid #f59e0b; color:#92400e; border-radius:12px; padding:16px; margin:16px 0; }
                        .footer { background:#f8fafc; padding:16px; text-align:center; color:#64748b; font-size:12px; }
                    </style>
                </head>
                <body>
                    <div class=\"card\"> 
                        <div class=\"header\">
                            <h2>OHSE CAPITAL</h2>
                            <p>Réponse du salarié</p>
                        </div>
                        <div class=\"content\">
                            <p>Bonjour %s,</p>
                            <p>Le salarié <strong>%s</strong> a <strong>%s</strong> la proposition pour la visite médicale <strong>%s</strong>.</p>
                            <div class=\"box\">
                                <div><strong>Date :</strong> %s</div>
                                <div><strong>Heure :</strong> %s</div>
                            </div>
                            <p>Vous pouvez consulter le détail dans votre espace manager.</p>
                        </div>
                        <div class=\"footer\">© 2024 OHSE Capital. Tous droits réservés.</div>
                    </div>
                </body>
                </html>
            """, subject, managerName, employeeName, response, visitType, date == null ? "" : date, time == null ? "" : time);
            helper.setText(htmlContent, true);
            mailSender.send(message);
            log.info("Manager employee response email sent to: {}", toEmail);
            return true;
        } catch (Exception e) {
            log.error("Failed to send manager employee response email to: {}", toEmail, e);
            return false;
        }
    }
    
    public boolean sendSlotProposalEmail(String toEmail, String employeeName, String visitType, String proposedDate, String proposedTime, String notes) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            helper.setSubject("Nouveau créneau proposé pour visite médicale - OHSE Capital");
            
            String htmlContent = createSlotProposalEmailHtml(employeeName, visitType, proposedDate, proposedTime, notes);
            helper.setText(htmlContent, true);
            
            mailSender.send(message);
            log.info("Slot proposal email sent successfully to: {}", toEmail);
            return true;
            
        } catch (Exception e) {
            log.error("Failed to send slot proposal email to: {}", toEmail, e);
            return false;
        }
    }

    private String createPasswordResetEmailHtml(String userName, String resetUrl) {
        return String.format("""
            <!DOCTYPE html>
            <html lang="fr">
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>Réinitialisation de mot de passe - OHSE Capital</title>
                <style>
                    * {
                        margin: 0;
                        padding: 0;
                        box-sizing: border-box;
                    }
                    
                    /* Override email client default styles */
                    a {
                        color: #8B4513 !important;
                        text-decoration: none !important;
                    }
                    
                    a:hover {
                        color: #A0522D !important;
                        text-decoration: underline !important;
                    }
                    
                    /* Force button styles */
                    .reset-button, .reset-button * {
                        color: #ffffff !important;
                        text-decoration: none !important;
                    }
                    
                    .reset-button:hover, .reset-button:hover * {
                        color: #ffffff !important;
                    }
                    
                    body {
                        font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
                        line-height: 1.6;
                        color: #333;
                        background: linear-gradient(135deg, #f8fafc 0%%, #e2e8f0 100%%);
                        min-height: 100vh;
                        padding: 20px;
                    }
                    
                    .email-container {
                        max-width: 600px;
                        margin: 0 auto;
                        background: #ffffff;
                        border-radius: 20px;
                        overflow: hidden;
                        box-shadow: 0 20px 40px rgba(0, 0, 0, 0.1);
                        position: relative;
                    }
                    
                    .header {
                        background: linear-gradient(135deg, #8B4513 0%%, #A0522D 100%%);
                        padding: 40px 30px;
                        text-align: center;
                        position: relative;
                        overflow: hidden;
                    }
                    
                    .header::before {
                        content: '';
                        position: absolute;
                        top: -50%%;
                        left: -50%%;
                        width: 200%%;
                        height: 200%%;
                        background: radial-gradient(circle, rgba(255,255,255,0.1) 0%%, transparent 70%%);
                        animation: shimmer 3s ease-in-out infinite;
                    }
                    
                    @keyframes shimmer {
                        0%%, 100%% { transform: rotate(0deg); }
                        50%% { transform: rotate(180deg); }
                    }
                    
                    .logo-container {
                        position: relative;
                        z-index: 1;
                        margin-bottom: 20px;
                    }
                    
                    .logo {
                        width: 120px;
                        height: auto;
                        border-radius: 12px;
                        box-shadow: 0 8px 25px rgba(0, 0, 0, 0.2);
                    }
                    
                    .company-name {
                        color: #ffffff;
                        font-size: 28px;
                        font-weight: bold;
                        margin-bottom: 8px;
                        position: relative;
                        z-index: 1;
                    }
                    
                    .subtitle {
                        color: #D2B48C;
                        font-size: 16px;
                        position: relative;
                        z-index: 1;
                    }
                    
                    .content {
                        padding: 50px 40px;
                        background: #ffffff;
                    }
                    
                    .greeting {
                        font-size: 24px;
                        color: #8B4513;
                        margin-bottom: 25px;
                        font-weight: 600;
                        text-align: center;
                    }
                    
                    .message {
                        font-size: 16px;
                        color: #475569;
                        margin-bottom: 30px;
                        line-height: 1.8;
                        text-align: center;
                    }
                    
                    .button-container {
                        text-align: center;
                        margin: 40px 0;
                    }
                    
                    .reset-button {
                        display: inline-block;
                        background: linear-gradient(135deg, #8B4513 0%%, #A0522D 100%%);
                        color: #ffffff !important;
                        padding: 18px 40px;
                        text-decoration: none;
                        border-radius: 50px;
                        font-weight: 600;
                        font-size: 16px;
                        transition: all 0.3s ease;
                        box-shadow: 0 8px 25px rgba(139, 69, 19, 0.3);
                        position: relative;
                        overflow: hidden;
                        border: none;
                        outline: none;
                    }
                    
                    .reset-button span {
                        color: #ffffff !important;
                    }
                    
                    .reset-button:visited {
                        color: #ffffff !important;
                    }
                    
                    .reset-button:active {
                        color: #ffffff !important;
                    }
                    
                    .reset-button::before {
                        content: '';
                        position: absolute;
                        top: 0;
                        left: -100%%;
                        width: 100%%;
                        height: 100%%;
                        background: linear-gradient(90deg, transparent, rgba(255,255,255,0.2), transparent);
                        transition: left 0.5s;
                    }
                    
                    .reset-button:hover::before {
                        left: 100%%;
                    }
                    
                    .reset-button:hover {
                        transform: translateY(-3px);
                        box-shadow: 0 12px 35px rgba(139, 69, 19, 0.4);
                    }
                    
                    .security-note {
                        background: linear-gradient(135deg, #fef3c7 0%%, #fde68a 100%%);
                        border: 2px solid #f59e0b;
                        border-radius: 15px;
                        padding: 20px;
                        margin: 30px 0;
                        color: #92400e;
                        text-align: center;
                        position: relative;
                    }
                    
                    .security-note::before {
                        content: '🔒';
                        font-size: 24px;
                        display: block;
                        margin-bottom: 10px;
                    }
                    
                    .footer {
                        background: linear-gradient(135deg, #f8fafc 0%%, #e2e8f0 100%%);
                        padding: 30px 40px;
                        text-align: center;
                        border-top: 1px solid #e2e8f0;
                    }
                    
                    .footer-text {
                        color: #64748b;
                        font-size: 14px;
                        line-height: 1.6;
                    }
                    
                    .link {
                        color: #8B4513;
                        text-decoration: none;
                        font-weight: 500;
                    }
                    
                    .link:hover {
                        text-decoration: underline;
                        color: #A0522D;
                    }
                    
                    .divider {
                        height: 1px;
                        background: linear-gradient(90deg, transparent, #e2e8f0, transparent);
                        margin: 30px 0;
                    }
                    
                    .contact-info {
                        background: #f8fafc;
                        border-radius: 12px;
                        padding: 20px;
                        margin: 20px 0;
                        text-align: center;
                    }
                    
                    .contact-info h4 {
                        color: #8B4513;
                        font-size: 16px;
                        margin-bottom: 10px;
                        font-weight: 600;
                    }
                    
                    .contact-info p {
                        color: #64748b;
                        font-size: 14px;
                        margin: 5px 0;
                    }
                </style>
            </head>
            <body>
                <div class="email-container">
                    <div class="header">
                        <div class="logo-container">
                            <img src="https://i.ibb.co/84r5gPHC/Logo-ohse.png" alt="OHSE Capital Logo" class="logo">
                        </div>
                        <div class="company-name">OHSE CAPITAL</div>
                    </div>
                    
                    <div class="content">
                        <div class="greeting">Bonjour %s,</div>
                        
                        <div class="message">
                            Vous avez demandé la réinitialisation de votre mot de passe pour votre compte OHSE Capital.
                        </div>
                        
                        <div class="message">
                            Pour réinitialiser votre mot de passe en toute sécurité, veuillez cliquer sur le bouton ci-dessous :
                        </div>
                        
                        <div class="button-container">
                            <a href="%s" class="reset-button">
                                <span style="color: #ffffff !important;">🔐 Réinitialiser mon mot de passe</span>
                            </a>
                        </div>
                        
                        <div class="security-note">
                            <strong>Sécurité :</strong> Ce lien est unique et sécurisé. Il expirera dans 24 heures pour des raisons de sécurité. 
                            Si vous n'avez pas demandé cette réinitialisation, veuillez ignorer cet email.
                        </div>
                        
                        <div class="divider"></div>
                        
                        <div class="contact-info">
                            <h4>Besoin d'aide ?</h4>
                            <p>Pour toute question concernant votre compte, contactez notre équipe support :</p>
                            <p><strong>Email :</strong> support@ohse.com</p>
                        </div>
                    </div>
                    
                    <div class="footer">
                        <div class="footer-text">
                            Cet email a été envoyé automatiquement. Veuillez ne pas y répondre.<br>
                            <strong>OHSE Capital - Votre partenaire de confiance</strong><br>
                            © 2024 OHSE Capital. Tous droits réservés.
                        </div>
                    </div>
                </div>
            </body>
            </html>
            """, userName, resetUrl, resetUrl, resetUrl);
    }

    private String createPasswordResetNotificationHtml(String userName, String resetUrl) {
        return String.format("""
            <!DOCTYPE html>
            <html lang="fr">
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>Réinitialisation de mot de passe - OHSE Capital</title>
                <style>
                    * {
                        margin: 0;
                        padding: 0;
                        box-sizing: border-box;
                    }
                    
                    /* Override email client default styles */
                    a {
                        color: #8B4513 !important;
                        text-decoration: none !important;
                    }
                    
                    a:hover {
                        color: #A0522D !important;
                        text-decoration: underline !important;
                    }
                    
                    /* Force button styles */
                    .reset-button, .reset-button * {
                        color: #ffffff !important;
                        text-decoration: none !important;
                    }
                    
                    .reset-button:hover, .reset-button:hover * {
                        color: #ffffff !important;
                    }
                    
                    body {
                        font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
                        line-height: 1.6;
                        color: #333;
                        background: linear-gradient(135deg, #f8fafc 0%%, #e2e8f0 100%%);
                        min-height: 100vh;
                        padding: 20px;
                    }
                    
                    .email-container {
                        max-width: 600px;
                        margin: 0 auto;
                        background: #ffffff;
                        border-radius: 20px;
                        overflow: hidden;
                        box-shadow: 0 20px 40px rgba(0, 0, 0, 0.1);
                        position: relative;
                    }
                    
                    .header {
                        background: linear-gradient(135deg, #8B4513 0%%, #A0522D 100%%);
                        padding: 40px 30px;
                        text-align: center;
                        position: relative;
                        overflow: hidden;
                    }
                    
                    .header::before {
                        content: '';
                        position: absolute;
                        top: -50%%;
                        left: -50%%;
                        width: 200%%;
                        height: 200%%;
                        background: radial-gradient(circle, rgba(255,255,255,0.1) 0%%, transparent 70%%);
                        animation: shimmer 3s ease-in-out infinite;
                    }
                    
                    @keyframes shimmer {
                        0%%, 100%% { transform: rotate(0deg); }
                        50%% { transform: rotate(180deg); }
                    }
                    
                    .logo-container {
                        position: relative;
                        z-index: 1;
                        margin-bottom: 20px;
                    }
                    
                    .logo {
                        width: 120px;
                        height: auto;
                        border-radius: 12px;
                        box-shadow: 0 8px 25px rgba(0, 0, 0, 0.2);
                    }
                    
                    .company-name {
                        color: #ffffff;
                        font-size: 28px;
                        font-weight: bold;
                        margin-bottom: 8px;
                        position: relative;
                        z-index: 1;
                    }
                    
                    .subtitle {
                        color: #D2B48C;
                        font-size: 16px;
                        position: relative;
                        z-index: 1;
                    }
                    
                    .content {
                        padding: 50px 40px;
                        background: #ffffff;
                    }
                    
                    .greeting {
                        font-size: 24px;
                        color: #8B4513;
                        margin-bottom: 25px;
                        font-weight: 600;
                        text-align: center;
                    }
                    
                    .message {
                        font-size: 16px;
                        color: #475569;
                        margin-bottom: 30px;
                        line-height: 1.8;
                        text-align: center;
                    }
                    
                    .button-container {
                        text-align: center;
                        margin: 40px 0;
                    }
                    
                    .reset-button {
                        display: inline-block;
                        background: linear-gradient(135deg, #8B4513 0%%, #A0522D 100%%);
                        color: #ffffff;
                        padding: 18px 40px;
                        text-decoration: none;
                        border-radius: 50px;
                        font-weight: 600;
                        font-size: 16px;
                        transition: all 0.3s ease;
                        box-shadow: 0 8px 25px rgba(139, 69, 19, 0.3);
                        position: relative;
                        overflow: hidden;
                    }
                    
                    .reset-button::before {
                        content: '';
                        position: absolute;
                        top: 0;
                        left: -100%%;
                        width: 100%%;
                        height: 100%%;
                        background: linear-gradient(90deg, transparent, rgba(255,255,255,0.2), transparent);
                        transition: left 0.5s;
                    }
                    
                    .reset-button:hover::before {
                        left: 100%%;
                    }
                    
                    .reset-button:hover {
                        transform: translateY(-3px);
                        box-shadow: 0 12px 35px rgba(139, 69, 19, 0.4);
                    }
                    
                    .security-note {
                        background: linear-gradient(135deg, #fef3c7 0%%, #fde68a 100%%);
                        border: 2px solid #f59e0b;
                        border-radius: 15px;
                        padding: 20px;
                        margin: 30px 0;
                        color: #92400e;
                        text-align: center;
                        position: relative;
                    }
                    
                    .security-note::before {
                        content: '🔒';
                        font-size: 24px;
                        display: block;
                        margin-bottom: 10px;
                    }
                    
                    .footer {
                        background: linear-gradient(135deg, #f8fafc 0%%, #e2e8f0 100%%);
                        padding: 30px 40px;
                        text-align: center;
                        border-top: 1px solid #e2e8f0;
                    }
                    
                    .footer-text {
                        color: #64748b;
                        font-size: 14px;
                        line-height: 1.6;
                    }
                    
                    .link {
                        color: #8B4513;
                        text-decoration: none;
                        font-weight: 500;
                    }
                    
                    .link:hover {
                        text-decoration: underline;
                        color: #A0522D;
                    }
                    
                    .divider {
                        height: 1px;
                        background: linear-gradient(90deg, transparent, #e2e8f0, transparent);
                        margin: 30px 0;
                    }
                    
                    .contact-info {
                        background: #f8fafc;
                        border-radius: 12px;
                        padding: 20px;
                        margin: 20px 0;
                        text-align: center;
                    }
                    
                    .contact-info h4 {
                        color: #8B4513;
                        font-size: 16px;
                        margin-bottom: 10px;
                        font-weight: 600;
                    }
                    
                    .contact-info p {
                        color: #64748b;
                        font-size: 14px;
                        margin: 5px 0;
                    }
                </style>
            </head>
            <body>
                <div class="email-container">
                    <div class="header">
                        <div class="logo-container">
                            <img src="https://i.ibb.co/84r5gPHC/Logo-ohse.png" alt="OHSE Capital Logo" class="logo">
                        </div>
                        <div class="company-name">OHSE CAPITAL</div>
                    </div>
                    
                    <div class="content">
                        <div class="greeting">Bonjour %s,</div>
                        
                        <div class="message">
                            Nous avons reçu une demande de réinitialisation de votre mot de passe pour votre compte OHSE Capital.
                        </div>
                        
                        <div class="message">
                            Pour réinitialiser votre mot de passe en toute sécurité, veuillez cliquer sur le bouton ci-dessous :
                        </div>
                        
                        <div class="button-container">
                            <a href="%s" class="reset-button">
                                <span style="color: #ffffff !important;">🔐 Réinitialiser mon mot de passe</span>
                            </a>
                        </div>
                        
                        <div class="security-note">
                            <strong>Sécurité :</strong> Ce lien est unique et sécurisé. Il expirera dans 24 heures pour des raisons de sécurité. 
                            Si vous n'avez pas demandé cette réinitialisation, veuillez ignorer cet email.
                        </div>
                        
                        <div class="divider"></div>
                        
                        <div class="contact-info">
                            <h4>Besoin d'aide ?</h4>
                            <p>Pour toute question concernant votre compte, contactez notre équipe support :</p>
                            <p><strong>Email :</strong> support@ohse.com</p>
                        </div>
                    </div>
                    
                    <div class="footer">
                        <div class="footer-text">
                            Cet email a été envoyé automatiquement. Veuillez ne pas y répondre.<br>
                            <strong>OHSE Capital - Votre partenaire de confiance</strong><br>
                            © 2024 OHSE Capital. Tous droits réservés.
                        </div>
                    </div>
                </div>
            </body>
            </html>
            """, userName, resetUrl);
    }

    // Medical Visit Request Email Methods
    public boolean sendMedicalVisitRequestEmail(String toEmail, String employeeName, String motif, String date, String time, MedicalVisitType visitType) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            String typeLabel = getVisitTypeLabel(visitType);
            helper.setSubject("Votre demande de visite (" + typeLabel + ") a été envoyée - OHSE Capital");
            String htmlContent = createMedicalVisitRequestEmailHtml(employeeName, motif, date, time, typeLabel);
            helper.setText(htmlContent, true);
            mailSender.send(message);
            log.info("Medical visit request email sent successfully to: {}", toEmail);
            return true;
        } catch (Exception e) {
            log.error("Failed to send medical visit request email to: {}", toEmail, e);
            return false;
        }
    }



    public boolean sendProposalEmail(String toEmail, String employeeName, String proposedDate, String proposedTime, MedicalVisitType visitType) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            String typeLabel = getVisitTypeLabel(visitType);
            helper.setSubject("Proposition de créneau - Visite médicale (" + typeLabel + ") - OHSE Capital");
            
            String htmlContent = createProposalEmailHtml(employeeName, proposedDate, proposedTime);
            helper.setText(htmlContent, true);
            
            mailSender.send(message);
            log.info("Proposal email sent successfully to: {}", toEmail);
            return true;
            
        } catch (Exception e) {
            log.error("Failed to send proposal email to: {}", toEmail, e);
            return false;
        }
    }

    public boolean sendConfirmationEmail(String toEmail, String employeeName, String confirmedDate, String confirmedTime, String notes, MedicalVisitType visitType) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            String typeLabel = getVisitTypeLabel(visitType);
            helper.setSubject("Votre visite (" + typeLabel + ") a été confirmée - OHSE Capital");
            
            String htmlContent = createConfirmationEmailHtml(employeeName, confirmedDate, confirmedTime, notes);
            helper.setText(htmlContent, true);
            
            mailSender.send(message);
            log.info("Confirmation email sent successfully to: {}", toEmail);
            return true;
            
        } catch (Exception e) {
            log.error("Failed to send confirmation email to: {}", toEmail, e);
            return false;
        }
    }

    public boolean sendMedicalStaffNotificationEmail(String toEmail, String staffName, String employeeName, 
                                                   String department, String motif, String date, String time, MedicalVisitType visitType) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            String typeLabel = getVisitTypeLabel(visitType);
            helper.setSubject("Vous avez reçu une demande de visite (" + typeLabel + ") - OHSE Capital");
            
            String htmlContent = createMedicalStaffNotificationEmailHtml(staffName, employeeName, department, motif, date, time, typeLabel);
            helper.setText(htmlContent, true);
            
            mailSender.send(message);
            log.info("Medical staff notification email sent successfully to: {}", toEmail);
            return true;
            
        } catch (Exception e) {
            log.error("Failed to send medical staff notification email to: {}", toEmail, e);
            return false;
        }
    }

    private String createMedicalVisitRequestEmailHtml(String employeeName, String motif, String date, String time, String typeLabel) {
        return String.format("""
            <!DOCTYPE html>
            <html lang="fr">
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>Demande de visite médicale %s - OHSE Capital</title>
                <style>
                    body {
                        font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
                        line-height: 1.6;
                        color: #333;
                        background: linear-gradient(135deg, #f8fafc 0%%, #e2e8f0 100%%);
                        min-height: 100vh;
                        padding: 20px;
                    }
                    
                    .email-container {
                        max-width: 600px;
                        margin: 0 auto;
                        background: #ffffff;
                        border-radius: 20px;
                        overflow: hidden;
                        box-shadow: 0 20px 40px rgba(0, 0, 0, 0.1);
                    }
                    
                    .header {
                        background: linear-gradient(135deg, #8B4513 0%%, #A0522D 100%%);
                        padding: 40px 30px;
                        text-align: center;
                    }
                    
                    .logo {
                        width: 120px;
                        height: auto;
                        border-radius: 12px;
                        box-shadow: 0 8px 25px rgba(0, 0, 0, 0.2);
                    }
                    
                    .company-name {
                        color: #ffffff;
                        font-size: 28px;
                        font-weight: bold;
                        margin-top: 20px;
                    }
                    
                    .content {
                        padding: 50px 40px;
                        background: #ffffff;
                    }
                    
                    .greeting {
                        font-size: 24px;
                        color: #8B4513;
                        margin-bottom: 25px;
                        font-weight: 600;
                        text-align: center;
                    }
                    
                    .message {
                        font-size: 16px;
                        color: #475569;
                        margin-bottom: 30px;
                        line-height: 1.8;
                        text-align: center;
                    }
                    
                    .info-box {
                        background: linear-gradient(135deg, #f0f9ff 0%%, #e0f2fe 100%%);
                        border: 2px solid #0ea5e9;
                        border-radius: 15px;
                        padding: 25px;
                        margin: 30px 0;
                        color: #0c4a6e;
                        text-align: center;
                    }
                    
                    .footer {
                        background: linear-gradient(135deg, #f8fafc 0%%, #e2e8f0 100%%);
                        padding: 30px 40px;
                        text-align: center;
                        border-top: 1px solid #e2e8f0;
                    }
                    
                    .footer-text {
                        color: #64748b;
                        font-size: 14px;
                        line-height: 1.6;
                    }
                </style>
            </head>
            <body>
                <div class="email-container">
                    <div class="header">
                        <img src="https://i.ibb.co/84r5gPHC/Logo-ohse.png" alt="OHSE Capital Logo" class="logo">
                        <div class="company-name">OHSE CAPITAL</div>
                    </div>
                    
                    <div class="content">
                        <div class="greeting">Bonjour %s,</div>
                        
                        <div class="message">
                            Votre demande de visite %s a été envoyée avec succès !
                        </div>
                        
                        <div class="info-box">
                            <h3 style="margin-bottom: 15px;">📋 Détails de votre demande</h3>
                            <p><strong>Motif :</strong> %s</p>
                            <p><strong>Date souhaitée :</strong> %s</p>
                            <p><strong>Heure souhaitée :</strong> %s</p>
                        </div>
                        
                        <div class="message">
                            Notre équipe médicale va examiner votre demande et vous confirmer le créneau ou vous proposer une alternative.
                            Vous recevrez une notification dès que votre rendez-vous sera confirmé.
                        </div>
                    </div>
                    
                    <div class="footer">
                        <div class="footer-text">
                            Cet email a été envoyé automatiquement. Veuillez ne pas y répondre.<br>
                            <strong>OHSE Capital - Votre partenaire de confiance</strong><br>
                            © 2024 OHSE Capital. Tous droits réservés.
                        </div>
                    </div>
                </div>
            </body>
            </html>
            """, typeLabel, employeeName, typeLabel, motif, date, time);
    }

    private String createProposalEmailHtml(String employeeName, String proposedDate, String proposedTime) {
        return String.format("""
            <!DOCTYPE html>
            <html lang=\"fr\">
            <head>
                <meta charset=\"UTF-8\">
                <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">
                <title>Proposition de créneau - OHSE Capital</title>
                <style>
                    body {
                        font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
                        line-height: 1.6;
                        color: #333;
                        background: linear-gradient(135deg, #f8fafc 0%%, #e2e8f0 100%%);
                        min-height: 100vh;
                        padding: 20px;
                    }
                    .email-container {
                        max-width: 600px;
                        margin: 0 auto;
                        background: #ffffff;
                        border-radius: 20px;
                        overflow: hidden;
                        box-shadow: 0 20px 40px rgba(0, 0, 0, 0.1);
                    }
                    .header {
                        background: linear-gradient(135deg, #8B4513 0%%, #A0522D 100%%);
                        padding: 40px 30px;
                        text-align: center;
                        color: white;
                    }
                    .content {
                        padding: 50px 40px;
                        background: #ffffff;
                    }
                    .greeting {
                        font-size: 22px;
                        color: #8B4513;
                        margin-bottom: 20px;
                        font-weight: 600;
                        text-align: center;
                    }
                    .message {
                        font-size: 16px;
                        color: #475569;
                        margin-bottom: 30px;
                        line-height: 1.8;
                        text-align: center;
                    }
                    .proposal-box {
                        background: linear-gradient(135deg, #fef3c7 0%%, #fde68a 100%%);
                        border: 2px solid #f59e0b;
                        border-radius: 15px;
                        padding: 25px;
                        margin: 30px 0;
                        color: #92400e;
                        text-align: center;
                    }
                    .footer {
                        background: linear-gradient(135deg, #f8fafc 0%%, #e2e8f0 100%%);
                        padding: 30px 40px;
                        text-align: center;
                        border-top: 1px solid #e2e8f0;
                    }
                    .footer-text {
                        color: #64748b;
                        font-size: 14px;
                        line-height: 1.6;
                    }
                </style>
            </head>
            <body>
                <div class=\"email-container\">
                    <div class=\"header\">
                        <img src=\"https://i.ibb.co/84r5gPHC/Logo-ohse.png\" alt=\"OHSE Capital Logo\" style=\"width: 120px; height: auto; border-radius: 12px; box-shadow: 0 8px 25px rgba(0, 0, 0, 0.2);\">
                        <div style=\"color: #fff; font-size: 28px; font-weight: bold; margin-top: 20px;\">OHSE CAPITAL</div>
                    </div>
                    <div class=\"content\">
                        <div class=\"greeting\">Bonjour %s,</div>
                        <div class=\"message\">
                            Nous avons bien pris en compte votre demande de visite médicale.<br>
                            Le service médical vous propose le créneau suivant :
                        </div>
                        <div class=\"proposal-box\">
                            <strong>Date :</strong> %s<br>
                            <strong>Heure :</strong> %s
                        </div>
                        <div class=\"message\">
                            Merci de confirmer ce créneau dans votre espace personnel ou de nous contacter si vous souhaitez une autre date.<br>
                            <br>
                            Cordialement,<br>
                            <strong>L'équipe OHSE Capital</strong>
                        </div>
                    </div>
                    <div class=\"footer\">
                        <div class=\"footer-text\">Cet email a été envoyé automatiquement. Merci de ne pas y répondre.<br>© 2024 OHSE Capital. Tous droits réservés.</div>
                    </div>
                </div>
            </body>
            </html>
            """, employeeName, proposedDate, proposedTime);
    }

    private String createConsignesSection(String notes) {
        if (notes == null || notes.trim().isEmpty()) {
            return "";
        }
        
        return String.format("""
            <div class="consignes-box" style="
                background: linear-gradient(135deg, #fef3c7 0%%, #fde68a 100%%);
                border: 2px solid #f59e0b;
                border-radius: 15px;
                padding: 25px;
                margin: 30px 0;
                color: #92400e;
                text-align: left;
            ">
                <h3 style="margin-bottom: 15px; color: #92400e; text-align: center;">📋 Consignes importantes</h3>
                <div style="white-space: pre-line; line-height: 1.6;">%s</div>
            </div>
            """, notes);
    }

    private String createConfirmationEmailHtml(String employeeName, String confirmedDate, String confirmedTime, String notes) {
        return String.format("""
            <!DOCTYPE html>
            <html lang="fr">
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>Visite médicale confirmée - OHSE Capital</title>
                <style>
                    body {
                        font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
                        line-height: 1.6;
                        color: #333;
                        background: linear-gradient(135deg, #f8fafc 0%%, #e2e8f0 100%%);
                        min-height: 100vh;
                        padding: 20px;
                    }
                    
                    .email-container {
                        max-width: 600px;
                        margin: 0 auto;
                        background: #ffffff;
                        border-radius: 20px;
                        overflow: hidden;
                        box-shadow: 0 20px 40px rgba(0, 0, 0, 0.1);
                    }
                    
                    .header {
                        background: linear-gradient(135deg, #8B4513 0%%, #A0522D 100%%);
                        padding: 40px 30px;
                        text-align: center;
                    }
                    
                    .logo {
                        width: 120px;
                        height: auto;
                        border-radius: 12px;
                        box-shadow: 0 8px 25px rgba(0, 0, 0, 0.2);
                    }
                    
                    .company-name {
                        color: #ffffff;
                        font-size: 28px;
                        font-weight: bold;
                        margin-top: 20px;
                    }
                    
                    .content {
                        padding: 50px 40px;
                        background: #ffffff;
                    }
                    
                    .greeting {
                        font-size: 24px;
                        color: #8B4513;
                        margin-bottom: 25px;
                        font-weight: 600;
                        text-align: center;
                    }
                    
                    .message {
                        font-size: 16px;
                        color: #475569;
                        margin-bottom: 30px;
                        line-height: 1.8;
                        text-align: center;
                    }
                    
                    .confirmation-box {
                        background: linear-gradient(135deg, #d1fae5 0%%, #a7f3d0 100%%);
                        border: 2px solid #10b981;
                        border-radius: 15px;
                        padding: 25px;
                        margin: 30px 0;
                        color: #065f46;
                        text-align: center;
                    }
                    
                    .footer {
                        background: linear-gradient(135deg, #f8fafc 0%%, #e2e8f0 100%%);
                        padding: 30px 40px;
                        text-align: center;
                        border-top: 1px solid #e2e8f0;
                    }
                    
                    .footer-text {
                        color: #64748b;
                        font-size: 14px;
                        line-height: 1.6;
                    }
                </style>
            </head>
            <body>
                <div class="email-container">
                    <div class="header">
                        <img src="https://i.ibb.co/84r5gPHC/Logo-ohse.png" alt="OHSE Capital Logo" class="logo">
                        <div class="company-name">OHSE CAPITAL</div>
                    </div>
                    
                    <div class="content">
                        <div class="greeting">Bonjour %s,</div>
                        
                        <div class="message">
                            Votre visite a été confirmée !
                        </div>
                        
                        <div class="confirmation-box">
                            <h3 style="margin-bottom: 15px;">✅ Rendez-vous confirmé</h3>
                            <p><strong>Date :</strong> %s</p>
                            <p><strong>Heure :</strong> %s</p>
                        </div>
                        
                        %s
                        
                        <div class="message">
                            Nous vous attendons à l'heure prévue. N'oubliez pas d'apporter vos documents médicaux si nécessaire.
                        </div>
                    </div>
                    
                    <div class="footer">
                        <div class="footer-text">
                            Cet email a été envoyé automatiquement. Veuillez ne pas y répondre.<br>
                            <strong>OHSE Capital - Votre partenaire de confiance</strong><br>
                            © 2024 OHSE Capital. Tous droits réservés.
                        </div>
                    </div>
                </div>
            </body>
            </html>
            """, employeeName, confirmedDate, confirmedTime, createConsignesSection(notes));
    }

    private String createMedicalStaffNotificationEmailHtml(String staffName, String employeeName, String department, String motif, String date, String time, String typeLabel) {
            String subject = "Nouvelle demande de visite médicale " + typeLabel + " - OHSE Capital";

        return String.format("""
            <!DOCTYPE html>
            <html lang="fr">
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>%s - OHSE Capital</title>
                <style>
                    * {
                        margin: 0;
                        padding: 0;
                        box-sizing: border-box;
                    }
                    
                    /* Override email client default styles */
                    a {
                        color: #8B4513 !important;
                        text-decoration: none !important;
                    }
                    
                    a:hover {
                        color: #A0522D !important;
                        text-decoration: underline !important;
                    }
                    
                    /* Force button styles */
                    .reset-button, .reset-button * {
                        color: #ffffff !important;
                        text-decoration: none !important;
                    }
                    
                    .reset-button:hover, .reset-button:hover * {
                        color: #ffffff !important;
                    }
                    
                    body {
                        font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
                        line-height: 1.6;
                        color: #333;
                        background: linear-gradient(135deg, #f8fafc 0%%, #e2e8f0 100%%);
                        min-height: 100vh;
                        padding: 20px;
                    }
                    
                    .email-container {
                        max-width: 600px;
                        margin: 0 auto;
                        background: #ffffff;
                        border-radius: 20px;
                        overflow: hidden;
                        box-shadow: 0 20px 40px rgba(0, 0, 0, 0.1);
                        position: relative;
                    }
                    
                    .header {
                        background: linear-gradient(135deg, #8B4513 0%%, #A0522D 100%%);
                        padding: 40px 30px;
                        text-align: center;
                        position: relative;
                        overflow: hidden;
                    }
                    
                    .header::before {
                        content: '';
                        position: absolute;
                        top: -50%%;
                        left: -50%%;
                        width: 200%%;
                        height: 200%%;
                        background: radial-gradient(circle, rgba(255,255,255,0.1) 0%%, transparent 70%%);
                        animation: shimmer 3s ease-in-out infinite;
                    }
                    
                    @keyframes shimmer {
                        0%%, 100%% { transform: rotate(0deg); }
                        50%% { transform: rotate(180deg); }
                    }
                    
                    .logo-container {
                        position: relative;
                        z-index: 1;
                        margin-bottom: 20px;
                    }
                    
                    .logo {
                        width: 120px;
                        height: auto;
                        border-radius: 12px;
                        box-shadow: 0 8px 25px rgba(0, 0, 0, 0.2);
                    }
                    
                    .company-name {
                        color: #ffffff;
                        font-size: 28px;
                        font-weight: bold;
                        margin-bottom: 8px;
                        position: relative;
                        z-index: 1;
                    }
                    
                    .subtitle {
                        color: #D2B48C;
                        font-size: 16px;
                        position: relative;
                        z-index: 1;
                    }
                    
                    .content {
                        padding: 50px 40px;
                        background: #ffffff;
                    }
                    
                    .greeting {
                        font-size: 24px;
                        color: #8B4513;
                        margin-bottom: 25px;
                        font-weight: 600;
                        text-align: center;
                    }
                    
                    .message {
                        font-size: 16px;
                        color: #475569;
                        margin-bottom: 30px;
                        line-height: 1.8;
                        text-align: center;
                    }
                    
                    .notification-box {
                        background: linear-gradient(135deg, #fef3c7 0%%, #fde68a 100%%);
                        border: 2px solid #f59e0b;
                        border-radius: 15px;
                        padding: 25px;
                        margin: 30px 0;
                        color: #92400e;
                        text-align: center;
                    }
                    
                    .footer {
                        background: linear-gradient(135deg, #f8fafc 0%%, #e2e8f0 100%%);
                        padding: 30px 40px;
                        text-align: center;
                        border-top: 1px solid #e2e8f0;
                    }
                    
                    .footer-text {
                        color: #64748b;
                        font-size: 14px;
                        line-height: 1.6;
                    }
                    
                    .link {
                        color: #8B4513;
                        text-decoration: none;
                        font-weight: 500;
                    }
                    
                    .link:hover {
                        text-decoration: underline;
                        color: #A0522D;
                    }
                    
                    .divider {
                        height: 1px;
                        background: linear-gradient(90deg, transparent, #e2e8f0, transparent);
                        margin: 30px 0;
                    }
                    
                    .contact-info {
                        background: #f8fafc;
                        border-radius: 12px;
                        padding: 20px;
                        margin: 20px 0;
                        text-align: center;
                    }
                    
                    .contact-info h4 {
                        color: #8B4513;
                        font-size: 16px;
                        margin-bottom: 10px;
                        font-weight: 600;
                    }
                    
                    .contact-info p {
                        color: #64748b;
                        font-size: 14px;
                        margin: 5px 0;
                    }
                </style>
            </head>
            <body>
                <div class="email-container">
                    <div class="header">
                        <div class="logo-container">
                            <img src="https://i.ibb.co/84r5gPHC/Logo-ohse.png" alt="OHSE Capital Logo" class="logo">
                        </div>
                        <div class="company-name">OHSE CAPITAL</div>
                    </div>
                    
                    <div class="content">
                        <div class="greeting">Bonjour %s,</div>
                        
                        <div class="message">
                            Vous avez reçu une demande de visite %s de <strong>%s</strong>.
                        </div>
                        
                        <div class="notification-box">
                            <h3 style="margin-bottom: 15px;">📋 Détails de la demande</h3>
                            <p><strong>Motif :</strong> %s</p>
                            <p><strong>Date souhaitée :</strong> %s</p>
                            <p><strong>Heure souhaitée :</strong> %s</p>
                            <p><strong>Département :</strong> %s</p>
                        </div>
                        
                        <div class="message">
                            Veuillez confirmer ce créneau ou proposer une alternative dans votre espace personnel.
                        </div>
                    </div>
                    
                    <div class="footer">
                        <div class="footer-text">
                            Cet email a été envoyé automatiquement. Veuillez ne pas y répondre.<br>
                            <strong>OHSE Capital - Votre partenaire de confiance</strong><br>
                            © 2024 OHSE Capital. Tous droits réservés.
                        </div>
                    </div>
                </div>
            </body>
            </html>
            """, subject, staffName, typeLabel, employeeName, motif, date, time, department);
    }

    public void sendCustomMedicalStaffNotificationEmail(String to, String staffName, String subject, String message) {
        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
            
            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject(subject);
            
            String htmlContent = createCustomMedicalStaffNotificationEmailHtml(staffName, subject, message);
            helper.setText(htmlContent, true);
            
            mailSender.send(mimeMessage);
            log.info("Sent custom medical staff notification email to: {}", to);
            
        } catch (Exception e) {
            log.error("Failed to send custom medical staff notification email to: {}", to, e);
        }
    }
    
    public boolean sendRepriseRequestNotificationEmail(String toEmail, String employeeName, String repriseCategory, String repriseDetails, String dueDate, String notes) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            helper.setSubject("Demande de visite médicale de reprise - OHSE Capital");
            
            String htmlContent = createRepriseRequestNotificationEmailHtml(employeeName, repriseCategory, repriseDetails, dueDate, notes);
            helper.setText(htmlContent, true);
            
            mailSender.send(message);
            log.info("Reprise request notification email sent successfully to: {}", toEmail);
            return true;
            
        } catch (Exception e) {
            log.error("Failed to send reprise request notification email to: {}", toEmail, e);
            return false;
        }
    }

    public boolean sendEmployeeProposalConfirmationEmail(String toEmail, String employeeName, String proposedDate, String proposedTime, MedicalVisitType visitType) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            String typeLabel = getVisitTypeLabel(visitType);
            helper.setSubject("Votre nouvelle proposition de créneau (visite " + typeLabel + ") a été envoyée - OHSE Capital");
            
            String htmlContent = createEmployeeProposalConfirmationEmailHtml(employeeName, proposedDate, proposedTime, typeLabel);
            helper.setText(htmlContent, true);
            
            mailSender.send(message);
            log.info("Employee proposal confirmation email sent successfully to: {}", toEmail);
            return true;
            
        } catch (Exception e) {
            log.error("Failed to send employee proposal confirmation email to: {}", toEmail, e);
            return false;
        }
    }

    public boolean sendEmployeeAssignedMedicalVisitEmail(String toEmail, String employeeName, String visitType, String date, String time, String notes) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            helper.setSubject("Demande de visite médicale (" + visitType + ") - OHSE Capital");
            String htmlContent = String.format("""
                <!DOCTYPE html>
                <html lang=\"fr\">
                <head>
                    <meta charset=\"UTF-8\"><meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">
                    <title>Demande de visite médicale</title>
                    <style>
                        body{font-family:'Segoe UI',Tahoma,Geneva,Verdana,sans-serif;background:#f8fafc;color:#111827;padding:20px}
                        .card{max-width:600px;margin:0 auto;background:#fff;border-radius:16px;box-shadow:0 10px 25px -10px rgba(0,0,0,.2);overflow:hidden}
                        .header{background:linear-gradient(135deg,#8B4513,#A0522D);color:#fff;padding:24px;text-align:center}
                        .content{padding:24px}
                        .box{background:#eff6ff;border:2px solid #60a5fa;color:#1e40af;border-radius:12px;padding:16px;margin:16px 0}
                        .footer{background:#f8fafc;padding:16px;text-align:center;color:#6b7280;font-size:12px}
                    </style>
                </head>
                <body>
                    <div class=\"card\">
                        <div class=\"header\"><h2>OHSE CAPITAL</h2><p>Demande de visite médicale</p></div>
                        <div class=\"content\">
                            <p>Bonjour %s,</p>
                            <p>Vous avez reçu une demande de visite médicale <strong>%s</strong>. Veuillez accepter ou refuser ce créneau.</p>
                            <div class=\"box\">
                                <div><strong>Date :</strong> %s</div>
                                <div><strong>Heure :</strong> %s</div>
                            </div>
                            %s
                            <p>Merci de vous connecter à votre espace pour répondre.</p>
                        </div>
                        <div class=\"footer\">© 2024 OHSE Capital. Tous droits réservés.</div>
                    </div>
                </body>
                </html>
            """, employeeName, visitType, date == null ? "" : date, time == null ? "" : time,
                (notes != null && !notes.isBlank()) ? ("<div style=\"background:#fff7ed;border:1px solid #fdba74;padding:12px;border-radius:8px;margin-bottom:12px;color:#9a3412\"><strong>Consignes :</strong> " + notes + "</div>") : "");
            helper.setText(htmlContent, true);
            mailSender.send(message);
            log.info("Employee assigned medical visit email sent to: {}", toEmail);
            return true;
        } catch (Exception e) {
            log.error("Failed to send employee assigned medical visit email to: {}", toEmail, e);
            return false;
        }
    }

    private String createEmployeeProposalConfirmationEmailHtml(String employeeName, String proposedDate, String proposedTime, String typeLabel) {
        return String.format("""
            <!DOCTYPE html>
            <html lang="fr">
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>Votre nouvelle proposition de créneau a été envoyée - OHSE Capital</title>
                <style>
                    * {
                        margin: 0;
                        padding: 0;
                        box-sizing: border-box;
                    }
                    body {
                        font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
                        line-height: 1.6;
                        color: #333;
                        background: linear-gradient(135deg, #f8fafc 0%%, #e2e8f0 100%%);
                        min-height: 100vh;
                        padding: 20px;
                    }
                    .email-container {
                        max-width: 600px;
                        margin: 0 auto;
                        background: #ffffff;
                        border-radius: 20px;
                        overflow: hidden;
                        box-shadow: 0 20px 40px rgba(0, 0, 0, 0.1);
                    }
                    .header {
                        background: linear-gradient(135deg, #8B4513 0%%, #A0522D 100%%);
                        padding: 40px 30px;
                        text-align: center;
                        color: white;
                    }
                    .content {
                        padding: 40px 30px;
                    }
                    .proposal-details {
                        background: #f3f4f6;
                        border-radius: 12px;
                        padding: 20px;
                        margin: 20px 0;
                        border-left: 4px solid #8B4513;
                    }
                    .footer {
                        background: #f8fafc;
                        padding: 20px 30px;
                        text-align: center;
                        color: #6b7280;
                        font-size: 14px;
                    }
                </style>
            </head>
            <body>
                <div class="email-container">
                    <div class="header">
                        <h1>Votre proposition a été envoyée 🎉</h1>
                        <p>Confirmation de votre nouvelle proposition de créneau</p>
                    </div>
                    <div class="content">
                        <h2 style="text-align:center; color:#059669; margin-bottom: 20px;">Bravo, votre nouvelle proposition a bien été envoyée !</h2>
                        <h2>Bonjour %s,</h2>
                        <p>Votre nouvelle proposition de créneau pour votre visite médicale %s a été <strong>envoyée avec succès</strong> au service médical.</p>
                        <div class="proposal-details">
                            <h3>Détails de votre proposition :</h3>
                            <p><strong>Date :</strong> %s</p>
                            <p><strong>Heure :</strong> %s</p>
                        </div>
                        <p>Le service médical (infirmier/médecin) va examiner votre proposition et vous contactera pour confirmer ou proposer une alternative.</p>
                        <p>Vous recevrez une notification dès que le service médical aura traité votre demande.</p>
                        <p>Cordialement,<br>
                        <strong>L'équipe OHSE Capital</strong></p>
                    </div>
                    <div class="footer">
                        <p>Cet email a été envoyé automatiquement. Merci de ne pas y répondre.</p>
                        <p>© 2024 OHSE Capital. Tous droits réservés.</p>
                    </div>
                </div>
            </body>
            </html>
            """, employeeName, typeLabel, proposedDate, proposedTime);
    }

    public boolean sendAlternativeSlotProposalEmail(String toEmail, String employeeName, String originalDate, String originalTime, String proposedDate, String proposedTime, MedicalVisitType visitType) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            String typeLabel = getVisitTypeLabel(visitType);
            helper.setSubject("Votre créneau n'a pas été retenu (visite " + typeLabel + ") - Nouvelle proposition - OHSE Capital");
            String htmlContent = createAlternativeSlotProposalEmailHtml(employeeName, originalDate, originalTime, proposedDate, proposedTime);
            helper.setText(htmlContent, true);
            mailSender.send(message);
            log.info("Alternative slot proposal email sent successfully to: {}", toEmail);
            return true;
        } catch (Exception e) {
            log.error("Failed to send alternative slot proposal email to: {}", toEmail, e);
            return false;
        }
    }

    private String getVisitTypeLabel(MedicalVisitType visitType) {
        if (visitType == null) {
            return "spontanée";
        }
        return switch (visitType) {
            case EMBAUCHE -> "d'embauche";
            case PERIODIQUE -> "périodique";
            case SURVEILLANCE_PARTICULIERE -> "de surveillance particulière";
            case REPRISE -> "de reprise";
            case APPEL_MEDECIN -> "à l'appel du médecin";
            case SPONTANEE -> "spontanée";
        };
    }

    private String createAlternativeSlotProposalEmailHtml(String employeeName, String originalDate, String originalTime, String proposedDate, String proposedTime) {
        return String.format("""
            <!DOCTYPE html>
            <html lang="fr">
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>Votre créneau n'a pas été retenu - OHSE Capital</title>
                <style>
                    body {
                        font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
                        line-height: 1.6;
                        color: #333;
                        background: linear-gradient(135deg, #f8fafc 0%%, #e2e8f0 100%%);
                        min-height: 100vh;
                        padding: 20px;
                    }
                    .email-container {
                        max-width: 600px;
                        margin: 0 auto;
                        background: #ffffff;
                        border-radius: 20px;
                        overflow: hidden;
                        box-shadow: 0 20px 40px rgba(0, 0, 0, 0.1);
                    }
                    .header {
                        background: linear-gradient(135deg, #8B4513 0%%, #A0522D 100%%);
                        padding: 40px 30px;
                        text-align: center;
                        color: white;
                    }
                    .content {
                        padding: 40px 30px;
                    }
                    .original-slot {
                        background: #fee2e2;
                        border: 2px solid #ef4444;
                        border-radius: 12px;
                        padding: 20px;
                        margin: 20px 0;
                        color: #991b1b;
                    }
                    .new-slot {
                        background: #fef3c7;
                        border: 2px solid #f59e0b;
                        border-radius: 12px;
                        padding: 20px;
                        margin: 20px 0;
                        color: #92400e;
                    }
                    .footer {
                        background: #f8fafc;
                        padding: 20px 30px;
                        text-align: center;
                        color: #6b7280;
                        font-size: 14px;
                    }
                </style>
            </head>
            <body>
                <div class="email-container">
                    <div class="header">
                        <h1>Votre créneau n'a pas été retenu</h1>
                        <p>Le service médical vous propose un créneau alternatif</p>
                    </div>
                    <div class="content">
                        <h2>Bonjour %s,</h2>
                        <p>Malheureusement, votre créneau initial n'a pas pu être retenu par le service médical.</p>
                        
                        <div class="original-slot">
                            <h3>Votre créneau initial :</h3>
                            <p><strong>Date :</strong> %s</p>
                            <p><strong>Heure :</strong> %s</p>
                        </div>
                        
                        <p>Le service médical vous propose le créneau alternatif suivant :</p>
                        
                        <div class="new-slot">
                            <h3>Nouveau créneau proposé :</h3>
                            <p><strong>Date :</strong> %s</p>
                            <p><strong>Heure :</strong> %s</p>
                        </div>
                        
                        <p>Veuillez accepter ou rejeter cette proposition dans votre espace personnel.</p>
                        <p>Cordialement,<br>
                        <strong>L'équipe OHSE Capital</strong></p>
                    </div>
                    <div class="footer">
                        <p>Cet email a été envoyé automatiquement. Merci de ne pas y répondre.</p>
                        <p>© 2024 OHSE Capital. Tous droits réservés.</p>
                    </div>
                </div>
            </body>
            </html>
            """, employeeName, originalDate, originalTime, proposedDate, proposedTime);
    }
    
    private String createManagerMedicalRequestEmailHtml(String managerName, String employeeName, String visitType, String motif) {
        return String.format("""
            <!DOCTYPE html>
            <html lang="fr">
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>Demande de visite médicale pour un employé - OHSE Capital</title>
                <style>
                    body {
                        font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
                        line-height: 1.6;
                        color: #333;
                        background: linear-gradient(135deg, #f8fafc 0%%, #e2e8f0 100%%);
                        min-height: 100vh;
                        padding: 20px;
                    }
                    .email-container {
                        max-width: 600px;
                        margin: 0 auto;
                        background: #ffffff;
                        border-radius: 20px;
                        overflow: hidden;
                        box-shadow: 0 20px 40px rgba(0, 0, 0, 0.1);
                    }
                    .header {
                        background: linear-gradient(135deg, #8B4513 0%%, #A0522D 100%%);
                        padding: 40px 30px;
                        text-align: center;
                        color: white;
                    }
                    .content {
                        padding: 40px 30px;
                    }
                    .info-box {
                        background: #f0f9ff;
                        border: 2px solid #0ea5e9;
                        border-radius: 12px;
                        padding: 20px;
                        margin: 20px 0;
                        color: #0c4a6e;
                    }
                    .footer {
                        background: #f8fafc;
                        padding: 20px 30px;
                        text-align: center;
                        color: #6b7280;
                        font-size: 14px;
                    }
                </style>
            </head>
            <body>
                <div class="email-container">
                    <div class="header">
                        <h1>Demande de visite médicale pour un employé</h1>
                        <p>Information pour le manager</p>
                    </div>
                    <div class="content">
                        <h2>Bonjour %s,</h2>
                        <p>L'un de vos employés a reçu une demande de visite médicale.</p>
                        
                        <div class="info-box">
                            <h3>Détails de la demande :</h3>
                            <p><strong>Employé :</strong> %s</p>
                            <p><strong>Type de visite :</strong> %s</p>
                            <p><strong>Motif :</strong> %s</p>
                        </div>
                        
                        <p>Vous pouvez consulter cette demande dans votre espace manager et proposer un autre créneau si nécessaire.</p>
                        <p>Cordialement,<br>
                        <strong>L'équipe OHSE Capital</strong></p>
                    </div>
                    <div class="footer">
                        <p>Cet email a été envoyé automatiquement. Merci de ne pas y répondre.</p>
                        <p>© 2024 OHSE Capital. Tous droits réservés.</p>
                    </div>
                </div>
            </body>
            </html>
            """, managerName, employeeName, visitType, motif);
    }
    
    private String createManagerSlotProposalEmailHtml(String managerName, String employeeName, String visitType, String proposedDate, String proposedTime) {
        return String.format("""
            <!DOCTYPE html>
            <html lang="fr">
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>Nouveau créneau proposé pour un employé - OHSE Capital</title>
                <style>
                    body {
                        font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
                        line-height: 1.6;
                        color: #333;
                        background: linear-gradient(135deg, #f8fafc 0%%, #e2e8f0 100%%);
                        min-height: 100vh;
                        padding: 20px;
                    }
                    .email-container {
                        max-width: 600px;
                        margin: 0 auto;
                        background: #ffffff;
                        border-radius: 20px;
                        overflow: hidden;
                        box-shadow: 0 20px 40px rgba(0, 0, 0, 0.1);
                    }
                    .header {
                        background: linear-gradient(135deg, #8B4513 0%%, #A0522D 100%%);
                        padding: 40px 30px;
                        text-align: center;
                        color: white;
                    }
                    .content {
                        padding: 40px 30px;
                    }
                    .slot-box {
                        background: #fef3c7;
                        border: 2px solid #f59e0b;
                        border-radius: 12px;
                        padding: 20px;
                        margin: 20px 0;
                        color: #92400e;
                    }
                    .footer {
                        background: #f8fafc;
                        padding: 20px 30px;
                        text-align: center;
                        color: #6b7280;
                        font-size: 14px;
                    }
                </style>
            </head>
            <body>
                <div class="email-container">
                    <div class="header">
                        <h1>Nouveau créneau proposé pour un employé</h1>
                        <p>Information pour le manager</p>
                    </div>
                    <div class="content">
                        <h2>Bonjour %s,</h2>
                        <p>Un nouveau créneau a été proposé pour l'un de vos employés.</p>
                        
                        <div class="slot-box">
                            <h3>Détails du créneau proposé :</h3>
                            <p><strong>Employé :</strong> %s</p>
                            <p><strong>Type de visite :</strong> %s</p>
                            <p><strong>Date proposée :</strong> %s</p>
                            <p><strong>Heure proposée :</strong> %s</p>
                        </div>
                        
                        <p>Vous pouvez consulter cette proposition dans votre espace manager et proposer un autre créneau si nécessaire.</p>
                        <p>Cordialement,<br>
                        <strong>L'équipe OHSE Capital</strong></p>
                    </div>
                    <div class="footer">
                        <p>Cet email a été envoyé automatiquement. Merci de ne pas y répondre.</p>
                        <p>© 2024 OHSE Capital. Tous droits réservés.</p>
                    </div>
                </div>
            </body>
            </html>
            """, managerName, employeeName, visitType, proposedDate, proposedTime);
    }
    
    private String createSlotProposalEmailHtml(String employeeName, String visitType, String proposedDate, String proposedTime, String notes) {
        return String.format("""
            <!DOCTYPE html>
            <html lang="fr">
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>Nouveau créneau proposé pour visite médicale - OHSE Capital</title>
                <style>
                    body {
                        font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
                        line-height: 1.6;
                        color: #333;
                        background: linear-gradient(135deg, #f8fafc 0%%, #e2e8f0 100%%);
                        min-height: 100vh;
                        padding: 20px;
                    }
                    .email-container {
                        max-width: 600px;
                        margin: 0 auto;
                        background: #ffffff;
                        border-radius: 20px;
                        overflow: hidden;
                        box-shadow: 0 20px 40px rgba(0, 0, 0, 0.1);
                    }
                    .header {
                        background: linear-gradient(135deg, #8B4513 0%%, #A0522D 100%%);
                        padding: 40px 30px;
                        text-align: center;
                        color: white;
                    }
                    .content {
                        padding: 40px 30px;
                    }
                    .slot-box {
                        background: #fef3c7;
                        border: 2px solid #f59e0b;
                        border-radius: 12px;
                        padding: 20px;
                        margin: 20px 0;
                        color: #92400e;
                    }
                    .notes-box {
                        background: #f0f9ff;
                        border: 2px solid #0ea5e9;
                        border-radius: 12px;
                        padding: 20px;
                        margin: 20px 0;
                        color: #0c4a6e;
                    }
                    .footer {
                        background: #f8fafc;
                        padding: 20px 30px;
                        text-align: center;
                        color: #6b7280;
                        font-size: 14px;
                    }
                </style>
            </head>
            <body>
                <div class="email-container">
                    <div class="header">
                        <h1>Nouveau créneau proposé pour visite médicale</h1>
                        <p>Veuillez accepter ou refuser ce créneau</p>
                    </div>
                    <div class="content">
                        <h2>Bonjour %s,</h2>
                        <p>Un nouveau créneau a été proposé pour votre visite médicale.</p>
                        
                        <div class="slot-box">
                            <h3>Détails du créneau proposé :</h3>
                            <p><strong>Type de visite :</strong> %s</p>
                            <p><strong>Date proposée :</strong> %s</p>
                            <p><strong>Heure proposée :</strong> %s</p>
                        </div>
                        
                        %s
                        
                        <p>Veuillez accepter ou refuser cette proposition dans votre espace personnel.</p>
                        <p>Cordialement,<br>
                        <strong>L'équipe OHSE Capital</strong></p>
                    </div>
                    <div class="footer">
                        <p>Cet email a été envoyé automatiquement. Merci de ne pas y répondre.</p>
                        <p>© 2024 OHSE Capital. Tous droits réservés.</p>
                    </div>
                </div>
            </body>
            </html>
            """, employeeName, visitType, proposedDate, proposedTime, 
                 notes != null && !notes.isEmpty() ? 
                 String.format("""
                     <div class="notes-box">
                         <h3>Consignes :</h3>
                         <p>%s</p>
                     </div>
                     """, notes) : "");
    }

    private String createCustomMedicalStaffNotificationEmailHtml(String staffName, String subject, String message) {
        return String.format("""
            <!DOCTYPE html>
            <html lang="fr">
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>%s - OHSE Capital</title>
                <style>
                    * {
                        margin: 0;
                        padding: 0;
                        box-sizing: border-box;
                    }
                    
                    body {
                        font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
                        line-height: 1.6;
                        color: #333;
                        background: linear-gradient(135deg, #f8fafc 0%%, #e2e8f0 100%%);
                        min-height: 100vh;
                        padding: 20px;
                    }
                    
                    .email-container {
                        max-width: 600px;
                        margin: 0 auto;
                        background: #ffffff;
                        border-radius: 20px;
                        overflow: hidden;
                        box-shadow: 0 20px 40px rgba(0, 0, 0, 0.1);
                    }
                    
                    .header {
                        background: linear-gradient(135deg, #8B4513 0%%, #A0522D 100%%);
                        padding: 40px 30px;
                        text-align: center;
                        color: white;
                    }
                    
                    .content {
                        padding: 40px 30px;
                    }
                    
                    .notification-icon {
                        width: 80px;
                        height: 80px;
                        background: #f59e0b;
                        border-radius: 50%%;
                        display: flex;
                        align-items: center;
                        justify-content: center;
                        margin: 0 auto 20px;
                        font-size: 40px;
                        color: white;
                    }
                    
                    .message-box {
                        background: #f3f4f6;
                        border-radius: 12px;
                        padding: 20px;
                        margin: 20px 0;
                        border-left: 4px solid #8B4513;
                    }
                    
                    .footer {
                        background: #f8fafc;
                        padding: 20px 30px;
                        text-align: center;
                        color: #6b7280;
                        font-size: 14px;
                    }
                </style>
            </head>
            <body>
                <div class="email-container">
                    <div class="header">
                        <h1>%s</h1>
                        <p>Notification du service médical</p>
                    </div>
                    
                    <div class="content">
                        <div class="notification-icon">📋</div>
                        
                        <h2>Bonjour %s,</h2>
                        
                        <div class="message-box">
                            <p>%s</p>
                        </div>
                        
                        <p>Merci de traiter cette demande dans les plus brefs délais.</p>
                        
                        <p>Cordialement,<br>
                        <strong>L'équipe OHSE Capital</strong></p>
                    </div>
                    
                    <div class="footer">
                        <p>Cet email a été envoyé automatiquement. Merci de ne pas y répondre.</p>
                        <p>© 2024 OHSE Capital. Tous droits réservés.</p>
                    </div>
                </div>
            </body>
            </html>
            """, subject, subject, staffName, message);
    }
    
    private String createRepriseRequestNotificationEmailHtml(String employeeName, String repriseCategory, String repriseDetails, String dueDate, String notes) {
        String categoryLabel = switch (repriseCategory) {
                    case "AT_MP" -> "Absence pour AT/MP";
        case "ACCIDENT_MALADIE_HORS_AT_MP" -> "Absence pour accidents/maladie hors AT/MP";
        case "ABSENCES_REPETEES" -> "Absence répétées pour raison de santé";
        case "ACCOUCHEMENT" -> "Absence pour accouchement";
            default -> repriseCategory;
        };
        
        return String.format("""
            <!DOCTYPE html>
            <html lang="fr">
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>Demande de visite médicale de reprise - OHSE Capital</title>
                <style>
                    * {
                        margin: 0;
                        padding: 0;
                        box-sizing: border-box;
                    }
                    
                    body {
                        font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
                        line-height: 1.6;
                        color: #333;
                        background: linear-gradient(135deg, #f8fafc 0%%, #e2e8f0 100%%);
                        min-height: 100vh;
                        padding: 20px;
                    }
                    
                    .email-container {
                        max-width: 600px;
                        margin: 0 auto;
                        background: #ffffff;
                        border-radius: 20px;
                        overflow: hidden;
                        box-shadow: 0 20px 40px rgba(0, 0, 0, 0.1);
                    }
                    
                    .header {
                        background: linear-gradient(135deg, #dc2626 0%%, #b91c1c 100%%);
                        padding: 40px 30px;
                        text-align: center;
                        color: white;
                    }
                    
                    .content {
                        padding: 40px 30px;
                    }
                    
                    .notification-icon {
                        width: 80px;
                        height: 80px;
                        background: #dc2626;
                        border-radius: 50%%;
                        display: flex;
                        align-items: center;
                        justify-content: center;
                        margin: 0 auto 20px;
                        font-size: 40px;
                        color: white;
                    }
                    
                    .info-box {
                        background: #fef2f2;
                        border-radius: 12px;
                        padding: 20px;
                        margin: 20px 0;
                        border-left: 4px solid #dc2626;
                    }
                    
                    .info-item {
                        margin: 10px 0;
                        padding: 10px;
                        background: #ffffff;
                        border-radius: 8px;
                        border: 1px solid #fecaca;
                    }
                    
                    .info-label {
                        font-weight: 600;
                        color: #dc2626;
                        margin-bottom: 5px;
                    }
                    
                    .footer {
                        background: #f8fafc;
                        padding: 20px 30px;
                        text-align: center;
                        color: #6b7280;
                        font-size: 14px;
                    }
                </style>
            </head>
            <body>
                <div class="email-container">
                    <div class="header">
                        <h1>Demande de visite médicale de reprise</h1>
                        <p>OHSE Capital</p>
                    </div>
                    
                    <div class="content">
                        <div class="notification-icon">🏥</div>
                        
                        <h2>Bonjour %s,</h2>
                        
                        <p>Vous avez reçu une demande pour visite médicale de reprise. Le service médical vous contactera prochainement pour proposer un créneau.</p>
                        
                        <div class="info-box">
                            <h3>Détails de la demande :</h3>
                            
                            <div class="info-item">
                                <div class="info-label">Type de reprise :</div>
                                <div>%s</div>
                            </div>
                            
                            %s
                            
                            %s
                            
                            %s
                        </div>
                        
                        <p><strong>Important :</strong> Le service médical vous contactera pour fixer un rendez-vous. Veuillez être disponible pour répondre à leurs propositions.</p>
                        
                        <p>Cordialement,<br>
                        <strong>L'équipe RH - OHSE Capital</strong></p>
                    </div>
                    
                    <div class="footer">
                        <p>Cet email a été envoyé automatiquement. Merci de ne pas y répondre.</p>
                        <p>© 2024 OHSE Capital. Tous droits réservés.</p>
                    </div>
                </div>
            </body>
            </html>
            """, 
            employeeName,
            categoryLabel,
            repriseDetails != null && !repriseDetails.isEmpty() 
                ? String.format("<div class=\"info-item\"><div class=\"info-label\">Détails :</div><div>%s</div></div>", repriseDetails)
                : "",
            dueDate != null && !dueDate.isEmpty()
                ? String.format("<div class=\"info-item\"><div class=\"info-label\">Date limite :</div><div>%s</div></div>", dueDate)
                : "",
            notes != null && !notes.isEmpty()
                ? String.format("<div class=\"info-item\"><div class=\"info-label\">Notes :</div><div>%s</div></div>", notes)
                : ""
        );
    }
    
    private String createEmbaucheRequestNotificationEmailHtml(String employeeName, String dueDate, String notes) {
        return String.format("""
            <!DOCTYPE html>
            <html lang="fr">
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>Demande de visite médicale d'embauche - OHSE Capital</title>
                <style>
                    * {
                        margin: 0;
                        padding: 0;
                        box-sizing: border-box;
                    }
                    
                    body {
                        font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
                        line-height: 1.6;
                        color: #333;
                        background: linear-gradient(135deg, #f8fafc 0%%, #e2e8f0 100%%);
                        min-height: 100vh;
                        padding: 20px;
                    }
                    
                    .email-container {
                        max-width: 600px;
                        margin: 0 auto;
                        background: #ffffff;
                        border-radius: 20px;
                        overflow: hidden;
                        box-shadow: 0 20px 40px rgba(0, 0, 0, 0.1);
                    }
                    
                    .header {
                        background: linear-gradient(135deg, #059669 0%%, #047857 100%%);
                        padding: 40px 30px;
                        text-align: center;
                        color: white;
                    }
                    
                    .content {
                        padding: 40px 30px;
                    }
                    
                    .notification-icon {
                        width: 80px;
                        height: 80px;
                        background: #059669;
                        border-radius: 50%%;
                        display: flex;
                        align-items: center;
                        justify-content: center;
                        margin: 0 auto 20px;
                        font-size: 40px;
                        color: white;
                    }
                    
                    .info-box {
                        background: #f0fdf4;
                        border-radius: 12px;
                        padding: 20px;
                        margin: 20px 0;
                        border-left: 4px solid #059669;
                    }
                    
                    .info-item {
                        margin: 10px 0;
                        padding: 10px;
                        background: #ffffff;
                        border-radius: 8px;
                        border: 1px solid #bbf7d0;
                    }
                    
                    .info-label {
                        font-weight: 600;
                        color: #059669;
                        margin-bottom: 5px;
                    }
                    
                    .footer {
                        background: #f8fafc;
                        padding: 20px 30px;
                        text-align: center;
                        color: #6b7280;
                        font-size: 14px;
                    }
                </style>
            </head>
            <body>
                <div class="email-container">
                    <div class="header">
                        <h1>Demande de visite médicale d'embauche</h1>
                        <p>OHSE Capital</p>
                    </div>
                    
                    <div class="content">
                        <div class="notification-icon">🎯</div>
                        
                        <h2>Bonjour %s,</h2>
                        
                        <p>Vous avez reçu une demande pour visite médicale d'embauche. Le service médical vous contactera prochainement pour proposer un créneau.</p>
                        
                        <div class="info-box">
                            <h3>Détails de la demande :</h3>
                            
                            <div class="info-item">
                                <div class="info-label">Type de visite :</div>
                                <div>Visite médicale d'embauche</div>
                            </div>
                            
                            %s
                            
                            %s
                        </div>
                        
                        <p><strong>Important :</strong> Le service médical vous contactera pour fixer un rendez-vous. Veuillez être disponible pour répondre à leurs propositions.</p>
                        
                        <p>Cordialement,<br>
                        <strong>L'équipe RH - OHSE Capital</strong></p>
                    </div>
                    
                    <div class="footer">
                        <p>Cet email a été envoyé automatiquement. Merci de ne pas y répondre.</p>
                        <p>© 2024 OHSE Capital. Tous droits réservés.</p>
                    </div>
                </div>
            </body>
            </html>
            """, 
            employeeName,
            dueDate != null && !dueDate.isEmpty()
                ? String.format("<div class=\"info-item\"><div class=\"info-label\">Date limite :</div><div>%s</div></div>", dueDate)
                : "",
            notes != null && !notes.isEmpty()
                ? String.format("<div class=\"info-item\"><div class=\"info-label\">Notes :</div><div>%s</div></div>", notes)
                : ""
        );
    }

    public boolean sendEmbaucheRequestNotificationEmail(String toEmail, String employeeName, String dueDate, String notes) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            helper.setSubject("Demande de visite médicale d'embauche - OHSE Capital");
            
            String htmlContent = createEmbaucheRequestNotificationEmailHtml(employeeName, dueDate, notes);
            helper.setText(htmlContent, true);
            
            mailSender.send(message);
            log.info("Embauche request notification email sent successfully to: {}", toEmail);
            return true;
            
        } catch (Exception e) {
            log.error("Failed to send embauche request notification email to: {}", toEmail, e);
            return false;
        }
    }
} 