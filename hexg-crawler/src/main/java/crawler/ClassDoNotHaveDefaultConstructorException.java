package crawler;

public class ClassDoNotHaveDefaultConstructorException extends RuntimeException {

    protected ClassDoNotHaveDefaultConstructorException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }

    public ClassDoNotHaveDefaultConstructorException(Throwable cause) {
        super(cause);
    }

    public ClassDoNotHaveDefaultConstructorException(String message) {
        super("用于承载的类必须有默认无参构造器");
    }
}
