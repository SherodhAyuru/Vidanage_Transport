package lk.ijse.vidanage_transport.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lk.ijse.vidanage_transport.model.HireCalculationResult;
import lk.ijse.vidanage_transport.util.PasswordUtil;
import lk.ijse.vidanage_transport.util.ValidationUtil;
import org.junit.jupiter.api.Test;

class ChargeAndOverlapTest {

    @Test
    void detectsOverlappingIntervalsAccurately() {
        LocalDateTime aStart = LocalDateTime.of(2026, 12, 15, 8, 0);
        LocalDateTime aEnd = LocalDateTime.of(2026, 12, 17, 18, 0);

        // Overlapping inside
        assertTrue(BookingService.hasIntervalOverlap(
                aStart, aEnd,
                LocalDateTime.of(2026, 12, 16, 10, 0),
                LocalDateTime.of(2026, 12, 18, 12, 0)
        ));

        // Exact boundary back-to-back handoff should not conflict
        assertFalse(BookingService.hasIntervalOverlap(
                aStart, aEnd,
                LocalDateTime.of(2026, 12, 17, 18, 0),
                LocalDateTime.of(2026, 12, 19, 10, 0)
        ));

        // Completely separate earlier interval
        assertFalse(BookingService.hasIntervalOverlap(
                aStart, aEnd,
                LocalDateTime.of(2026, 12, 10, 9, 0),
                LocalDateTime.of(2026, 12, 12, 18, 0)
        ));
    }

    @Test
    void calculatesHireChargesWithDriverExtraHoursAndDiscount() {
        HireCalculationResult result = HireService.calculateCharges(
                2,                                // 2 days
                48000,                            // start meter
                48250,                            // end meter -> 250 km
                new BigDecimal("2.00"),           // 2 extra hours
                new BigDecimal("7500.00"),        // daily rate
                new BigDecimal("75.00"),          // per km rate
                new BigDecimal("600.00"),         // extra hour rate
                new BigDecimal("3000.00"),        // driver daily charge
                true,                             // with driver
                new BigDecimal("500.00"),         // extra toll/cleaning
                new BigDecimal("1000.00"),        // damage
                new BigDecimal("1500.00")         // discount
        );

        assertEquals(250, result.getDistanceKm());
        assertEquals(new BigDecimal("15000.00"), result.getRentalCharge());
        assertEquals(new BigDecimal("18750.00"), result.getDistanceCharge());
        assertEquals(new BigDecimal("6000.00"), result.getDriverCharge());
        assertEquals(new BigDecimal("1200.00"), result.getExtraHourCharge());
        assertEquals(new BigDecimal("42450.00"), result.getGrossTotal());
        assertEquals(new BigDecimal("40950.00"), result.getNetTotal());
    }

    @Test
    void calculatesSelfDriveWithoutDriverChargeAndRejectsNegativeMeter() {
        HireCalculationResult selfDrive = HireService.calculateCharges(
                3, 10000, 10300, BigDecimal.ZERO,
                new BigDecimal("7500.00"), new BigDecimal("75.00"), new BigDecimal("600.00"),
                new BigDecimal("3000.00"), false, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO
        );
        assertEquals(new BigDecimal("0.00"), selfDrive.getDriverCharge());
        assertEquals(new BigDecimal("45000.00"), selfDrive.getNetTotal());

        assertThrows(IllegalArgumentException.class, () -> HireService.calculateCharges(
                1, 5000, 4900, BigDecimal.ZERO,
                new BigDecimal("7500.00"), new BigDecimal("75.00"), new BigDecimal("600.00"),
                BigDecimal.ZERO, false, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO
        ));
    }

    @Test
    void calculatesExtraHoursOnlyWhenLate() {
        LocalDateTime planned = LocalDateTime.of(2026, 12, 15, 18, 0);
        assertEquals(new BigDecimal("0.00"),
                HireService.calculateExtraHours(planned, LocalDateTime.of(2026, 12, 15, 17, 30)));
        assertEquals(new BigDecimal("2.00"),
                HireService.calculateExtraHours(planned, LocalDateTime.of(2026, 12, 15, 19, 15)));
    }

    @Test
    void hashesAndVerifiesPasswordsSecurely() {
        String hash = PasswordUtil.hash("admin123");
        assertNotEquals("admin123", hash);
        assertEquals(64, hash.length());
        assertTrue(PasswordUtil.verify("admin123", hash));
        assertFalse(PasswordUtil.verify("wrongpass", hash));
    }

    @Test
    void validatesSriLankanInputsAndTimes() {
        assertTrue("0771234567".matches(ValidationUtil.PHONE_REGEX));
        assertFalse("1234567890".matches(ValidationUtil.PHONE_REGEX));
        assertTrue("199422108843".matches(ValidationUtil.NIC_OR_PASSPORT_REGEX));
        assertTrue("942210884V".matches(ValidationUtil.NIC_OR_PASSPORT_REGEX));
        assertTrue("WP CAB-4512".matches(ValidationUtil.VEHICLE_REG_REGEX));
        assertTrue("08:30".matches(ValidationUtil.TIME_HHMM_REGEX));
    }
}
