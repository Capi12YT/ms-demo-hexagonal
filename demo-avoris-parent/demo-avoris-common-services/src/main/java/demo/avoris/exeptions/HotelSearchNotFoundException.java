package demo.avoris.exeptions;

public class HotelSearchNotFoundException extends RuntimeException {
    public HotelSearchNotFoundException(String message) {
        super(message);
    }
}
