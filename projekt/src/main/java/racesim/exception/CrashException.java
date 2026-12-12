package racesim.exception;

public class CrashException extends RaceException {
    public CrashException() {
        super();
    }

    public CrashException(String message) {
        super(message);
    }

    public CrashException(String message, Throwable cause) {
        super(message, cause);
    }

    public CrashException(Throwable cause) {
        super(cause);
    }
}