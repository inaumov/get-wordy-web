package get.wordy.users;

public class EmailAlreadyInUseException extends RuntimeException {

    public EmailAlreadyInUseException() {
        super("Email is already in use");
    }

    public EmailAlreadyInUseException(Throwable cause) {
        super("Email is already in use", cause);
    }
}
