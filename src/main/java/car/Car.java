package car;

import java.util.UUID;

public record Car(UUID id, Type type, String vin, String numberPlate) {
  public enum Type {
    SEDAN, SUV, VAN
  }
}