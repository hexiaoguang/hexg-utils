package hexg.utils.db.mapper;

import hexg.utils.db.BeanAgent;

import java.lang.reflect.Field;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Level;
import java.util.logging.Logger;

public class BeanIdFactory implements IdFactory {

    private static Map<Class, BeanIdFactory> idGetterMap = new ConcurrentHashMap<>();
    static Logger log = Logger.getLogger(BeanAgent.class.getName());

    private IdFactory getIdGetter(Class c) {
        if (idGetterMap.containsKey(c)) {
            return idGetterMap.get(c);
        }
        BeanIdFactory getter = new BeanIdFactory(c);
        idGetterMap.put(c, getter);
        return getter;
    }

    private BeanIdFactory(Class c) {
        init(c);
    }

    private Id id;
    private Field keyField;
    private AtomicInteger idseq = new AtomicInteger(1);
    private SimpleDateFormat simpleDateFormat;
    String lastPrefix;

    private void init(Class c) {
        for (Field field : c.getDeclaredFields()) {
            log.log(Level.INFO, "Bean[" + c.getSimpleName() + "]中查找Id对应的Filed，当前Field=" + field);

            id = field.getAnnotation(Id.class);
            if (id != null) {
                System.out.println("id on " + field.getName());
                simpleDateFormat = new SimpleDateFormat(id.dateFormat());
                return;
            }
        }
    }

    @Override
    public String getId() {
        return "";
    }

    @Override
    public List<String> getIds(int count) throws IdOverflowException {
        //前缀变更后，重新计算，从0开始计算
        String curTime = simpleDateFormat.format(new Date());


        //由于对于每个类来说，Agent都是单例的，所以lastTurnOverId先上个锁

        synchronized (lastPrefix) {
            if (!lastPrefix.equals(id.prefix() + "-" + curTime)) {
                idseq.set(1);  //序号从1开始
                lastPrefix = id.prefix() + "-" + curTime;
            } else if (idseq.get() > 100000000 - count) {
                throw new IdOverflowException("ID溢出,现在位置为" + idseq.get() + ",需要数量" + count + ";最大仅允许到99999999");
            }
        }
        int start = idseq.getAndAdd(count);
        List<String> list = new ArrayList<>(count);
        String fm = id.prefix() + "-" + curTime + "-" + "%08d" + "-" + id.tailfix();
        for (int i = start; i < start + count; i++) {
            list.add(fm.formatted(i));
        }
        return list;
    }

    public Field getKeyField() {
        return keyField;
    }
}
