package car;

import java.util.UUID;

public class CarTestUtil {

  private CarTestUtil() {}

  public static Car createCar(UUID id, Car.Type type, String vin, String numberPlate) {
    return new Car(id, type, vin, numberPlate);
  }

}
