package hexg.utils.db.mapper.file;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

@Retention(RetentionPolicy.RUNTIME)
public @interface FileData {

    //String name() default "";
    FileAttr attr() ;
}
