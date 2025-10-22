package package1;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public final class Hotel { //final: 상속 불가 -> 호텔 구조 변경
	private final List<Room>rooms =new ArrayList<>(); //전체 객실 목록
	private final List<Reservation>rs =new ArrayList<>(); //모든 예약 내역 저장
	private int next = 1000; //예약 번호 자동증가용
	private final PricePolicy price; //요금 정책
	private final CancellationPolicy cancel; //취소 정책
	
	//생성자:호텔 생성시 요금 정책, 취소 정책을 주입받음
	//정책을 바꾸면 전체 요금 계산 방식이 달라짐
	
	public Hotel(PricePolicy price, CancellationPolicy cancel) {
		this.price = price;
		this.cancel = cancel;
		//객실 정보 초기화 (고정)
		rooms.add(new Room(101, "Single", 1, 80000));
		rooms.add(new Room(102, "Double", 2, 150000));
        rooms.add(new Room(103, "Triple", 3, 210000));
        rooms.add(new Room(104, "Suite",  4, 260000));
	 }

	//전체 객실 목록을 반환 (읽기 전용)
    public List<Room> rooms() {
        return Collections.unmodifiableList(rooms); //수정 불가한 리스트로 감싸서 외부 보호
    }

    //객실 이용 가능 여부 확인
    //이미 CONFIRMED 예약 중 날짜가 겹치는 것이 하나라도 있으면 false
    public boolean isAvail(int roomNo, DateRange stay) {
        return rs.stream()
                 .filter(x -> x.status == ResStatus.CONFIRMED && x.roomNo == roomNo)
                 .noneMatch(x -> x.stay.overlaps(stay));
    }

    //조건에 맞는 빈 객실 검색
    //stay: 숙박 날짜 범위, minCap: 최소 인원, type: 객실 종류
    public List<Room> search(DateRange stay, int minCap, String type) {
        return rooms.stream()
                    .filter(r -> r.cap >= minCap)
                    .filter(r -> type == null || r.type.equalsIgnoreCase(type))
                    .filter(r -> isAvail(r.no, stay))
                    .sorted(Comparator.comparingInt(r -> r.no))
                    .collect(Collectors.toList());
    }

    //숙박 총 금액(세후) 계산
    public Money quoteTotal(int roomNo, DateRange stay) {
        Room r = rooms.stream()
                      .filter(x -> x.no == roomNo)
                      .findFirst()
                      .orElseThrow(() -> new IllegalArgumentException("객실 없음"));
        return price.totalWithTaxAndService(price.subtotal(stay, r.base));
    }

    //예약 생성
    //IllegalStateException: 중복 예약시
    public Reservation book(int roomNo, String name, String phone, DateRange stay) {
        Room r = rooms.stream()
                      .filter(x -> x.no == roomNo)
                      .findFirst()
                      .orElseThrow(() -> new IllegalArgumentException("객실 없음"));
        if (!isAvail(roomNo, stay)) throw new IllegalStateException("중복 예약");
        //요금 계산
        Money total = price.totalWithTaxAndService(price.subtotal(stay, r.base));
        //새 예약 인스턴스 생성
        Reservation res = new Reservation(next++, roomNo, name, phone, stay, ResStatus.CONFIRMED, total);
        rs.add(res);
        return res;
    }

    //예약 취소 처리
    //예약을 찾아서 위약금 계산 후 상태를 CANCELED로 변경
    public Reservation cancel(int id, LocalDate now) {
        int idx = -1;
        for (int i = 0; i < rs.size(); i++) if (rs.get(i).id == id) idx = i;
        if (idx < 0) return null;

        Reservation cur = rs.get(idx);
        if (cur.status == ResStatus.CANCELED) return cur;

        //위약금 계산
        Room rm = rooms.stream()
                       .filter(x -> x.no == cur.roomNo)
                       .findFirst()
                       .orElseThrow(() -> new IllegalStateException("객실 정보 없음"));
        Money fee = cancel.penalty(rm.base, cur.stay, now);
        
        //새 CANCELED 예약으로 교체
        Reservation canceled = new Reservation(cur.id, cur.roomNo, cur.name, cur.phone,
                                               cur.stay, ResStatus.CANCELED, fee);
        rs.set(idx, canceled);
        return canceled;
    }

    //전체 예약 목록 (읽기 전용)
    public List<Reservation> reservations() {
        return Collections.unmodifiableList(rs);
    }

    //총 매출 계산 (모든 charged 합계)
    public Money revenue() {
        return rs.stream().map(r -> r.charged).reduce(Money.ZERO, Money::plus);
    }

    //인보이스(영수증) 생성
    //세부 정보와 요금 계산 결과를 문자열로 반환
    public String invoice(Reservation r) {
        Room rm = rooms.stream()
                       .filter(x -> x.no == r.roomNo)
                       .findFirst()
                       .orElseThrow(() -> new IllegalStateException("객실 정보 없음"));
        Money sub = price.subtotal(r.stay, rm.base);
        Money taxsvc = sub.percent(15);
        Money total = sub.plus(taxsvc);
        return String.format(
            "-- INVOICE #%d --\n객실:%d(%s) 박수:%d\n소계:%s\n세금/봉사료(15%%):%s\n합계:%s",
            r.id, r.roomNo, rm.type, r.nights(), sub, taxsvc, total
        );
    }
}