package reservation;

import car.Car;
import org.threeten.extra.Interval;

import java.time.ZonedDateTime;
import java.util.Collection;
import java.util.Optional;


public class SimpleCarFinder implements CarFinder{
  @Override
  public Optional<Car> findCar(Car.Type type, ZonedDateTime from, int days, Collection<Car> cars, Collection<Reservation> reservations) {
    ZonedDateTime requestedEnd = from.plusDays(days);

    return cars.stream()
            .filter(car -> type.equals(car.type()))
            .filter(car -> isAvailable(car, from, requestedEnd, reservations))
            .findFirst();
  }

  protected boolean isAvailable(Car car, ZonedDateTime from, ZonedDateTime requestedEnd, Collection<Reservation> reservations) {
    return reservations.stream()
            .filter(res -> res.car().equals(car))
            .noneMatch(res -> overlaps(res.start(), res.finish(), from, requestedEnd));
  }

  protected boolean overlaps(ZonedDateTime resStart, ZonedDateTime resEnd, ZonedDateTime reqStart, ZonedDateTime reqEnd) {
    Interval reservation = Interval.of(resStart.toInstant(), resEnd.toInstant());
    Interval request = Interval.of(reqStart.toInstant(), reqEnd.toInstant());
    return reservation.overlaps(request);
  }

}
