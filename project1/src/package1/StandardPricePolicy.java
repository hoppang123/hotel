package package1;

import java.time.*;

public final class StandardPricePolicy implements PricePolicy {
    @Override
    public Money nightly(int base, LocalDate day) {
        boolean wknd = (day.getDayOfWeek() == DayOfWeek.FRIDAY ||
                        day.getDayOfWeek() == DayOfWeek.SATURDAY);
        boolean peak = (day.getMonth() == Month.JULY ||
                        day.getMonth() == Month.AUGUST);
        double mul = (wknd ? 1.20 : 1.0) * (peak ? 1.30 : 1.0);
        return new Money(Math.round(base * mul));
    }
}
