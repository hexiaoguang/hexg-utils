package hexg.utils.db.mapper;

/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */


import hexg.utils.db.type.DataBaseType;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * @author hxg
 * 用于描叙Bean对应的数据表
 */
@Retention(RetentionPolicy.RUNTIME)
public @interface TableMapper {
    String table();

    String id() default "";//指明数据库的ID（主键）

    String name() default "";

    DataBaseType[] db() default {}; //数据库支持目标，默认为空，表示不特定数据库，如果有指定数据库，则仅支持指定数据库

}
