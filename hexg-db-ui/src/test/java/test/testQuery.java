package test;

import hexg.utils.db.query.Query;

import java.util.Arrays;

public class testQuery {

    public static void main(String[] args) {
        Query and1 = Query.and(Query.equal("a", "1"), Query.equal("b", "2"), Query.equal("c", "3"));
        Query and2 = Query.and(Query.equal("a", "5"), Query.equal("b", "8"), Query.equal("d", "x"));
        Query or = Query.or(and1, and2);
        //String[] ss=and1.getQuery();
        System.out.println(and1.getQuery());
        System.out.println(Arrays.toString(and1.getKeys()));
        System.out.println(Arrays.toString(and1.getValues()));
        System.out.println("and1 test complete");
        System.out.println(and2.getQuery());
        System.out.println(Arrays.toString(and2.getKeys()));
        System.out.println(Arrays.toString(and2.getValues()));
        System.out.println("and2 test complete");
        System.out.println(or.getQuery());
        System.out.println(Arrays.toString(or.getKeys()));
        System.out.println(Arrays.toString(or.getValues()));
        System.out.println("or test complete");

    }

    public static void testSqlBuildRequest() {

    }
}
