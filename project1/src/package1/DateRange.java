package package1;

import java.time.*;
import java.time.temporal.ChronoUnit;

public final class DateRange {
	public final LocalDate start;
	public final LocalDate end;
	
	public DateRange(LocalDate s, LocalDate e) {
		if (s==null||e==null||!s.isBefore(e))
			throw new IllegalArgumentException("체크인/체크아웃 날짜가 올바르지 않습니다.");
		this.start=s; this.end=e;
	}
	
	 public long nights() {
		 return ChronoUnit.DAYS.between(start, end);
	 }
	 
	 public boolean overlaps(DateRange other) {
		return start.isBefore(other.end)&&end.isAfter(other.start);
	}
}