package com.quizai.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * Handles all outgoing emails.
 * All methods are @Async — they run in a separate thread and never block the API response.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Value("${app.frontend-url}")
    private String frontendUrl;

    // ── Email Verification ────────────────────────────────────────────────
    @Async
    public void sendVerificationEmail(String toEmail, String name, String token) {
        String link = frontendUrl + "/verify-email?token=" + token;
        String subject = "Verify your QuizAI account";
        String body = buildEmailTemplate(
            "Verify Your Email",
            "Hi " + name + ",",
            "Thank you for registering on QuizAI! Click the button below to verify your email address.",
            link,
            "Verify Email",
            "This link expires in 24 hours."
        );
        sendHtmlEmail(toEmail, subject, body);
    }

    // ── Password Reset ────────────────────────────────────────────────────
    @Async
    public void sendPasswordResetEmail(String toEmail, String name, String token) {
        String link = frontendUrl + "/reset-password?token=" + token;
        String subject = "Reset your QuizAI password";
        String body = buildEmailTemplate(
            "Reset Your Password",
            "Hi " + name + ",",
            "We received a request to reset your password. Click the button below to set a new password.",
            link,
            "Reset Password",
            "This link expires in 1 hour. If you did not request a password reset, you can safely ignore this email."
        );
        sendHtmlEmail(toEmail, subject, body);
    }

    // ── Quiz Result Notification ──────────────────────────────────────────
    @Async
    public void sendQuizResultEmail(String toEmail, String name,
                                     String quizTitle, double score, int rank) {
        String link = frontendUrl + "/dashboard";
        String subject = "Your QuizAI result: " + quizTitle;
        String body = buildEmailTemplate(
            "Quiz Completed!",
            "Well done, " + name + "! 🎉",
            String.format("You scored <strong>%.1f%%</strong> on <em>%s</em> and ranked <strong>#%d</strong>.",
                score, quizTitle, rank),
            link,
            "View Full Result",
            "Keep practising to improve your rank!"
        );
        sendHtmlEmail(toEmail, subject, body);
    }

    // ── Core send method ──────────────────────────────────────────────────
    private void sendHtmlEmail(String to, String subject, String htmlBody) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(fromEmail, "QuizAI");
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlBody, true); // true = HTML
            mailSender.send(message);
            log.info("Email sent to {} with subject: {}", to, subject);
        } catch (MessagingException e) {
            log.error("Failed to send email to {}: {}", to, e.getMessage());
        } catch (Exception e) {
            log.error("Unexpected error sending email: {}", e.getMessage());
        }
    }

    // ── HTML email template ───────────────────────────────────────────────
    private String buildEmailTemplate(String heading, String greeting,
                                       String bodyText, String buttonLink,
                                       String buttonText, String footnote) {
        return """
            <!DOCTYPE html>
            <html>
            <head>
              <meta charset="UTF-8">
              <style>
                body { font-family: 'Segoe UI', Arial, sans-serif; background: #F1F5F9; margin: 0; padding: 20px; }
                .container { max-width: 520px; margin: 0 auto; background: #fff;
                             border-radius: 16px; overflow: hidden; box-shadow: 0 4px 24px rgba(0,0,0,0.08); }
                .header { background: linear-gradient(135deg, #1D4ED8, #7C3AED);
                          padding: 32px; text-align: center; }
                .header h1 { color: #fff; margin: 0; font-size: 28px; font-weight: 800; }
                .header span { color: #A5B4FC; font-size: 14px; }
                .body { padding: 32px; color: #374151; }
                .body h2 { color: #1E293B; font-size: 22px; margin-top: 0; }
                .body p { line-height: 1.7; font-size: 15px; }
                .btn { display: block; width: fit-content; margin: 24px auto;
                       background: linear-gradient(135deg, #1D4ED8, #7C3AED);
                       color: #fff !important; text-decoration: none;
                       padding: 14px 32px; border-radius: 10px; font-weight: 700;
                       font-size: 15px; }
                .footnote { font-size: 12px; color: #94A3B8; text-align: center;
                            padding: 0 32px 24px; }
                .footer { background: #F8FAFC; padding: 16px; text-align: center;
                          font-size: 12px; color: #94A3B8; }
              </style>
            </head>
            <body>
              <div class="container">
                <div class="header">
                  <h1>QuizAI</h1>
                  <span>NEET & JEE Prep Platform</span>
                </div>
                <div class="body">
                  <h2>%s</h2>
                  <p>%s</p>
                  <p>%s</p>
                  <a href="%s" class="btn">%s</a>
                </div>
                <div class="footnote">%s</div>
                <div class="footer">© 2024 QuizAI. All rights reserved.</div>
              </div>
            </body>
            </html>
            """.formatted(heading, greeting, bodyText, buttonLink, buttonText, footnote);
    }
}
