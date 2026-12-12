package racesim.exception;

public class MechanicalFailureException extends RaceException {
    public MechanicalFailureException() {
        super();
    }

    public MechanicalFailureException(String message) {
        super(message);
    }

    public MechanicalFailureException(String message, Throwable cause) {
        super(message, cause);
    }

    public MechanicalFailureException(Throwable cause) {
        super(cause);
    }
}