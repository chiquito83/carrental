package reservation;

import car.Car;
import car.CarRepository;

import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class ReservationSystem {

  private List<Reservation> reservations;

  private List<Reservation.Customer> customers;

  private CarRepository carRepository;

  private CarFinder carFinder;

  public ReservationSystem(CarRepository carRepository, CarFinder carFinder) {
    this.carRepository = carRepository;
    this.carFinder = carFinder;
    this.reservations = new ArrayList<>();
    this.customers = new ArrayList<>();
  }

  public Optional<Reservation> createReservation(String customerName, String customerEmail,
                                                 Car.Type carType, ZonedDateTime from, int days) {

    Optional<Car> car = carFinder.findCar(carType, from, days, carRepository.getCars(carType), reservations);

    if (car.isEmpty()) {
      return Optional.empty();
    }

    Reservation.Customer customer = customers.stream()
            .filter(c -> customerEmail.equals(c.email()))
            .filter(c -> customerName.equals(c.name()))
            .findFirst().orElse(createCustomer(customerName, customerEmail));

    return Optional.of(new Reservation(UUID.randomUUID(), customer, car.get(), from, from.plusDays(days)));

  }

  private Reservation.Customer createCustomer(String name, String email) {
    Reservation.Customer c = new Reservation.Customer(UUID.randomUUID(), name, email);
    customers.add(c);
    return c;
  }

}
