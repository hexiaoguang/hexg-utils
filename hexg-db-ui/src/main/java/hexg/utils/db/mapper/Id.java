package hexg.utils.db.mapper;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * id标记，会代替ColumnMapper中的isId字段
 * prefix
 */
@Retention(RetentionPolicy.RUNTIME)
public @interface Id {

    //前缀，ID序号的前缀
    String prefix() default "";

    //
    String tailfix() default "";

    String dateFormat() default "YYYYMMMDD"; //默认格式如20241205，仅为年月日
}
