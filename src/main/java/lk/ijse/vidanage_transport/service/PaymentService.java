package lk.ijse.vidanage_transport.service;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import lk.ijse.vidanage_transport.dao.BookingDAO;
import lk.ijse.vidanage_transport.dao.HireAgreementDAO;
import lk.ijse.vidanage_transport.dao.InvoiceDAO;
import lk.ijse.vidanage_transport.dao.PaymentDAO;
import lk.ijse.vidanage_transport.db.DBConnection;
import lk.ijse.vidanage_transport.model.Booking;
import lk.ijse.vidanage_transport.model.HireAgreement;
import lk.ijse.vidanage_transport.model.Payment;
import lk.ijse.vidanage_transport.model.tables.InvoiceTbl;
import lk.ijse.vidanage_transport.model.tables.PaymentTbl;
import lk.ijse.vidanage_transport.util.SessionContext;
import lk.ijse.vidanage_transport.util.ValidationUtil;

public class PaymentService {

    private final PaymentDAO paymentDAO = new PaymentDAO();
    private final InvoiceDAO invoiceDAO = new InvoiceDAO();
    private final BookingDAO bookingDAO = new BookingDAO();
    private final HireAgreementDAO hireDAO = new HireAgreementDAO();

    public String nextPaymentId() throws SQLException {
        return paymentDAO.generateNextId();
    }

    public List<PaymentTbl> searchPayments(String keyword) throws SQLException {
        return paymentDAO.findAllTableRows(keyword);
    }

    public List<InvoiceTbl> searchInvoices(String keyword) throws SQLException {
        return invoiceDAO.findAllTableRows(keyword);
    }

    public BigDecimal getTotalPaidForBooking(String bookingId) throws SQLException {
        return paymentDAO.getTotalNetPaidForBooking(DBConnection.getInstance().getConnection(), bookingId);
    }

    public BigDecimal getTargetTotalForBooking(String bookingId) throws SQLException {
        HireAgreement h = hireDAO.findByBookingId(bookingId);
        if (h != null && "RETURNED".equals(h.getStatus())) {
            return h.getTotalAmount();
        }
        Booking b = bookingDAO.findById(bookingId);
        return b != null ? b.getEstimatedTotal() : BigDecimal.ZERO;
    }

    public String recordPayment(String bookingId, String paymentType, String method, BigDecimal amount, String note)
            throws SQLException {
        if (ValidationUtil.isBlank(bookingId)) {
            throw new IllegalArgumentException("Please select a Booking.");
        }
        if (ValidationUtil.isBlank(paymentType) || ValidationUtil.isBlank(method)) {
            throw new IllegalArgumentException("Payment Type and Method are required.");
        }
        if ("REFUND".equalsIgnoreCase(paymentType) && !SessionContext.isOwner()) {
            throw new SecurityException("Only the Owner can process refunds.");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Payment amount must be greater than zero.");
        }

        Connection conn = null;
        try {
            conn = DBConnection.getInstance().getConnection();
            conn.setAutoCommit(false);

            String paymentId = paymentDAO.generateNextId(conn);
            Payment p = new Payment();
            p.setPaymentId(paymentId);
            p.setBookingId(bookingId);
            p.setUserId(SessionContext.getUserId());
            p.setPaymentDate(LocalDateTime.now());
            p.setAmount(amount);
            p.setPaymentType(paymentType);
            p.setMethod(method);
            p.setReferenceNote(ValidationUtil.isBlank(note) ? null : note.trim());

            paymentDAO.insert(conn, p);

            BigDecimal netPaid = paymentDAO.getTotalNetPaidForBooking(conn, bookingId);
            invoiceDAO.syncPaidAndBalanceForBooking(conn, bookingId, netPaid);

            conn.commit();
            return paymentId;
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
}
