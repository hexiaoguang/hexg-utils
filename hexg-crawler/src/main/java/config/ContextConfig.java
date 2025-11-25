package config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
//import crawler.CrawlerMapperAgent;
import anno.Context;

import java.io.IOException;
import java.util.Arrays;

public class ContextConfig {

    String[] get;
    String[] list;
    PickupConfig[] push;
    PickupConfig[] set;
    String[] clear;
    String[] pop;

//    public static  ContextConfig load(Class c, int id) {
//        CrawlerMapperAgent agent = CrawlerMapperAgent.load(c, id);
//        return new ContextConfig(agent.getSite().context());
//    }

    public ContextConfig(Context context) {
        get = Arrays.copyOf(context.get(), context.get().length);
        list = Arrays.copyOf(context.list(), context.list().length);
        clear = Arrays.copyOf(context.clear(), context.clear().length);
        pop = Arrays.copyOf(context.pop(), context.pop().length);
        push = new PickupConfig[context.push().length];
        for (int i = 0; i < push.length; i++) {
            push[i] = new PickupConfig(context.push()[i]);
        }
        set = new PickupConfig[context.set().length];
        for (int i = 0; i < set.length; i++) {
            set[i] = new PickupConfig(context.set()[i]);
        }
    }

//    CrawlerConfig crawlerConfig;
//
//    final void setCrawlerConfig(CrawlerConfig crawlerConfig){
//        this.crawlerConfig =crawlerConfig;
//    }
//
//    public CrawlerConfig getCrawlerConfig() {
//        return crawlerConfig;
//    }

    public ContextConfig(String[] get, String[] list, PickupConfig[] push, PickupConfig[] set, String[] clear, String[] pop) {
        this.get = get;
        this.list = list;
        this.push = push;
        this.set = set;
        this.clear = clear;
        this.pop = pop;
    }

    public String toJson() throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        ObjectNode node = mapper.createObjectNode();

            ArrayNode arrayget = node.putArray("get");
            for (String s : get) {
                arrayget.add(s);
            }
        ArrayNode arraylist = node.putArray("list");
        for (String s : list) {
            arraylist.add(s);
        }
        ArrayNode arraypop = node.putArray("pop");
        for (String s : pop) {
            arraypop.add(s);
        }
        ArrayNode arrayclear = node.putArray("clear");
        for (String s : clear) {
            arrayclear.add(s);
        }
        ArrayNode arrayset = node.putArray("set");
        for (PickupConfig s : set) {
            arrayclear.add(mapper.readTree(s.toJson()));
        }
        ArrayNode arraypush = node.putArray("push");
        for (PickupConfig s : push) {
            arraypush.add(mapper.readTree(s.toJson()));
        }
        return node.toString();
    }

    public ContextConfig(String data, String type) {
        switch (type.toLowerCase()) {
            case "json" -> {
            }
            case "xml" -> {
            }
            default -> {
            }
        }
    }

    public String[] gets() {
        return get;
    }

    public String[] lists() {
        return list;
    }

    public PickupConfig[] pushs() {
        return push;
    }

    public PickupConfig[] sets() {
        return set;
    }

    public String[] clears() {
        return clear;
    }

    public String[] pops() {
        return pop;
    }
}
