package racesim.exception;

public class RaceException extends RuntimeException {
    public RaceException() {
        super();
    }

    public RaceException(String message) {
        super(message);
    }

    public RaceException(String message, Throwable cause) {
        super(message, cause);
    }

    public RaceException(Throwable cause) {
        super(cause);
    }
}