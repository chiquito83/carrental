package reservation;

import car.Car;
import car.CarRepository;
import car.SimpleCarRepository;
import car.CarTestUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.ZonedDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static com.github.npathai.hamcrestopt.OptionalMatchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;


class ReservationSystemTest {

  private CarRepository carRepository;
  private CarFinder carFinder;
  private ReservationSystem reservationSystem;

  @BeforeEach
  void setUp() {
    carRepository = mock(SimpleCarRepository.class);
    carFinder = mock(CarFinder.class);
    reservationSystem = new ReservationSystem(carRepository, carFinder);
  }

  @Test
  void shouldCreateReservationWhenCarAvailable() {
    ZonedDateTime from = ZonedDateTime.of(2025, 1, 10, 0, 0, 0, 0, ZoneId.of("Europe/Warsaw"));
    int days = 3;

    Car car = CarTestUtil.createCar(
            UUID.fromString("00000000-0000-0000-0000-000000000001"),
            Car.Type.SEDAN,
            "VIN123",
            "PLATE123"
    );

    when(carRepository.getCars(Car.Type.SEDAN)).thenReturn(List.of(car));
    when(carFinder.findCar(Car.Type.SEDAN, from, days, List.of(car), List.of()))
            .thenReturn(Optional.of(car));

    Optional<Reservation> reservationOpt = reservationSystem.createReservation(
            "John Doe",
            "john@test.com",
            Car.Type.SEDAN,
            from,
            days
    );

    assertThat(reservationOpt, isPresent());
    Reservation reservation = reservationOpt.get();
    assertThat(reservation.customer().name(), equalTo("John Doe"));
    assertThat(reservation.customer().email(), equalTo("john@test.com"));
    assertThat(reservation.car(), equalTo(car));
    assertThat(reservation.start(), equalTo(from));
    assertThat(reservation.finish(), equalTo(from.plusDays(days)));
  }

  @Test
  void shouldReturnEmptyWhenNoCarAvailable() {
    ZonedDateTime from = ZonedDateTime.of(2025, 1, 10, 0, 0, 0, 0, ZoneId.of("Europe/Warsaw"));
    int days = 3;

    when(carRepository.getCars(Car.Type.SEDAN)).thenReturn(List.of());
    when(carFinder.findCar(Car.Type.SEDAN, from, days, List.of(), List.of()))
            .thenReturn(Optional.empty());

    Optional<Reservation> reservationOpt = reservationSystem.createReservation(
            "John Doe",
            "john@test.com",
            Car.Type.SEDAN,
            from,
            days
    );

    assertThat(reservationOpt, isEmpty());
  }

  @Test
  void shouldReuseExistingCustomerIfAlreadyExists() {
    ZonedDateTime from = ZonedDateTime.of(2025, 1, 10, 0, 0, 0, 0, ZoneId.of("Europe/Warsaw"));
    int days = 2;

    Car car = CarTestUtil.createCar(
            UUID.fromString("00000000-0000-0000-0000-000000000002"),
            Car.Type.SUV,
            "VINSUV",
            "SUV123"
    );

    when(carRepository.getCars(Car.Type.SUV)).thenReturn(List.of(car));
    when(carFinder.findCar(
            eq(Car.Type.SUV),
            org.mockito.ArgumentMatchers.any(ZonedDateTime.class),
            org.mockito.ArgumentMatchers.anyInt(),
            eq(List.of(car)),
            eq(List.of())
    )).thenReturn(Optional.of(car));

    // Create first reservation
    Optional<Reservation> firstReservationOpt = reservationSystem.createReservation(
            "Alice",
            "alice@test.com",
            Car.Type.SUV,
            from,
            days);

    // Create second reservation for same customer
    Optional<Reservation> secondReservationOpt = reservationSystem.createReservation(
            "Alice",
            "alice@test.com",
            Car.Type.SUV,
            from.plusDays(5),
            days
    );

    assertThat(secondReservationOpt, isPresent());
    assertThat(firstReservationOpt, isPresent());
    assertThat(secondReservationOpt.get().customer(), equalTo(firstReservationOpt.get().customer()));
  }

  @Test
  void shouldCreateSeparateCustomersForDifferentEmails() {
    ZonedDateTime from = ZonedDateTime.of(2025, 1, 10, 0, 0, 0, 0, ZoneId.of("Europe/Warsaw"));
    int days = 2;

    Car car = CarTestUtil.createCar(UUID.fromString("00000000-0000-0000-0000-000000000001"),
            Car.Type.VAN, "VINVAN", "VAN123");
    Car car2 = CarTestUtil.createCar(UUID.fromString("00000000-0000-0000-0000-000000000002"),
            Car.Type.VAN, "VINVAN2", "VAN456");

    when(carRepository.getCars(Car.Type.VAN)).thenReturn(List.of(car, car2));
    when(carFinder.findCar(Car.Type.VAN, from, days, List.of(car, car2), List.of()))
            .thenReturn(Optional.of(car));
    Optional<Reservation> r1 = reservationSystem.createReservation("Bob", "bob@test.com", Car.Type.VAN, from, days);

    when(carFinder.findCar(Car.Type.VAN, from.plusDays(1), days, List.of(car, car2), List.of()))
            .thenReturn(Optional.of(car2));
    Optional<Reservation> r2 = reservationSystem.createReservation("Alice", "alice@test.com", Car.Type.VAN, from.plusDays(1), days);

    assertThat(r1, isPresent());
    assertThat(r2, isPresent());
    assertThat(r1.get().customer(), not(equalTo(r2.get().customer())));
  }
}
