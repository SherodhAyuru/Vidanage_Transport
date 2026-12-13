package lk.ijse.vidanage_transport.service;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import lk.ijse.vidanage_transport.dao.BookingDAO;
import lk.ijse.vidanage_transport.dao.DriverDAO;
import lk.ijse.vidanage_transport.dao.PaymentDAO;
import lk.ijse.vidanage_transport.dao.UserDAO;
import lk.ijse.vidanage_transport.dao.VehicleCategoryDAO;
import lk.ijse.vidanage_transport.dao.VehicleDAO;
import lk.ijse.vidanage_transport.db.DBConnection;
import lk.ijse.vidanage_transport.model.Booking;
import lk.ijse.vidanage_transport.model.Driver;
import lk.ijse.vidanage_transport.model.Payment;
import lk.ijse.vidanage_transport.model.Vehicle;
import lk.ijse.vidanage_transport.model.VehicleCategory;
import lk.ijse.vidanage_transport.model.tables.BookingTbl;
import lk.ijse.vidanage_transport.util.SessionContext;
import lk.ijse.vidanage_transport.util.ValidationUtil;

public class BookingService {

    private static final DateTimeFormatter DT_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final BookingDAO bookingDAO = new BookingDAO();
    private final VehicleDAO vehicleDAO = new VehicleDAO();
    private final DriverDAO driverDAO = new DriverDAO();
    private final VehicleCategoryDAO categoryDAO = new VehicleCategoryDAO();
    private final PaymentDAO paymentDAO = new PaymentDAO();
    private final UserDAO userDAO = new UserDAO();

    public static boolean hasIntervalOverlap(
            LocalDateTime startA, LocalDateTime endA,
            LocalDateTime startB, LocalDateTime endB) {
        if (startA == null || endA == null || startB == null || endB == null) {
            return false;
        }
        return startA.isBefore(endB) && endA.isAfter(startB);
    }

    public static long calculatePlannedDays(LocalDateTime pickup, LocalDateTime returnDt) {
        long minutes = Duration.between(pickup, returnDt).toMinutes();
        return Math.max(1L, (long) Math.ceil(minutes / (24.0 * 60.0)));
    }

    public static BigDecimal estimateTotal(
            LocalDateTime pickup,
            LocalDateTime returnDt,
            BigDecimal dailyRate,
            BigDecimal driverDailyCharge,
            boolean withDriver) {
        long days = calculatePlannedDays(pickup, returnDt);
        BigDecimal base = dailyRate.multiply(BigDecimal.valueOf(days));
        if (withDriver && driverDailyCharge != null) {
            base = base.add(driverDailyCharge.multiply(BigDecimal.valueOf(days)));
        }
        return base;
    }

    public String nextBookingId() throws SQLException {
        return bookingDAO.generateNextId();
    }

    public List<Vehicle> findAvailableVehicles(LocalDateTime pickup, LocalDateTime returnDt, Integer categoryId, String excludeBookingId)
            throws SQLException {
        validateDateRange(pickup, returnDt);
        return vehicleDAO.findAvailableForRange(pickup, returnDt, categoryId, excludeBookingId);
    }

    public List<Driver> findAvailableDrivers(LocalDateTime pickup, LocalDateTime returnDt, String excludeBookingId)
            throws SQLException {
        validateDateRange(pickup, returnDt);
        return driverDAO.findAvailableForRange(pickup, returnDt, excludeBookingId);
    }

    public List<BookingTbl> searchBookings(String searchType, String keyword) throws SQLException {
        String where = "";
        String param = null;
        if (!ValidationUtil.isBlank(keyword)) {
            String k = keyword.trim();
            if ("By Booking ID".equals(searchType)) {
                where = "WHERE b.booking_id LIKE ?";
                param = "%" + k + "%";
            } else if ("By Vehicle".equals(searchType)) {
                where = "WHERE v.reg_number LIKE ? OR v.make_model LIKE ?";
                param = "%" + k + "%";
            } else if ("By Status".equals(searchType)) {
                where = "WHERE b.status LIKE ?";
                param = "%" + k + "%";
            } else {
                where = "WHERE c.name LIKE ?";
                param = "%" + k + "%";
            }
        }
        List<Booking> items;
        if ("By Vehicle".equals(searchType) && param != null) {
            // Handle two-parameter vehicle search cleanly using single-param fallback
            where = "WHERE CONCAT(v.reg_number, ' ', v.make_model) LIKE ?";
        }
        items = bookingDAO.findAll(where, param);
        List<BookingTbl> rows = new ArrayList<>();
        for (Booking b : items) {
            rows.add(new BookingTbl(
                    b.getBookingId(),
                    b.getCustomerName(),
                    b.getVehicleLabel(),
                    b.getDriverName(),
                    b.getHireType(),
                    b.getPickupDatetime().format(DT_FMT),
                    b.getReturnDatetime().format(DT_FMT),
                    b.getAdvanceAmount().doubleValue(),
                    b.getStatus()
            ));
        }
        return rows;
    }

