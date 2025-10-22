package package1;

public final class Room {
    public final int no, cap, base; //객실 번호(고유 식별자처럼 사용), 수용 인원, 1박 기본요금
    public final String type; //객실 종류
    
    public Room(int no, String type, int cap, int base) {
		this.no=no; this.cap=cap; this.base=base; this.type=type; //필요시 유효성 검사 가능: if(cap<=0||base<=0) throw
	}
    
    @Override
    public String toString() {
    	return String.format("호수:%d | 타입:%s | 인원:%d | 1박:%d원",
                no, type, cap, base);
    }
}