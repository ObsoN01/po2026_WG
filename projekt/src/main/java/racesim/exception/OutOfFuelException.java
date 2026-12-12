package racesim.exception;

public class OutOfFuelException extends RaceException {
    public OutOfFuelException() {
        super();
    }

    public OutOfFuelException(String message) {
        super(message);
    }

    public OutOfFuelException(String message, Throwable cause) {
        super(message, cause);
    }

    public OutOfFuelException(Throwable cause) {
        super(cause);
    }
}