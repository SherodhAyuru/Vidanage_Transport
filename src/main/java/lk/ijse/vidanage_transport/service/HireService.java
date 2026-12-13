package lk.ijse.vidanage_transport.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import lk.ijse.vidanage_transport.dao.BookingDAO;
import lk.ijse.vidanage_transport.dao.DriverDAO;
import lk.ijse.vidanage_transport.dao.HireAgreementDAO;
import lk.ijse.vidanage_transport.dao.InvoiceDAO;
import lk.ijse.vidanage_transport.dao.PaymentDAO;
import lk.ijse.vidanage_transport.dao.VehicleCategoryDAO;
import lk.ijse.vidanage_transport.dao.VehicleDAO;
import lk.ijse.vidanage_transport.db.DBConnection;
import lk.ijse.vidanage_transport.model.Booking;
import lk.ijse.vidanage_transport.model.Driver;
import lk.ijse.vidanage_transport.model.HireAgreement;
import lk.ijse.vidanage_transport.model.HireCalculationResult;
import lk.ijse.vidanage_transport.model.Invoice;
import lk.ijse.vidanage_transport.model.Payment;
import lk.ijse.vidanage_transport.model.Vehicle;
import lk.ijse.vidanage_transport.model.VehicleCategory;
import lk.ijse.vidanage_transport.model.tables.HireTbl;
import lk.ijse.vidanage_transport.util.SessionContext;
import lk.ijse.vidanage_transport.util.ValidationUtil;

public class HireService {

    private final HireAgreementDAO hireDAO = new HireAgreementDAO();
    private final BookingDAO bookingDAO = new BookingDAO();
    private final VehicleDAO vehicleDAO = new VehicleDAO();
    private final DriverDAO driverDAO = new DriverDAO();
    private final VehicleCategoryDAO categoryDAO = new VehicleCategoryDAO();
    private final PaymentDAO paymentDAO = new PaymentDAO();
    private final InvoiceDAO invoiceDAO = new InvoiceDAO();

    public static BigDecimal calculateExtraHours(LocalDateTime plannedReturn, LocalDateTime actualReturn) {
        if (plannedReturn == null || actualReturn == null || !actualReturn.isAfter(plannedReturn)) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        long minutesLate = Duration.between(plannedReturn, actualReturn).toMinutes();
        long hoursRoundedUp = (minutesLate + 59) / 60;
        return BigDecimal.valueOf(hoursRoundedUp).setScale(2, RoundingMode.HALF_UP);
    }

    public static HireCalculationResult calculateCharges(
            long billableDays,
            int startMeter,
            int endMeter,
            BigDecimal extraHours,
            BigDecimal dailyRate,
            BigDecimal ratePerKm,
            BigDecimal extraHourRate,
            BigDecimal driverDailyCharge,
            boolean withDriver,
            BigDecimal extraCharges,
            BigDecimal damageCharges,
            BigDecimal discountAmount) {

        if (endMeter < startMeter) {
            throw new IllegalArgumentException("End meter reading cannot be less than Start meter reading.");
        }
        long days = Math.max(1L, billableDays);
        int kmDriven = endMeter - startMeter;

        BigDecimal safeExtraHrs = extraHours == null ? BigDecimal.ZERO : extraHours.max(BigDecimal.ZERO);
        BigDecimal safeExtraChg = extraCharges == null ? BigDecimal.ZERO : extraCharges.max(BigDecimal.ZERO);
        BigDecimal safeDamage = damageCharges == null ? BigDecimal.ZERO : damageCharges.max(BigDecimal.ZERO);
        BigDecimal safeDiscount = discountAmount == null ? BigDecimal.ZERO : discountAmount.max(BigDecimal.ZERO);

        BigDecimal rentalCharge = dailyRate.multiply(BigDecimal.valueOf(days)).setScale(2, RoundingMode.HALF_UP);
        BigDecimal distanceCharge = ratePerKm.multiply(BigDecimal.valueOf(kmDriven)).setScale(2, RoundingMode.HALF_UP);
        BigDecimal driverCharge = (withDriver && driverDailyCharge != null)
                ? driverDailyCharge.multiply(BigDecimal.valueOf(days)).setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        BigDecimal extraHourCharge = extraHourRate.multiply(safeExtraHrs).setScale(2, RoundingMode.HALF_UP);

        BigDecimal grossTotal = rentalCharge
                .add(distanceCharge)
                .add(driverCharge)
                .add(extraHourCharge)
                .add(safeExtraChg)
                .add(safeDamage)
                .setScale(2, RoundingMode.HALF_UP);

        if (safeDiscount.compareTo(grossTotal) > 0) {
            throw new IllegalArgumentException("Discount cannot exceed the gross total amount.");
        }
        BigDecimal netTotal = grossTotal.subtract(safeDiscount).setScale(2, RoundingMode.HALF_UP);

        return new HireCalculationResult(
                days, kmDriven, safeExtraHrs,
                rentalCharge, distanceCharge, driverCharge,
                extraHourCharge, safeExtraChg, safeDamage,
                grossTotal, safeDiscount, netTotal
        );
    }

