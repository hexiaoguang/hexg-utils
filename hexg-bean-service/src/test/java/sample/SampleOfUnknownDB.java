package sample;

import hexg.utils.db.query.Query;
import hexg.utils.db.type.BeanAgent;
import hexg.utils.db.type.DataBaseType;

import java.sql.Connection;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;

public class SampleOfUnknownDB {

    public static void main(String[] args) {
        DataBaseType dbtype = DataBaseType.Sqlite; //示例使用Sqlite作为例子
        System.out.println("确认输入的数据库类型为:" + dbtype.name() + ";URL地址格式为+" + dbtype.getExampleURL());
        System.out.print("请输入数据库URL（含账号和密码）：");
        String url = "jdbc:sqlite:sample.db";
        try {
            Connection cn = dbtype.getConnection(url, new Properties());
            BeanAgent<SampleBean> agent = BeanAgent.get(SampleBean.class);
            try {
                agent.createTable(cn, dbtype);
                //BeanUtils.createTable(cn, SampleBean.class, dbtype);
            } catch (Exception ex) {
                System.out.println("可能数据表已存在：" + ex);
            }
            SampleBean bean1 = new SampleBean("mark1", "site1");
            //bean1.setRemark("test1".getBytes());
            SampleBean bean2 = new SampleBean("mark2", "site2");
            //bean2.setRemark("test2".getBytes());
            SampleBean bean3 = new SampleBean("mark3", "site3");
            //bean3.setRemark("test3".getBytes());
            SampleBean bean4 = new SampleBean("mark4", "site4");
            //bean4.setRemark("test4".getBytes());
            SampleBean bean5 = new SampleBean("mark5", "site5");
            //bean5.setRemark("test5".getBytes());
            System.out.println();
            System.out.println("---------开始进行BeanAget测试----------");
            System.out.println("BeanAgent进行第O次查询校验，用于后续清库");
            List<SampleBean> beans = agent.select(cn);
            for (SampleBean bean : beans) {
                System.out.println(bean);
            }
            System.out.println("BeanAgent开始从数据库中清除所有的Sample");

            for (SampleBean bean : beans) {
                agent.delete(cn, bean);
            }
            //System.out.println("BeanUtils新的查询方案测试，测试批量获取数据，结合过滤器");
            System.out.println("BeanAgent已在数据库中清除所有的Sample，进行第一次查询校验，结果应该为0");

            System.out.println("BeanAgent批量插入数据库查询数据，共5个");
            int[] ret = agent.insert(cn, bean1, bean2, bean3, bean4, bean5);
            System.out.println("插入记录：" + Arrays.toString(ret));
            System.out.println("BeanAgent进行第二次查询校验，结果应该为5");
            List<SampleBean> beans2 = agent.select(cn);
            for (SampleBean bean : beans2) {
                System.out.println(bean);
            }
            System.out.println("BeanAgent进行第三次查询校验，测试批量获取数据，结合过滤器");
            List<SampleBean> beanqs2 = agent.select(cn, Query.equal("编码", "mark1"));
            for (SampleBean bean : beanqs2) {
                System.out.println(bean);
            }

            System.out.println("BeanAgent进行第四次查询校验，测试批量获取数据，结合过滤器");
            List<SampleBean> beanqs3 = agent.select(cn, Query.or(Query.equal("编码", "mark1"), Query.equal("编码", "mark2")));
            for (SampleBean bean : beanqs3) {
                System.out.println(bean);
            }
            System.out.println("修改测试，将Bean1的编码改为Mark11");
            bean1.setMark("Mark11");
            agent.update(cn, bean1, "编码");
            System.out.println("查询，确认修改是否成功");
            SampleBean sampleBean = agent.get(cn, Long.toString(bean1.getId()));
            System.out.println(sampleBean);
        } catch (Exception e) {
            System.out.println("exception here:" + e.getMessage());
        }
    }
}
