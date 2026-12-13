package lk.ijse.vidanage_transport.util;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public final class ValidationUtil {

    public static final String NAME_REGEX = "^[A-Za-z][A-Za-z0-9 .,'&-]{1,99}$";
    public static final String USERNAME_REGEX = "^[A-Za-z0-9_]{3,30}$";
    public static final String NIC_OR_PASSPORT_REGEX = "^([0-9]{9}[vVxX]|[0-9]{12}|[A-Za-z][0-9]{7,9})$";
    public static final String NIC_REGEX = "^([0-9]{9}[vVxX]|[0-9]{12})$";
    public static final String PHONE_REGEX = "^0[0-9]{9}$";
    public static final String EMAIL_REGEX = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
    public static final String VEHICLE_REG_REGEX = "^[A-Z]{2,3}[ -]?[A-Z0-9]{2,4}-\\d{4}$";
    public static final String LICENCE_REGEX = "^[A-Za-z0-9-]{4,25}$";
    public static final String MONEY_REGEX = "^\\d{1,10}(\\.\\d{1,2})?$";
    public static final String INT_REGEX = "^\\d{1,9}$";
    public static final String TIME_HHMM_REGEX = "^([01]\\d|2[0-3]):[0-5]\\d$";

    private ValidationUtil() {
    }

    public static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    public static boolean isValidMoney(String s) {
        return s != null && s.trim().matches(MONEY_REGEX);
    }

    public static boolean isValidInt(String s) {
        return s != null && s.trim().matches(INT_REGEX);
    }

    public static BigDecimal parseMoney(String s) {
        if (isBlank(s)) {
            return BigDecimal.ZERO;
        }
        return new BigDecimal(s.trim());
    }

    public static LocalDateTime combineDateAndTime(LocalDate date, String hhmm) {
        if (date == null) {
            return null;
        }
        String t = (hhmm == null || hhmm.trim().isEmpty()) ? "08:00" : hhmm.trim();
        if (!t.matches(TIME_HHMM_REGEX)) {
            throw new IllegalArgumentException("Time must be in HH:mm format (e.g. 08:30 or 17:00)");
        }
        return LocalDateTime.of(date, LocalTime.parse(t));
    }
}
