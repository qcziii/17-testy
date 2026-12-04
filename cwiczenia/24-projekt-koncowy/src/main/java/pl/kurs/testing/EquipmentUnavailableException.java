package pl.kurs.testing;

public class EquipmentUnavailableException extends RuntimeException {

    public EquipmentUnavailableException(String equipment) {
        super("Sprzęt " + equipment + " jest już wypożyczony");
    }
}