    public String nextAgreementId() throws SQLException {
        return hireDAO.generateNextId();
    }

    public List<HireTbl> searchAgreements(String keyword) throws SQLException {
        return hireDAO.findAllTableRows(keyword);
    }

    public HireAgreement getAgreementById(String agreementId) throws SQLException {
        return hireDAO.findById(agreementId);
    }

    public HireCalculationResult previewReturnCalculation(
            String agreementId,
            int endMeter,
            LocalDateTime actualReturn,
            BigDecimal extraHoursOverride,
            BigDecimal extraCharges,
            BigDecimal damageCharges,
            BigDecimal discountAmount) throws SQLException {

        HireAgreement h = hireDAO.findById(agreementId);
        if (h == null) {
            throw new IllegalArgumentException("Hire agreement not found.");
        }
        Booking b = bookingDAO.findById(h.getBookingId());
        Vehicle v = vehicleDAO.findById(b.getVehicleId());
        VehicleCategory cat = categoryDAO.findById(v.getCategoryId());
        Driver d = b.getDriverId() != null ? driverDAO.findById(b.getDriverId()) : null;

        long days = BookingService.calculatePlannedDays(b.getPickupDatetime(), b.getReturnDatetime());
        BigDecimal extraHrs = extraHoursOverride != null
                ? extraHoursOverride
                : calculateExtraHours(b.getReturnDatetime(), actualReturn);

        return calculateCharges(
                days, h.getStartMeter(), endMeter, extraHrs,
                cat.getDailyRate(), cat.getRatePerKm(), cat.getExtraHourRate(),
                d != null ? d.getDailyCharge() : BigDecimal.ZERO,
                "WITH_DRIVER".equals(b.getHireType()),
                extraCharges, damageCharges, discountAmount
        );
    }

