package hexg.utils.db.mapper;

/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */


import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * 用于描叙Bean对应的数据字段
 *
 * @author hxg
 * 用于描叙
 */
@Retention(RetentionPolicy.RUNTIME)
public @interface ColumnMapper {

    String column();

    String key() default ""; //关键字段，不建议为“”，但是一旦为空,原则上使用column作为key

    String chsname() default ""; //名称，一般用于中文进行注释，不应该期望其被调用

    boolean isId() default false;

    boolean isLazy() default false; //懒惰，建议处理时非必要不获取该字段对应的数据，一般指文件

    boolean updateAble() default true;

}