    public Booking getBookingById(String bookingId) throws SQLException {
        return bookingDAO.findById(bookingId);
    }

    public List<Booking> getConfirmedBookings() throws SQLException {
        return bookingDAO.findAll("WHERE b.status = 'CONFIRMED'", null);
    }

    public List<Booking> getActiveAndCompletedBookings() throws SQLException {
        return bookingDAO.findAll("WHERE b.status <> 'CANCELLED'", null);
    }

    public String createBooking(Booking b, String paymentMethod) throws SQLException {
        validateBooking(b);
        Connection conn = null;
        try {
            conn = DBConnection.getInstance().getConnection();
            conn.setAutoCommit(false);

            Vehicle vehicle = vehicleDAO.findById(b.getVehicleId());
            if (vehicle == null || "INACTIVE".equals(vehicle.getStatus()) || "IN_SERVICE".equals(vehicle.getStatus())) {
                throw new IllegalArgumentException("Selected vehicle is inactive or in service.");
            }
            if (bookingDAO.hasVehicleOverlap(conn, b.getVehicleId(), b.getPickupDatetime(), b.getReturnDatetime(), null)) {
                throw new IllegalStateException("Overlap detected: Selected vehicle is already booked for this time period.");
            }

            BigDecimal driverDaily = BigDecimal.ZERO;
            boolean withDriver = "WITH_DRIVER".equals(b.getHireType());
            if (withDriver) {
                if (b.getDriverId() == null) {
                    throw new IllegalArgumentException("Please select a Driver for With-Driver hire.");
                }
                Driver driver = driverDAO.findById(b.getDriverId());
                if (driver == null || "INACTIVE".equals(driver.getStatus()) || "UNAVAILABLE".equals(driver.getStatus())) {
                    throw new IllegalArgumentException("Selected driver is not available.");
                }
                if (driver.getLicenceExpiry().isBefore(b.getReturnDatetime().toLocalDate())) {
                    throw new IllegalArgumentException("Selected driver's licence expires before the return date.");
                }
                if (bookingDAO.hasDriverOverlap(conn, b.getDriverId(), b.getPickupDatetime(), b.getReturnDatetime(), null)) {
                    throw new IllegalStateException("Overlap detected: Selected driver is already assigned to another trip in this period.");
                }
                driverDaily = driver.getDailyCharge();
            } else {
                b.setDriverId(null);
            }

            VehicleCategory cat = categoryDAO.findById(vehicle.getCategoryId());
            b.setEstimatedTotal(estimateTotal(b.getPickupDatetime(), b.getReturnDatetime(), cat.getDailyRate(), driverDaily, withDriver));
            b.setBookingId(bookingDAO.generateNextId());
            b.setUserId(SessionContext.getUserId());
            b.setStatus("CONFIRMED");

            bookingDAO.insert(conn, b);

            String advancePaymentId = null;
            if (b.getAdvanceAmount() != null && b.getAdvanceAmount().compareTo(BigDecimal.ZERO) > 0) {
                Payment p = new Payment();
                advancePaymentId = paymentDAO.generateNextId(conn);
                p.setPaymentId(advancePaymentId);
                p.setBookingId(b.getBookingId());
                p.setUserId(SessionContext.getUserId());
                p.setPaymentDate(LocalDateTime.now());
                p.setAmount(b.getAdvanceAmount());
                p.setPaymentType("ADVANCE");
                p.setMethod(ValidationUtil.isBlank(paymentMethod) ? "CASH" : paymentMethod);
                p.setReferenceNote("Booking advance payment");
                paymentDAO.insert(conn, p);
            }

            if ("AVAILABLE".equals(vehicle.getStatus())) {
                vehicleDAO.updateStatus(conn, vehicle.getVehicleId(), "BOOKED");
            }

            conn.commit();
            return advancePaymentId;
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

    public void updateBooking(Booking b) throws SQLException {
        validateBooking(b);
        Connection conn = null;
        try {
            conn = DBConnection.getInstance().getConnection();
            conn.setAutoCommit(false);

            Booking existing = bookingDAO.findById(b.getBookingId());
            if (existing == null || !"CONFIRMED".equals(existing.getStatus())) {
                throw new IllegalStateException("Only CONFIRMED bookings can be modified.");
            }
            if (bookingDAO.hasVehicleOverlap(conn, b.getVehicleId(), b.getPickupDatetime(), b.getReturnDatetime(), b.getBookingId())) {
                throw new IllegalStateException("Overlap detected: Selected vehicle is already booked in this date range.");
            }

            boolean withDriver = "WITH_DRIVER".equals(b.getHireType());
            BigDecimal driverDaily = BigDecimal.ZERO;
            if (withDriver) {
                if (b.getDriverId() == null) {
                    throw new IllegalArgumentException("Please select a Driver for With-Driver hire.");
                }
                if (bookingDAO.hasDriverOverlap(conn, b.getDriverId(), b.getPickupDatetime(), b.getReturnDatetime(), b.getBookingId())) {
                    throw new IllegalStateException("Overlap detected: Selected driver has another trip in this date range.");
                }
                driverDaily = driverDAO.findById(b.getDriverId()).getDailyCharge();
            } else {
                b.setDriverId(null);
            }

            Vehicle vehicle = vehicleDAO.findById(b.getVehicleId());
            VehicleCategory cat = categoryDAO.findById(vehicle.getCategoryId());
            b.setEstimatedTotal(estimateTotal(b.getPickupDatetime(), b.getReturnDatetime(), cat.getDailyRate(), driverDaily, withDriver));

            bookingDAO.update(conn, b);
            conn.commit();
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

    public void cancelBooking(String bookingId, String ownerUsername, String ownerPassword) throws SQLException {
        if (!SessionContext.isOwner()) {
            boolean approved = userDAO.verifyOwnerCredentials(
                    ownerUsername == null ? "" : ownerUsername.trim(),
                    ownerPassword == null ? "" : ownerPassword
            );
            if (!approved) {
                throw new SecurityException("Booking cancellation requires valid Owner approval credentials.");
            }
        }

        Connection conn = null;
        try {
            conn = DBConnection.getInstance().getConnection();
            conn.setAutoCommit(false);

            Booking existing = bookingDAO.findById(bookingId);
            if (existing == null || !"CONFIRMED".equals(existing.getStatus())) {
                throw new IllegalStateException("Only CONFIRMED bookings can be cancelled.");
            }
            bookingDAO.updateStatus(conn, bookingId, "CANCELLED");

            Vehicle vehicle = vehicleDAO.findById(existing.getVehicleId());
            if (vehicle != null && "BOOKED".equals(vehicle.getStatus())
                    && !bookingDAO.hasOtherConfirmedBookings(conn, vehicle.getVehicleId(), bookingId)) {
                vehicleDAO.updateStatus(conn, vehicle.getVehicleId(), "AVAILABLE");
            }

            conn.commit();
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

    private void validateDateRange(LocalDateTime pickup, LocalDateTime returnDt) {
        if (pickup == null || returnDt == null) {
            throw new IllegalArgumentException("Pickup and Return dates/times are required.");
        }
        if (!returnDt.isAfter(pickup)) {
            throw new IllegalArgumentException("Return date/time must be after Pickup date/time.");
        }
    }

    private void validateBooking(Booking b) {
        if (b.getCustomerId() <= 0) {
            throw new IllegalArgumentException("Please select a Customer.");
        }
        if (b.getVehicleId() <= 0) {
            throw new IllegalArgumentException("Please select an available Vehicle.");
        }
        validateDateRange(b.getPickupDatetime(), b.getReturnDatetime());
        if (ValidationUtil.isBlank(b.getPickupLocation())) {
            throw new IllegalArgumentException("Pickup location is required.");
        }
        if (b.getAdvanceAmount() != null && b.getAdvanceAmount().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Advance payment cannot be negative.");
        }
    }
}
