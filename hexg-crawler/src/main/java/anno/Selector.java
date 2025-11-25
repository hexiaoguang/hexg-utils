package anno;

import response.SelectMode;

import java.lang.annotation.Repeatable;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

@Repeatable(Selectors.class)
@Retention(RetentionPolicy.RUNTIME)
public @interface Selector {

    SelectMode mode() default SelectMode.Selector;

    String path();

    //attr指的是查询到html元素或者xml节点后，取哪个attr的值，如果attr=""，取text节点的值
    String attr() default "";

    //String contextId() default "";

    int siteId() default 0;
}
