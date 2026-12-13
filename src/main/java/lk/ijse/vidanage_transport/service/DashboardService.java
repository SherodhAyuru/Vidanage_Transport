package lk.ijse.vidanage_transport.service;

import java.sql.SQLException;
import java.time.YearMonth;
import java.util.Map;
import lk.ijse.vidanage_transport.dao.DashboardDAO;

public class DashboardService {

    private final DashboardDAO dashboardDAO = new DashboardDAO();
    private final MaintenanceAlertService alertService = new MaintenanceAlertService();

    public record DashboardSummary(
            double totalRevenue,
            int activeVehicles,
            int availableVehicles,
            int activeBookings,
            int alertCount,
            String latestBooking,
            String latestPayment,
            String latestHire,
            String latestCustomer,
            Map<YearMonth, Double> monthlyRevenue) {
    }

    public DashboardSummary loadSummary() throws SQLException {
        return new DashboardSummary(
                dashboardDAO.getTotalRevenue(),
                dashboardDAO.getActiveVehiclesCount(),
                dashboardDAO.getAvailableVehiclesCount(),
                dashboardDAO.getActiveBookingsCount(),
                alertService.getActiveAlerts().size(),
                dashboardDAO.getLatestBookingInfo(),
                dashboardDAO.getLatestPaymentInfo(),
                dashboardDAO.getLatestHireInfo(),
                dashboardDAO.getLatestCustomerInfo(),
                dashboardDAO.getMonthlyRevenueLast6Months()
        );
    }
}
