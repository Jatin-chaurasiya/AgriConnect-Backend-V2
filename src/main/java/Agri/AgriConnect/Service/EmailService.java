package Agri.AgriConnect.Service;

import Agri.AgriConnect.Entity.Booking;

public interface EmailService {

    void sendTestEmail(String to);

    // ================= Registration =================
    void sendFarmerRegistrationEmail(String to, String farmerName);

    void sendProviderRegistrationEmail(String to, String providerName);

    // ================= Booking =================
    void sendBookingReceivedEmail(Booking booking);

    void sendBookingAcceptedEmail(Booking booking);

    void sendBookingRejectedEmail(Booking booking, String reason);

    void sendBookingCompletedEmail(Booking booking);

    void sendBookingCancelledByAdminToFarmerEmail(Booking booking, String reason);

    void sendBookingCancelledByAdminToProviderEmail(Booking booking, String reason);

    // ================= Admin Account & Provider Management =================
    void sendFarmerAccountStatusEmail(String to, String farmerName, boolean active, String reason);

    void sendProviderVerifiedEmail(String to, String providerName);

    void sendProviderRejectedEmail(String to, String providerName, String reason);

    void sendProviderActivatedEmail(String to, String providerName);

    void sendProviderDeactivatedEmail(String to, String providerName, String reason);

    // ================= Admin Service Management =================
    void sendServiceDisabledEmail(String to, String providerName, String serviceName, String reason);

    void sendServiceDeletedByAdminEmail(String to, String providerName, String serviceName, String reason);
}
