package anno;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

@Retention(RetentionPolicy.RUNTIME)
public @interface Context {

    String[] get() default {}; //获取值的可用key，仅仅获取一个值（一般是第一个值）
    String[] list() default {}; //获取值的可用key，获取该key对应的值列表
    Pickup[] push() default {}; //存储新的值的key，该key对应一组值，将新值放入列表最外
    Pickup[] set() default {}; //存储新的值的key，使用set表示仅存入一个值，如果旧值存在就覆盖
    String[] clear() default {}; //需要清理的key，在执行前进行执行
    String[] pop() default {};; //获取值的可用key，在FIFO原则进行获取（建议与push成对使用），仅仅获取最近存储的值并删除
}
