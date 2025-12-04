package demo.avoris.model;

import java.util.List;

public record HotelData(
            String hotelId,
            String checkIn,
            String checkOut,
            List<Integer> ages
) {}
