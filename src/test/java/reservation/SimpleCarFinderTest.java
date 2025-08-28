package reservation;

import car.Car;
import car.CarTestUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static com.github.npathai.hamcrestopt.OptionalMatchers.isEmpty;
import static com.github.npathai.hamcrestopt.OptionalMatchers.isPresent;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

class SimpleCarFinderTest {

  SimpleCarFinder carFinder;

  @BeforeEach
  void setUp() {
    carFinder = new SimpleCarFinder();
  }

  @Test
  void shouldReturnEmptyWhenNoCars() {
    ZonedDateTime from = LocalDate.of(2025, 1, 1)
            .atStartOfDay(ZoneId.of("Europe/Warsaw"));
    List<Car> cars = List.of();
    List<Reservation> reservations = List.of();


    Optional<Car> result = carFinder.findCar(Car.Type.SEDAN, from, 3, cars, reservations);


    assertThat(result, isEmpty());
  }

  @Test
  void shouldReturnEmptyWhenNoCarsAvailable() {
    ZonedDateTime from = LocalDate.of(2025, 1, 1)
            .atStartOfDay(ZoneId.of("Europe/Warsaw"));
    Car car = CarTestUtil.createCar(
            UUID.fromString("00000000-0000-0000-0000-000000000001"),
            Car.Type.SEDAN,
            "VIN1234567890",
            "ABC123"
    );
    List<Car> cars = List.of(car);

    Reservation.Customer customer = new Reservation.Customer(UUID.fromString("00000000-0000-0000-0000-000000000001"),
            "John",
            "john@test.email");
    Reservation existingReservation = new Reservation(UUID.fromString("00000000-0000-0000-0000-000000000001"),
            customer, car, from, from.plusDays(10));
    List<Reservation> reservations = List.of(existingReservation);


    Optional<Car> result = carFinder.findCar(Car.Type.SEDAN, existingReservation.start().plusDays(1), 2, cars, reservations);


    assertThat(result, isEmpty());
  }

  @Test
  void shouldReturnCarWhenOneCarAvailableAndNoReservations() {
    ZonedDateTime from = ZonedDateTime.now();
    Car car = CarTestUtil.createCar(
            UUID.fromString("00000000-0000-0000-0000-000000000001"),
            Car.Type.SEDAN,
            "VIN1234567890",
            "ABC123"
    );
    List<Car> cars = List.of(car);
    List<Reservation> reservations = List.of();


    Optional<Car> result = carFinder.findCar(Car.Type.SEDAN, from, 3, cars, reservations);


    assertThat(result, isPresent());
    assertThat(result.get(), is(car));
  }

  @Test
  void shouldReturnEmptyWhenCarExistsButDifferentType() {
    ZonedDateTime from = LocalDate.of(2025, 1, 10)
            .atStartOfDay(ZoneId.of("Europe/Warsaw"));

    Car car = CarTestUtil.createCar(
            UUID.fromString("00000000-0000-0000-0000-000000000010"),
            Car.Type.SUV, // Exists but wrong type
            "VIN999",
            "PLATE999"
    );
    List<Car> cars = List.of(car);
    List<Reservation> reservations = List.of();

    Optional<Car> result = carFinder.findCar(Car.Type.SEDAN, from, 3, cars, reservations);

    assertThat(result, isEmpty());
  }

  @Test
  void shouldReturnCarWhenCorrectTypeAvailableAndOtherTypesExist() {
    ZonedDateTime from = LocalDate.of(2025, 1, 10)
            .atStartOfDay(ZoneId.of("Europe/Warsaw"));
    int days = 2;

    Car sedan = CarTestUtil.createCar(
            UUID.fromString("00000000-0000-0000-0000-000000000011"),
            Car.Type.SEDAN,
            "VINSEDAN",
            "SED123"
    );
    Car suv = CarTestUtil.createCar(
            UUID.fromString("00000000-0000-0000-0000-000000000012"),
            Car.Type.SUV,
            "VINSUV",
            "SUV123"
    );

    List<Car> cars = List.of(suv, sedan); // Sedan exists but after SUV
    List<Reservation> reservations = List.of();

    Optional<Car> result = carFinder.findCar(Car.Type.SEDAN, from, days, cars, reservations);

    assertThat(result, isPresent());
    assertThat(result.get(), is(sedan));
  }

