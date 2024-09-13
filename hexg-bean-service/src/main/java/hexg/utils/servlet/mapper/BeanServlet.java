package hexg.utils.servlet.mapper;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

@Retention(RetentionPolicy.RUNTIME)
public @interface BeanServlet {

    String path();

    String name() default "";

    String chsname() default "";

    BeanServletAction[] accept() default {BeanServletAction.Add, BeanServletAction.Del, BeanServletAction.Get, BeanServletAction.List};
}
