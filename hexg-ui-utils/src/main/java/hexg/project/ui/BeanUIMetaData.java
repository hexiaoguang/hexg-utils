package hexg.project.ui;

/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */


import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * @author hxg
 * 用于显示对应属性的name-textfield对应对
 */
@Retention(RetentionPolicy.RUNTIME)
public @interface BeanUIMetaData {

    String name();

    boolean display() default true;

    boolean editable() default true;   //是否可编辑

    boolean isWeb() default false;   //是否网页数据,用于是否用web框架来显示内容

    int seq() default -1;
}
