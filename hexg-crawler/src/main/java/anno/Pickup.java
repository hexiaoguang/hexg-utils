package anno;

import response.SelectMode;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

@Retention(RetentionPolicy.RUNTIME)
public @interface Pickup {
    String path();
    String key();
    SelectMode mode() default SelectMode.JsonPath;
    //boolean isArray() default false;
}
