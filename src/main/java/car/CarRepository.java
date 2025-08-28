package car;

import java.util.List;

public interface CarRepository {

  void addCar(Car car);

  List<Car> getCars(Car.Type type);
}
