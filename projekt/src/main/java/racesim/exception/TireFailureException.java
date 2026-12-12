package racesim.exception;

public class TireFailureException extends RaceException {
    public TireFailureException() {
        super();
    }

    public TireFailureException(String message) {
        super(message);
    }

    public TireFailureException(String message, Throwable cause) {
        super(message, cause);
    }

    public TireFailureException(Throwable cause) {
        super(cause);
    }
}