package request;

import context.ContextKey;
import context.KeyType;
import context.SiteContext;

import java.lang.reflect.InvocationTargetException;
import java.util.*;

public class RequestConfig {

    String url;

    String[] headers = {};

    RequestMethod method = RequestMethod.Post;

    BodyType bodytype = BodyType.Text;

    Class<? extends RequestAgent> agentImpl = RequestAgentJsoupImpl.class; //默认实现先用Jsoup的Impl，也许后面会换成HttpClinet的Impl

    byte[] body;

    List<ContextKey> keys = new ArrayList<>();

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String[] getHeaders() {
        return headers.clone();
    }

    public void setHeaders(String... headers) {
        this.headers = headers;
    }

    public RequestMethod getMethod() {
        return method;
    }

    public void setMethod(RequestMethod method) {
        this.method = method;
    }

    public BodyType getBodytype() {
        return bodytype;
    }

    public void setBodytype(BodyType bodytype) {
        this.bodytype = bodytype;
    }

    public byte[] getBody() {
        return body;
    }

    public void setBody(byte[] body) {
        this.body = body;
    }

    public Class<? extends RequestAgent> getAgentImpl() {
        return agentImpl;
    }

    public void setAgentImpl(Class<? extends RequestAgent> agentImpl) {
        this.agentImpl = agentImpl;
    }

    /**
     * 获取一个或多个RequestAgent
     * context ,此次的上下文
     * 关于多重列表循环的处理，分为两种：行模式和交叉模式
     * 比如有两个参数a，b。对应的值分别为a1，a2和b1，b2
     * 那么行模式对应的值对有{a,b}={a1,b1},{a2,b2}
     * 对应交叉模式有{a,b}={a1,b1},{a1,b2}，{a2,b1}，{a2,b2}
     * 默认模式为行模式
     * cyclekey，在上下文的key中，可以使用该key进行循环获取RequestAgent
     */
    public List<RequestAgent> buildAgents(SiteContext context) throws NoSuchMethodException, InvocationTargetException, InstantiationException, IllegalAccessException {

        int minlistkeysize = Integer.MAX_VALUE;
        Map<String, List<String>> listMap = new HashMap<>();
        String agent_url = getUrl();
        String[] agent_headers = Arrays.copyOf(getHeaders(), getHeaders().length);//getHeaders().clone();
        String body = new String(getBody()==null?new byte[0]:getBody());//注意，虽然进行了String化，但是不一定进行处理，看情况而定，如果bodytype=Text才进行处理

        for (ContextKey key : keys(KeyType.GET)) {
            agent_url = getUrl().replace("{:" + key.getName() + "}", context.getString(key.getName()));
            for (int i = 0; i < agent_headers.length; i++) {
                agent_headers[i] = agent_headers[i].replace("{:" + key.getName() + "}", context.getString(key.getName()));
            }
            if (bodytype == BodyType.Text) {
                body = body.replace("{:" + key.getName() + "}", context.getString(key.getName()));
            }
        }

        //关于pop，再考虑下是否需要实现
        /*
        注意：当没有list元素时，也应该有一条Agent返回，而不是空，所以要一个判断
         */
        List<RequestAgent> agents = new ArrayList<>();

        if(keys(KeyType.LIST).isEmpty()){
            RequestAgent agent = getAgentImpl().getConstructor().newInstance();
            agent.setUrl(agent_url);
            agent.setHeaders(agent_headers);
            agent.setBody(getBody(), getBodytype());
            agent.setMethod(getMethod());
            agents.add(agent);
            return agents;
        }

        for (ContextKey cyclekey : keys(KeyType.LIST)) {
            int size = context.getSize(cyclekey.getName());
            minlistkeysize = Math.min(minlistkeysize, size);
            listMap.put(cyclekey.getName(), context.list(cyclekey.getName()));
            //String url=getUrl().replace("{:" + key.getName() + "}", context.get(key));
        }


        for (int i = 0; i < minlistkeysize; i++) {
            //把上面的agent预处理的值进行保存，因为下面会生成多条参数，每一个i就对应一个Agent
            String cycle_url = agent_url;
            String[] cycle_headers = Arrays.copyOf(agent_headers, agent_headers.length);//getHeaders().clone();
            String cycle_body = body;//注意，虽然进行了String化，但是不一定进行处理，看情况而定，如果bodytype=Text才进行处理
            for (ContextKey key : keys(KeyType.LIST)) {
                cycle_url = getUrl().replace("{:" + key.getName() + "}", listMap.get(key.getName()).get(i));
                for (int idx = 0; idx < cycle_headers.length; i++) {
                    cycle_headers[idx] = cycle_headers[idx].replace("{:" + key.getName() + "}", listMap.get(key.getName()).get(i));
                }
                if (bodytype == BodyType.Text) {
                    cycle_body = cycle_body.replace("{:" + key.getName() + "}", listMap.get(key.getName()).get(i));
                }
            }
            RequestAgent agent = getAgentImpl().getConstructor().newInstance();
            agent.setUrl(cycle_url);
            agent.setHeaders(cycle_headers);
            if (bodytype == BodyType.Text) {
                agent.setBody(cycle_body.getBytes(), BodyType.Text);
            } else {
                agent.setBody(getBody(), getBodytype());
            }
            agent.setMethod(getMethod());
            agents.add(agent);
        }

        return agents;
    }


    public void addKey(ContextKey key) {
        keys.add(key);
    }

    public List<ContextKey> keys(KeyType type) {
        return keys.stream().filter(key -> key.getType().equals(type)).toList();
    }


    @Override
    public String toString() {
        return "RequestConfig["
                + "Url=" + getUrl() + "\n"
                + "Method=" + getMethod()
                + "Headers=" + Arrays.toString(getHeaders()) + "\n"
                + "BodyType=" + getBodytype() + "\n"
                + "]";
    }

}
