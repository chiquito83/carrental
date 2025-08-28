package car;

import java.util.ArrayList;
import java.util.List;

public class SimpleCarRepository implements CarRepository {

  private List<Car> cars = new ArrayList<>();


  @Override
  public void addCar(Car car) {
    cars.add(car);
  }

  public List<Car> getCars(Car.Type type) {
    return cars.stream()
            .filter(car -> type.equals(car.type()))
            .toList();
  }
}
