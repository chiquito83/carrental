package car;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

class SimpleCarRepositoryTest {

  private SimpleCarRepository repository;

  private final Car suv = new Car(UUID.fromString("11111111-1111-1111-1111-111111111111"), Car.Type.SUV, "VINSUV", "SUV123");
  private final Car sedan = new Car(UUID.fromString("22222222-2222-2222-2222-222222222222"), Car.Type.SEDAN, "VINSedan", "SED123");
  private final Car van = new Car(UUID.fromString("33333333-3333-3333-3333-333333333333"), Car.Type.VAN, "VINVan", "VAN123");

  @BeforeEach
  void setUp() {
    repository = new SimpleCarRepository();
    repository.addCar(suv);
    repository.addCar(sedan);
    repository.addCar(van);
  }

  @Test
  void shouldReturnAllSUVsWhenTypeIsSUV() {
    List<Car> result = repository.getCars(Car.Type.SUV);

    assertThat(result, contains(suv));
    assertThat(result, not(contains(sedan)));
    assertThat(result, not(contains(van)));
  }

  @Test
  void shouldReturnAllSedansWhenTypeIsSedan() {
    List<Car> result = repository.getCars(Car.Type.SEDAN);

    assertThat(result, contains(sedan));
    assertThat(result, not(contains(suv)));
    assertThat(result, not(contains(van)));
  }

  @Test
  void shouldReturnAllVansWhenTypeIsVan() {
    List<Car> result = repository.getCars(Car.Type.VAN);

    assertThat(result, contains(van));
    assertThat(result, not(contains(suv)));
    assertThat(result, not(contains(sedan)));
  }

  @Test
  void shouldReturnEmptyListWhenNoCarsOfGivenType() {
    repository = new SimpleCarRepository();
    repository.addCar(van);
    List<Car> result = repository.getCars(Car.Type.SUV);

    assertThat(result, is(empty()));
  }
}
