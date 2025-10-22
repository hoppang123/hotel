package package1;

import java.text.NumberFormat;
import java.util.Locale;

public final class Money implements Comparable<Money> {
	private final long won;
	private static final NumberFormat NF = NumberFormat.getInstance(Locale.KOREA);
	public static final Money ZERO = new Money(0);
	
	public Money(long won) {
		this.won=won;
	}
	
	public long asLong() {
		return won;
	}
	
	public Money plus(Money m) {
		return new Money(this.won+m.won);
	}
	
	public Money percent(int p) {
		return new Money(Math.round(this.won*(p/100.0)));
	}
	
	@Override
	public int compareTo(Money o) {
		return Long.compare(this.won, o.won);
	}
	
	@Override
	public String toString() {
		return NF.format(won)+"원";
	}
}