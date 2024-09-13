package test;

import java.lang.reflect.Field;

/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

/**
 * @author hxg
 */
public class TestFieldType {
    public static void main(String[] args) {
        ftest test = new ftest();
        for (Field f : test.getClass().getDeclaredFields()) {
            System.out.println("name=" + f.getName() + ";type=" + f.getType().getSimpleName());
        }
//        String sql = BeanUtils.getCreateTableSql(TestBean.class, DataBaseType.MYSQL);
//        System.out.println(sql);
    }

    static class ftest {
        int i = 0;
        long l = 0l;
        float f = 0f;
        double d = 0d;
        boolean b = false;
        short s = 0;
        byte by = 0;
        char ch = 0;
        String str = "11111";
        byte[] bytes = new byte[]{0};
    }
}
