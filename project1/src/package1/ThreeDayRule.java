package package1;
import java.time.*;

public final class ThreeDayRule implements CancellationPolicy {
    @Override
    public Money penalty(int basePerNight, DateRange stay, LocalDate cancelDate) {
        long daysBefore = java.time.temporal.ChronoUnit.DAYS.between(cancelDate, stay.start);
        if (daysBefore >= 3) return Money.ZERO; //3일 전까지 무료
        return new Money(basePerNight); //이후는 1박 위약금
    }
}