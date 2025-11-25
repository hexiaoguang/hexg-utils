package anno;

import java.lang.annotation.Repeatable;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

@Retention(RetentionPolicy.RUNTIME)
@Repeatable(SiteMappers.class)
public @interface SiteMapper {
    /**
     * 对于类来说，类的名称就是CrawlerConfig的name，所以没有name();
     * @return
     */

    Context context() default @Context;

    boolean useCookie() default false;

    Pair pair() default @Pair;

    Request request() default @Request();

    Response response() default @Response();

    int id() default 0;

    //String[] params() default {};

    //描叙用字段
    String desc() default "";

}
