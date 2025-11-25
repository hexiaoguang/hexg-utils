package config;

/**
 * 每一个配置都是一个执行任务
 * 一个任务只有一个上下文
 */
public class Config {

    ContextConfig contextConfig;
    RequestConfigPair[] pairConfig;

    public Config(Class c) {
    }

    public Config(String json) {
    }

    public Config(String config,String type) {
    }

//    /*
//    对于Mapper来说，都是放在具体的类上面来进行处理上面进行
//    所以ResponseMapper只有一个
//    */
//    public Config(ContextMapper contextMapper, RequestMapper requestMapper, ResponseMapper... responseMappers){
//
//    }

    public ContextConfig getContextConfig() {
        return contextConfig;
    }

    public String toXml() {
        return "";
    }

    public String toJson() {
        return "";
    }

}