    public String issueVehicle(String bookingId, LocalDateTime issueDt, int startMeter, String issueCondition)
            throws SQLException {
        if (ValidationUtil.isBlank(bookingId)) {
            throw new IllegalArgumentException("Please select a Confirmed Booking to issue.");
        }
        if (startMeter < 0) {
            throw new IllegalArgumentException("Start meter reading cannot be negative.");
        }
        if (ValidationUtil.isBlank(issueCondition)) {
            throw new IllegalArgumentException("Please record the vehicle's issue condition.");
        }

        Connection conn = null;
        try {
            conn = DBConnection.getInstance().getConnection();
            conn.setAutoCommit(false);

            Booking b = bookingDAO.findById(bookingId);
            if (b == null || !"CONFIRMED".equals(b.getStatus())) {
                throw new IllegalStateException("Only CONFIRMED bookings can be issued.");
            }
            if (hireDAO.findByBookingId(bookingId) != null) {
                throw new IllegalStateException("A hire agreement already exists for booking " + bookingId);
            }

            Vehicle v = vehicleDAO.findById(b.getVehicleId());
            if ("ON_HIRE".equals(v.getStatus()) || "IN_SERVICE".equals(v.getStatus()) || "INACTIVE".equals(v.getStatus())) {
                throw new IllegalStateException("Vehicle " + v.getRegNumber() + " is currently " + v.getStatus());
            }

            String agreementId = hireDAO.generateNextId();
            HireAgreement h = new HireAgreement();
            h.setAgreementId(agreementId);
            h.setBookingId(bookingId);
            h.setUserId(SessionContext.getUserId());
            h.setIssueDatetime(issueDt == null ? LocalDateTime.now() : issueDt);
            h.setStartMeter(startMeter);
            h.setIssueCondition(issueCondition.trim());

            hireDAO.insert(conn, h);
            bookingDAO.updateStatus(conn, bookingId, "ON_HIRE");
            vehicleDAO.updateMeterAndStatus(conn, v.getVehicleId(), startMeter, "ON_HIRE");

            if (b.getDriverId() != null) {
                driverDAO.updateStatus(conn, b.getDriverId(), "ON_TRIP");
            }

            conn.commit();
            return agreementId;
        } catch (SQLException | RuntimeException ex) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ignored) {}
            }
            throw ex;
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); } catch (SQLException ignored) {}
            }
        }
    }

    public String returnVehicleAndGenerateInvoice(
            String agreementId,
            int endMeter,
            LocalDateTime actualReturn,
            String returnCondition,
            BigDecimal extraHours,
            BigDecimal extraCharges,
            BigDecimal damageCharges,
            BigDecimal discountAmount,
            BigDecimal finalPaymentAmount,
            String paymentMethod) throws SQLException {

        if (!SessionContext.isOwner() && discountAmount != null && discountAmount.compareTo(BigDecimal.ZERO) > 0) {
            throw new SecurityException("Only the Owner can apply discounts.");
        }
        if (ValidationUtil.isBlank(returnCondition)) {
            throw new IllegalArgumentException("Please enter return condition notes.");
        }

        Connection conn = null;
        try {
            conn = DBConnection.getInstance().getConnection();
            conn.setAutoCommit(false);

            HireAgreement h = hireDAO.findById(agreementId);
            if (h == null || !"ISSUED".equals(h.getStatus())) {
                throw new IllegalStateException("Only ISSUED hire agreements can be returned.");
            }
            Booking b = bookingDAO.findById(h.getBookingId());
            Vehicle v = vehicleDAO.findById(b.getVehicleId());
            VehicleCategory cat = categoryDAO.findById(v.getCategoryId());
            Driver d = b.getDriverId() != null ? driverDAO.findById(b.getDriverId()) : null;

            long days = BookingService.calculatePlannedDays(b.getPickupDatetime(), b.getReturnDatetime());
            LocalDateTime returnDt = actualReturn == null ? LocalDateTime.now() : actualReturn;
            BigDecimal computedExtraHrs = extraHours != null ? extraHours : calculateExtraHours(b.getReturnDatetime(), returnDt);

            HireCalculationResult calc = calculateCharges(
                    days, h.getStartMeter(), endMeter, computedExtraHrs,
                    cat.getDailyRate(), cat.getRatePerKm(), cat.getExtraHourRate(),
                    d != null ? d.getDailyCharge() : BigDecimal.ZERO,
                    "WITH_DRIVER".equals(b.getHireType()),
                    extraCharges, damageCharges, discountAmount
            );

            h.setEndMeter(endMeter);
            h.setActualReturnDatetime(returnDt);
            h.setReturnCondition(returnCondition.trim());
            h.setExtraHours(calc.getExtraHours());
            h.setExtraCharges(calc.getExtraCharges());
            h.setDamageCharges(calc.getDamageCharges());
            h.setDiscountAmount(calc.getDiscountAmount());
            h.setTotalAmount(calc.getNetTotal());
            hireDAO.updateOnReturn(conn, h);

            bookingDAO.updateStatus(conn, b.getBookingId(), "COMPLETED");
            String nextVehicleStatus = bookingDAO.hasOtherConfirmedBookings(conn, v.getVehicleId(), b.getBookingId())
                    ? "BOOKED" : "AVAILABLE";
            vehicleDAO.updateMeterAndStatus(conn, v.getVehicleId(), endMeter, nextVehicleStatus);

            if (b.getDriverId() != null) {
                driverDAO.updateStatus(conn, b.getDriverId(), "AVAILABLE");
            }

            if (finalPaymentAmount != null && finalPaymentAmount.compareTo(BigDecimal.ZERO) > 0) {
                Payment p = new Payment();
                p.setPaymentId(paymentDAO.generateNextId(conn));
                p.setBookingId(b.getBookingId());
                p.setUserId(SessionContext.getUserId());
                p.setPaymentDate(returnDt);
                p.setAmount(finalPaymentAmount);
                p.setPaymentType("FINAL");
                p.setMethod(ValidationUtil.isBlank(paymentMethod) ? "CASH" : paymentMethod);
                p.setReferenceNote("Final settlement on return (" + agreementId + ")");
                paymentDAO.insert(conn, p);
            }

            BigDecimal totalPaid = paymentDAO.getTotalNetPaidForBooking(conn, b.getBookingId());
            BigDecimal balance = calc.getNetTotal().subtract(totalPaid);

            String invoiceId = invoiceDAO.generateNextId(conn);
            Invoice inv = new Invoice();
            inv.setInvoiceId(invoiceId);
            inv.setAgreementId(agreementId);
            inv.setIssueDate(LocalDateTime.now());
            inv.setRentalCharge(calc.getRentalCharge());
            inv.setDistanceCharge(calc.getDistanceCharge());
            inv.setDriverCharge(calc.getDriverCharge());
            inv.setExtraHourCharge(calc.getExtraHourCharge());
            inv.setExtraCharges(calc.getExtraCharges());
            inv.setDamageCharge(calc.getDamageCharges());
            inv.setDiscountAmount(calc.getDiscountAmount());
            inv.setTotalAmount(calc.getNetTotal());
            inv.setPaidAmount(totalPaid);
            inv.setBalance(balance);
            invoiceDAO.insert(conn, inv);

            conn.commit();
            return invoiceId;
        } catch (SQLException | RuntimeException ex) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ignored) {}
            }
            throw ex;
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); } catch (SQLException ignored) {}
            }
        }
    }

    public String findInvoiceIdForAgreement(String agreementId) throws SQLException {
        HireAgreement h = hireDAO.findById(agreementId);
        if (h == null) {
            return null;
        }
        return invoiceDAO.findInvoiceIdByBookingId(DBConnection.getInstance().getConnection(), h.getBookingId());
    }
}
