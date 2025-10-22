package package1;

import java.time.LocalDate;

public interface PricePolicy {
	Money nightly(int baseWon, LocalDate day);
	
	default Money subtotal(DateRange stay, int baseWon) {
		Money sum = Money.ZERO;
		for (LocalDate d=stay.start; d.isBefore(stay.end); d=d.plusDays(1))
			sum=sum.plus(nightly(baseWon, d));
		return sum;
	}
	
	default Money totalWithTaxAndService(Money sub) {
		return sub.plus(sub.percent(15));
	}
}