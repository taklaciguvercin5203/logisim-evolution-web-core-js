package java.lang;
public class ExceptionInInitializerError extends LinkageError {
    private final Throwable exception;
    public ExceptionInInitializerError() { exception = null; }
    public ExceptionInInitializerError(String message) { super(message); exception = null; }
    public ExceptionInInitializerError(Throwable thrown) { exception = thrown; }
    public Throwable getException() { return exception; }
}
