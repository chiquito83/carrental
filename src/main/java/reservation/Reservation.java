package reservation;

import car.Car;

import java.time.ZonedDateTime;
import java.util.UUID;

public record Reservation(
        UUID id,
        Customer customer,
        Car car,
        ZonedDateTime start,
        ZonedDateTime finish
) {
  public record Customer(UUID id, String name, String email) {
  }
}
