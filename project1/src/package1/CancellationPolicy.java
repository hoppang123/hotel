package package1;
import java.time.*;

public interface CancellationPolicy {
    Money penalty(int basePerNight, DateRange stay, LocalDate cancelDate);
}