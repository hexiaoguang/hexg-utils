package anno;

import response.ResponseDataType;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**`
 *
 */
@Retention(RetentionPolicy.RUNTIME)
public @interface Response {

    ResponseDataType type() default ResponseDataType.Json;

    String path() default "";

}
