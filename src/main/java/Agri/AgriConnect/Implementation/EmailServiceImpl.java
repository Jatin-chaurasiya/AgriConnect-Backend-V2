package Agri.AgriConnect.Implementation;

import Agri.AgriConnect.Entity.Booking;
import Agri.AgriConnect.Service.EmailService;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.util.HtmlUtils;

import java.util.regex.Pattern;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private final JavaMailSender mailSender;

    @Override
    public void sendTestEmail(String to) {
        String body = "<p>Hello from AgriConnect! Email delivery is configured and working.</p>";
        doSendHtml(to, "Test Mail | AgriConnect", wrapHtml("AgriConnect Email Test", body));
    }

    // ================= Registration =================

    @Override
    public void sendFarmerRegistrationEmail(String to, String farmerName) {
        String safeName = esc(farmerName);
        String body = """
                <p>Dear <strong>%s</strong>,</p>
                <p>Welcome to <strong>AgriConnect</strong>! Your Farmer account has been created successfully.</p>
                <ul>
                  <li>Explore Agricultural Services &amp; Book Trusted Providers</li>
                  <li>Get Weather Updates &amp; AI Crop Planner Guidance</li>
                  <li>Browse Government Schemes &amp; Receive Booking Notifications</li>
                </ul>
                <p>We wish you a successful farming journey.</p>
                <p>Regards,<br/>AgriConnect Team</p>
                """.formatted(safeName);
        sendAfterCommit(to, "Welcome to AgriConnect | Farmer Registration Successful",
                wrapHtml("Welcome to AgriConnect", body));
    }

    @Override
    public void sendProviderRegistrationEmail(String to, String providerName) {
        String safeName = esc(providerName);
        String body = """
                <p>Dear <strong>%s</strong>,</p>
                <p>Welcome to <strong>AgriConnect</strong>! Your Service Provider account has been registered and is currently <strong>PENDING</strong> admin verification.</p>
                <p>Once verified by the AgriConnect Admin Team, you will be able to publish agricultural services and accept bookings from farmers.</p>
                <p>Regards,<br/>AgriConnect Team</p>
                """.formatted(safeName);
        sendAfterCommit(to, "Welcome to AgriConnect | Provider Registration Successful",
                wrapHtml("Provider Registration Received", body));
    }

    // ================= Booking =================

    @Override
    public void sendBookingReceivedEmail(Booking booking) {
        String to = booking.getFarmer().getEmail();
        String body = """
                <p>Dear <strong>%s</strong>,</p>
                <p>Your booking request has been received successfully and is currently under review.</p>
                <p><strong>Provider:</strong> %s<br/>
                   <strong>Service:</strong> %s<br/>
                   <strong>Date &amp; Time:</strong> %s at %s</p>
                <p>You will receive another notification once the service provider responds.</p>
                <p>Regards,<br/>AgriConnect Team</p>
                """.formatted(
                esc(booking.getFarmerName()),
                esc(booking.getProvider().getBusinessName()),
                esc(booking.getService().getServiceName()),
                esc(String.valueOf(booking.getBookingDate())),
                esc(String.valueOf(booking.getBookingTime()))
        );
        sendAfterCommit(to, "Booking Request Received | AgriConnect",
                wrapHtml("Booking Request Received", body));
    }

    @Override
    public void sendBookingAcceptedEmail(Booking booking) {
        String to = booking.getFarmer().getEmail();
        String body = """
                <p>Dear <strong>%s</strong>,</p>
                <p>Your service booking has been <strong>ACCEPTED</strong> by the service provider.</p>
                <p><strong>Provider:</strong> %s<br/>
                   <strong>Service:</strong> %s<br/>
                   <strong>Date &amp; Time:</strong> %s at %s</p>
                <p>Please be available at the scheduled date and time.</p>
                <p>Best Regards,<br/>%s via AgriConnect</p>
                """.formatted(
                esc(booking.getFarmerName()),
                esc(booking.getProvider().getBusinessName()),
                esc(booking.getService().getServiceName()),
                esc(String.valueOf(booking.getBookingDate())),
                esc(String.valueOf(booking.getBookingTime())),
                esc(booking.getProvider().getBusinessName())
        );
        sendAfterCommit(to, "Booking Accepted | AgriConnect",
                wrapHtml("Booking Accepted", body));
    }

    @Override
    public void sendBookingRejectedEmail(Booking booking, String reason) {
        String to = booking.getFarmer().getEmail();
        String body = """
                <p>Dear <strong>%s</strong>,</p>
                <p>Unfortunately, your booking for <strong>%s</strong> with <strong>%s</strong> has been <strong>REJECTED</strong>.</p>
                <p><strong>Reason:</strong> %s</p>
                <p>Please visit AgriConnect to book another available slot.</p>
                <p>Regards,<br/>%s via AgriConnect</p>
                """.formatted(
                esc(booking.getFarmerName()),
                esc(booking.getService().getServiceName()),
                esc(booking.getProvider().getBusinessName()),
                esc(reason),
                esc(booking.getProvider().getBusinessName())
        );
        sendAfterCommit(to, "Booking Rejected | AgriConnect",
                wrapHtml("Booking Rejected", body));
    }

    @Override
    public void sendBookingCompletedEmail(Booking booking) {
        String to = booking.getFarmer().getEmail();
        String body = """
                <p>Dear <strong>%s</strong>,</p>
                <p>Your booked service <strong>%s</strong> by <strong>%s</strong> has been marked as <strong>COMPLETED</strong>.</p>
                <p>Thank you for choosing AgriConnect.</p>
                <p>Best Regards,<br/>%s via AgriConnect</p>
                """.formatted(
                esc(booking.getFarmerName()),
                esc(booking.getService().getServiceName()),
                esc(booking.getProvider().getBusinessName()),
                esc(booking.getProvider().getBusinessName())
        );
        sendAfterCommit(to, "Service Completed | AgriConnect",
                wrapHtml("Service Completed", body));
    }

    @Override
    public void sendBookingCancelledByAdminToFarmerEmail(Booking booking, String reason) {
        String to = booking.getFarmer().getEmail();
        String body = """
                <p>Hello <strong>%s</strong>,</p>
                <p>Your booking for "<strong>%s</strong>" has been cancelled by the AgriConnect Admin.</p>
                <p><strong>Cancellation Reason:</strong> %s</p>
                <p>Please visit AgriConnect to explore other available agricultural services.</p>
                <p>Regards,<br/>AgriConnect Team</p>
                """.formatted(
                esc(booking.getFarmerName()),
                esc(booking.getService().getServiceName()),
                esc(reason)
        );
        sendAfterCommit(to, "Your Booking Has Been Cancelled – AgriConnect",
                wrapHtml("Booking Cancelled", body));
    }

    @Override
    public void sendBookingCancelledByAdminToProviderEmail(Booking booking, String reason) {
        String to = booking.getProvider().getProfile().getEmail();
        String body = """
                <p>Hello <strong>%s</strong>,</p>
                <p>The booking for your service "<strong>%s</strong>" has been cancelled by the AgriConnect Admin.</p>
                <p><strong>Farmer:</strong> %s<br/>
                   <strong>Cancellation Reason:</strong> %s</p>
                <p>Please check your dashboard for updated booking information.</p>
                <p>Regards,<br/>AgriConnect Team</p>
                """.formatted(
                esc(booking.getProvider().getBusinessName()),
                esc(booking.getService().getServiceName()),
                esc(booking.getFarmerName()),
                esc(reason)
        );
        sendAfterCommit(to, "Booking Cancellation Notification – AgriConnect",
                wrapHtml("Booking Cancelled by Admin", body));
    }

    // ================= Admin Account & Provider Management =================

    @Override
    public void sendFarmerAccountStatusEmail(String to, String farmerName, boolean active, String reason) {
        if (active) {
            String body = """
                    <p>Hello <strong>%s</strong>,</p>
                    <p>Your AgriConnect Farmer account has been <strong>activated</strong> by the administrator. You can now sign in and use all Farmer services.</p>
                    <p>Regards,<br/>AgriConnect Admin Team</p>
                    """.formatted(esc(farmerName));
            sendAfterCommit(to, "Your Farmer Account Has Been Activated – AgriConnect",
                    wrapHtml("Account Activated", body));
        } else {
            String body = """
                    <p>Hello <strong>%s</strong>,</p>
                    <p>Your AgriConnect Farmer account has been <strong>deactivated</strong> by the administrator.</p>
                    <p><strong>Reason:</strong> %s</p>
                    <p>If you believe this was a mistake, please contact AgriConnect support.</p>
                    <p>Regards,<br/>AgriConnect Admin Team</p>
                    """.formatted(esc(farmerName), esc(reason));
            sendAfterCommit(to, "Your Farmer Account Has Been Deactivated – AgriConnect",
                    wrapHtml("Account Deactivated", body));
        }
    }

    @Override
    public void sendProviderVerifiedEmail(String to, String providerName) {
        String body = """
                <p>Hello <strong>%s</strong>,</p>
                <p>Congratulations! Your Service Provider account has been <strong>VERIFIED</strong> by the AgriConnect Admin.</p>
                <p>You can now add agricultural services and manage farmer booking requests from your dashboard.</p>
                <p>Regards,<br/>AgriConnect Admin Team</p>
                """.formatted(esc(providerName));
        sendAfterCommit(to, "Your Service Provider Account Is Verified – AgriConnect",
                wrapHtml("Provider Account Verified", body));
    }

    @Override
    public void sendProviderRejectedEmail(String to, String providerName, String reason) {
        String body = """
                <p>Hello <strong>%s</strong>,</p>
                <p>Your Service Provider verification request has been <strong>REJECTED</strong> by the AgriConnect Admin.</p>
                <p><strong>Reason:</strong> %s</p>
                <p>Please review the feedback and contact AgriConnect support for further assistance.</p>
                <p>Regards,<br/>AgriConnect Admin Team</p>
                """.formatted(esc(providerName), esc(reason));
        sendAfterCommit(to, "Service Provider Verification Update – AgriConnect",
                wrapHtml("Verification Rejected", body));
    }

    @Override
    public void sendProviderActivatedEmail(String to, String providerName) {
        String body = """
                <p>Hello <strong>%s</strong>,</p>
                <p>Your AgriConnect Service Provider account has been <strong>reactivated</strong> by the administrator.</p>
                <p>You can now sign in and manage your services and bookings.</p>
                <p>Regards,<br/>AgriConnect Admin Team</p>
                """.formatted(esc(providerName));
        sendAfterCommit(to, "Your Service Provider Account Has Been Reactivated – AgriConnect",
                wrapHtml("Provider Account Reactivated", body));
    }

    @Override
    public void sendProviderDeactivatedEmail(String to, String providerName, String reason) {
        String body = """
                <p>Hello <strong>%s</strong>,</p>
                <p>Your AgriConnect Service Provider account has been <strong>deactivated</strong> by the administrator.</p>
                <p><strong>Reason:</strong> %s</p>
                <p>Please contact AgriConnect support if you need clarification.</p>
                <p>Regards,<br/>AgriConnect Admin Team</p>
                """.formatted(esc(providerName), esc(reason));
        sendAfterCommit(to, "Your Service Provider Account Has Been Deactivated – AgriConnect",
                wrapHtml("Provider Account Deactivated", body));
    }

    // ================= Admin Service Management =================

    @Override
    public void sendServiceDisabledEmail(String to, String providerName, String serviceName, String reason) {
        String body = """
                <p>Hello <strong>%s</strong>,</p>
                <p>Your service "<strong>%s</strong>" has been disabled by the AgriConnect Admin.</p>
                <p><strong>Reason:</strong> %s</p>
                <p>Your service is currently unavailable to Farmers.</p>
                <p>Please review the reason and contact the administration if you need further clarification.</p>
                <p>Regards,<br/>AgriConnect Admin Team</p>
                """.formatted(esc(providerName), esc(serviceName), esc(reason));
        sendAfterCommit(to, "Your Service Has Been Disabled – AgriConnect",
                wrapHtml("Service Disabled", body));
    }

    @Override
    public void sendServiceDeletedByAdminEmail(String to, String providerName, String serviceName, String reason) {
        String body = """
                <p>Hello <strong>%s</strong>,</p>
                <p>Your service "<strong>%s</strong>" has been removed by the AgriConnect Admin.</p>
                <p><strong>Reason:</strong> %s</p>
                <p>If you have any questions, please contact the AgriConnect administration team.</p>
                <p>Regards,<br/>AgriConnect Admin Team</p>
                """.formatted(esc(providerName), esc(serviceName), esc(reason));
        sendAfterCommit(to, "Service Removed by AgriConnect Administration",
                wrapHtml("Service Removed", body));
    }

    // ================= Delivery Helpers =================

    private void sendAfterCommit(String to, String subject, String htmlContent) {
        if (!isValidEmail(to)) {
            log.warn("Skipping email send due to invalid/missing recipient email for subject='{}'", subject);
            return;
        }

        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    doSendHtml(to, subject, htmlContent);
                }
            });
        } else {
            doSendHtml(to, subject, htmlContent);
        }
    }

    private void doSendHtml(String to, String subject, String htmlContent) {
        if (!isValidEmail(to)) {
            return;
        }
        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
            helper.setTo(to.trim());
            helper.setSubject(subject);
            helper.setText(htmlContent, true);
            mailSender.send(mimeMessage);
        } catch (Exception e) {
            // Never fail or roll back business operations because of SMTP/email issues
            log.error("Email delivery failed: to={}, subject='{}', error={}", to, subject, e.getMessage());
        }
    }

    private boolean isValidEmail(String email) {
        return email != null && !email.isBlank() && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    private String esc(String text) {
        return text == null ? "" : HtmlUtils.htmlEscape(text);
    }

    private String wrapHtml(String heading, String innerHtml) {
        return """
                <div style="font-family: Arial, sans-serif; max-width: 600px; margin: 0 auto; border: 1px solid #dce6d8; border-radius: 8px; overflow: hidden;">
                  <div style="background-color: #2D5016; color: #ffffff; padding: 16px 24px;">
                    <h2 style="margin: 0; font-size: 20px;">%s</h2>
                  </div>
                  <div style="padding: 24px; color: #222222; line-height: 1.6;">
                    %s
                  </div>
                </div>
                """.formatted(esc(heading), innerHtml);
    }
}
