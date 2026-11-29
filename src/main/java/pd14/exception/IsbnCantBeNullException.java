package pd14.exception;

public class IsbnCantBeNullException extends RuntimeException {
    public IsbnCantBeNullException() {
        super("Isbn cant be null");
    }
}
