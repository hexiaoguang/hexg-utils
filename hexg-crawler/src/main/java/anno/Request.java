package anno;

import request.RequestMethod;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

@Retention(RetentionPolicy.RUNTIME)
public @interface Request {
    /**
     * headers中的head格式为key：value，和http协议一样，如果value不定，则可以使用key：的方式，后续会要求输入value
     *
     * @return
     */

    String url() default "";

    String[] headers() default {};

    RequestMethod method() default RequestMethod.Post;

    String body() default "";
}
