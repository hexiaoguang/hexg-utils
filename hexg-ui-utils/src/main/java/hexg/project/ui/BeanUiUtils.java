package hexg.project.ui;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

public class BeanUiUtils {

    static Map<Class, Map<BeanUIMetaData, Field>> beanUiFieldMetaDataCacheMap = new LinkedHashMap<>();

    public static Map<BeanUIMetaData, Field> getBeanOrmFieldMetaDataMap(Class c) {
        if (beanUiFieldMetaDataCacheMap.containsKey(c)) {
            return beanUiFieldMetaDataCacheMap.get(c);
        } else {
            Map<BeanUIMetaData, Field> mp = new HashMap<>();
            for (Field field : c.getDeclaredFields()) {
                BeanUIMetaData uiField = field.getAnnotation(BeanUIMetaData.class);
                if (uiField != null) {
                    mp.put(uiField, field);
                }
            }
            //由于注解类型无法使用comparer，现进行手工排序;
            Map<BeanUIMetaData, Field> newmp = new LinkedHashMap<>();
            mp.keySet().stream().sorted((a, b) -> a.seq() - b.seq())
                    .forEachOrdered(ui -> newmp.put(ui, mp.get(ui)));

            beanUiFieldMetaDataCacheMap.put(c, newmp);
            return newmp;
        }
    }

}
