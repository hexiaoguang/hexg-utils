package anno;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

@Retention(RetentionPolicy.RUNTIME)
public @interface Pair {

    Request request() default @Request;
    Response[] response() default {};

}
