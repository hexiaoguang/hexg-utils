package hexg.utils.servlet.mapper;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * 用于描叙Bean对应的Http参数字段
 *
 * @author hxg
 * 用于描叙
 */
@Retention(RetentionPolicy.RUNTIME)
public @interface ServletParamMapper {

    boolean notNull() default false; //默认情况下，允许一个值为空

    String param();

    String chsname() default "";

    //boolean isfile() default false; //仅用于byte[]字段，用户获取文件
}
