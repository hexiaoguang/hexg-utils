package context;

public enum KeyType {

    /**
     * 注意，以下是用来描叙在SiteContext的键值（key），具体的值是存放在mp里的
     * get，list，push是在Request中会涉及的方法，在RequestAgent中维护,在上下文中仅实现行为
     * set，pop，clear是在Response中会涉及的方法，，在ResponseAgent中维护，在上下文中仅实现行文
     */

    //String[] get; //获取值的可用key，仅仅获取一个值（一般是第一个值）
    //String[] list; //获取值的可用key，获取该key对应的值列表
    //PickupMapper[] push; //存储新的值的key，该key对应一组值，将新值放入列表最外
    //PickupMapper[] set; //存储新的值的key，使用set表示仅存入一个值，如果旧值存在就覆盖
    //String[] clear; //需要清理的key，在执行前进行执行
    //String[] pop; //获取值的可用key，在FIFO原则进行获取（建议与push成对使用），仅仅获取最近存储的值并删除

    GET,LIST,SET,POP,PUSH,CLEAR;
}