  @Test
  void shouldReturnEmptyWhenCorrectTypeCarIsReserved() {
    ZonedDateTime from = LocalDate.of(2025, 1, 10)
            .atStartOfDay(ZoneId.of("Europe/Warsaw"));

    Car sedan = CarTestUtil.createCar(
            UUID.fromString("00000000-0000-0000-0000-000000000013"),
            Car.Type.SEDAN,
            "VINSEDAN2",
            "SED234"
    );
    Car suv = CarTestUtil.createCar(
            UUID.fromString("00000000-0000-0000-0000-000000000014"),
            Car.Type.SUV,
            "VINSUV2",
            "SUV234"
    );

    Reservation.Customer customer = new Reservation.Customer(
            UUID.fromString("00000000-0000-0000-0000-000000000020"),
            "Alice",
            "alice@test.com"
    );
    Reservation reservation = new Reservation(
            UUID.fromString("00000000-0000-0000-0000-000000000021"),
            customer,
            sedan,
            from,
            from.plusDays(5)
    );

    List<Car> cars = List.of(suv, sedan);
    List<Reservation> reservations = List.of(reservation);

    Optional<Car> result = carFinder.findCar(Car.Type.SEDAN, from, 2, cars, reservations);

    assertThat(result, isEmpty());
  }

  @Test
  void shouldReturnCorrectTypeCarWhenOtherTypeCarIsReserved() {
    ZonedDateTime from = LocalDate.of(2025, 1, 10)
            .atStartOfDay(ZoneId.of("Europe/Warsaw"));

    Car sedan = CarTestUtil.createCar(
            UUID.fromString("00000000-0000-0000-0000-000000000015"),
            Car.Type.SEDAN,
            "VINSEDAN3",
            "SED345"
    );
    Car suv = CarTestUtil.createCar(
            UUID.fromString("00000000-0000-0000-0000-000000000016"),
            Car.Type.SUV,
            "VINSUV3",
            "SUV345"
    );

    Reservation.Customer customer = new Reservation.Customer(
            UUID.fromString("00000000-0000-0000-0000-000000000030"),
            "Bob",
            "bob@test.com"
    );
    Reservation reservation = new Reservation(
            UUID.fromString("00000000-0000-0000-0000-000000000031"),
            customer,
            suv, // SUV is reserved, not sedan
            from,
            from.plusDays(3)
    );

    List<Car> cars = List.of(suv, sedan);
    List<Reservation> reservations = List.of(reservation);

    Optional<Car> result = carFinder.findCar(Car.Type.SEDAN, from, 2, cars, reservations);

    assertThat(result, isPresent());
    assertThat(result.get(), is(sedan));
  }

  @Test
  void shouldReturnCarWhenExistingReservationEndsAtStartOfNewOne() {
    ZonedDateTime existingFrom = LocalDate.of(2025, 1, 10)
            .atStartOfDay(ZoneId.of("Europe/Warsaw"));
    ZonedDateTime existingTo = existingFrom.plusDays(3);
    ZonedDateTime newFrom = existingTo; // New reservation starts at the same time previous ends

    Car sedan = CarTestUtil.createCar(
            UUID.fromString("00000000-0000-0000-0000-000000000013"),
            Car.Type.SEDAN,
            "VINSEDAN2",
            "SED234"
    );

    Reservation.Customer customer = new Reservation.Customer(
            UUID.fromString("00000000-0000-0000-0000-000000000020"),
            "Alice",
            "alice@test.com"
    );

    Reservation existingReservation = new Reservation(
            UUID.fromString("00000000-0000-0000-0000-000000000021"),
            customer,
            sedan,
            existingFrom,
            existingTo
    );

    List<Car> cars = List.of(sedan);
    List<Reservation> reservations = List.of(existingReservation);

    Optional<Car> result = carFinder.findCar(Car.Type.SEDAN, newFrom, 2, cars, reservations);

    assertThat(result, isPresent());
    assertThat(result.get(), equalTo(sedan));
  }

}