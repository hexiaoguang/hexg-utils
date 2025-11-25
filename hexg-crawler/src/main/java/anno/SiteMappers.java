package anno;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * 用于SiteMapper实现重复注解用
 * 一般情况下，这个注解是没有用的
 */
@Retention(RetentionPolicy.RUNTIME)
public @interface SiteMappers {
    SiteMapper[] value();

}
