 package package1;

import java.time.*;
import java.util.*;

public class Main {
	//입력 프롬프트 통합 함수
	static String ask(Scanner sc, String p) {
        System.out.print(p);
        return sc.nextLine().trim();
    }

	//메뉴 출력
    static void printMenu() {
        System.out.println("\n----------");
        System.out.println("호텔 예약 시스템");
        System.out.println("----------");
        System.out.println("1.전체 객실 조회");
        System.out.println("2.빈 객실 검색(날짜/인원)");
        System.out.println("3.예약 생성");
        System.out.println("4.예약 취소");
        System.out.println("5.예약 목록 조회");
        System.out.println("0.종료");
        System.out.println("----------");
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        Hotel h = new Hotel(new StandardPricePolicy(), new ThreeDayRule());

        while (true) {
            printMenu();
            String m = ask(sc, "메뉴 선택: ");

            try {
                switch (m) {
                    case "1":
                        h.rooms().forEach(System.out::println);
                        break;

                    case "2":
                        LocalDate in = LocalDate.parse(ask(sc, "체크인 날짜 (yyyy-MM-dd): "));
                        LocalDate out = LocalDate.parse(ask(sc, "체크아웃 날짜 (yyyy-MM-dd): "));
                        int ppl = Integer.parseInt(ask(sc, "최소 인원: "));
                        h.search(new DateRange(in, out), ppl, null).forEach(System.out::println);
                        break;

                    case "3":
                        String name = ask(sc, "고객 이름: ");
                        String phone = ask(sc, "연락처: ");
                        LocalDate in2 = LocalDate.parse(ask(sc, "체크인 날짜 (yyyy-MM-dd): "));
                        LocalDate out2 = LocalDate.parse(ask(sc, "체크아웃 날짜 (yyyy-MM-dd): "));
                        int ppl2 = Integer.parseInt(ask(sc, "인원 수: "));
                        h.search(new DateRange(in2, out2), ppl2, null).forEach(System.out::println);
                        int roomNo = Integer.parseInt(ask(sc, "예약할 객실 호수: "));
                        Money price = h.quoteTotal(roomNo, new DateRange(in2, out2));
                        System.out.println("예상 결제 금액: " + price);
                        String confirm = ask(sc, "예약을 확정하시겠습니까? (Y/N): ");
                        if (confirm.equalsIgnoreCase("Y")) {
                            Reservation res = h.book(roomNo, name, phone, new DateRange(in2, out2));
                            System.out.println("예약 완료\n" + h.invoice(res));
                        } else {
                            System.out.println("예약이 취소되었습니다.");
                        }
                        break;

                    case "4":
                        int id = Integer.parseInt(ask(sc, "취소할 예약번호: "));
                        Reservation r = h.cancel(id, LocalDate.now());
                        System.out.println(r == null ? "해당 예약이 없습니다." : "취소 완료: " + r);
                        break;

                    case "5":
                        h.reservations().forEach(System.out::println);
                        break;

                    case "0":
                        System.out.println("프로그램을 종료합니다.");
                        sc.close();
                        return;

                    default:
                        System.out.println("잘못된 입력입니다. 다시 선택해주세요.");
                }
            } catch (Exception e) {
                System.out.println("[오류] " + e.getMessage());
            }
        }
    }
}