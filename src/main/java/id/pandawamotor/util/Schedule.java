package id.pandawamotor.util;

import id.pandawamotor.dao.SettingsDao;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;

public record Schedule(String days, LocalTime open, LocalTime close) {
    public static final ZoneId ZONE = ZoneId.of("Asia/Jakarta");

    public static Schedule load() throws SQLException {
        SettingsDao s = SettingsDao.current();
        return new Schedule(
                s.get("work_days", "123456"),
                LocalTime.parse(s.get("work_open", "08:00")),
                LocalTime.parse(s.get("work_close", "17:00"))
        );
    }

    public boolean valid(LocalDate d, LocalTime t) {
        return days.contains("" + d.getDayOfWeek().getValue())
                && !t.isBefore(open)
                && t.isBefore(close)
                && LocalDateTime.of(d, t).isAfter(LocalDateTime.now(ZONE));
    }

    public boolean isOpen() {
        var n = LocalDateTime.now(ZONE);
        return days.contains("" + n.getDayOfWeek().getValue())
                && !n.toLocalTime().isBefore(open)
                && n.toLocalTime().isBefore(close);
    }
}
