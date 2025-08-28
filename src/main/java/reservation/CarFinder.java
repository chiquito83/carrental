package reservation;

import car.Car;

import java.time.ZonedDateTime;
import java.util.Collection;
import java.util.Optional;

public interface CarFinder {

  Optional<Car> findCar(Car.Type type, ZonedDateTime from, int days,
                        Collection<Car> cars,
                        Collection<Reservation> reservations);
}
