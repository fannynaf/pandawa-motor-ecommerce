package id.pandawamotor.util;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class FormatUtil {
    private static final NumberFormat IDR = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"));
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm");
    private FormatUtil() {}
    public static String rupiah(BigDecimal amount) {
        if (amount == null) return "Konfirmasi admin";
        IDR.setMaximumFractionDigits(0);
        return IDR.format(amount);
    }
    public static String dateTime(LocalDateTime value) { return value == null ? "-" : DATE_TIME.format(value); }
}
