// Factory Method creator: subclasses decide whether to make a Car or a Motorcycle.
public abstract class VehicleCreator {

    // Creates a Vehicle object for the given plate number.
    public abstract Vehicle createVehicle(String plate);
}

class CarCreator extends VehicleCreator {
    @Override
    public Vehicle createVehicle(String plate) {
        return new Car(plate);
    }
}

class MotorcycleCreator extends VehicleCreator {
    @Override
    public Vehicle createVehicle(String plate) {
        return new Motorcycle(plate);
    }
}
