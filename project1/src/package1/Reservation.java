package package1;

public final class Reservation {
	public final int id, roomNo; //예약 번호(호텔내 고유), 객실 번호
	public final String name, phone; //예약자명, 연락처
	public final DateRange stay; //숙박 기간[start, end) (반개구간)
	public final ResStatus status; //상태: CONFIRMED / CANCELED
	public final Money charged; //청구 금액(세후 또는 위약금)
	
	public Reservation(int id, int roomNo, String name, String phone, DateRange stay, ResStatus status, Money charged) {
		this.id = id;
		this.roomNo = roomNo;
		this.name = name;
		this.phone = phone;
		this.stay = stay;
		this.status = status;
		this.charged = charged;
	}
	
	//숙박 박수
	public long nights() {
		 return stay.nights(); 
	}

    @Override
    public String toString() {
        return String.format("[%s] #%d 객실:%d %s(%s) %s~%s %d박 | 청구:%s", status, id, roomNo, name, phone, stay.start, stay.end, nights(), charged);
    }
}