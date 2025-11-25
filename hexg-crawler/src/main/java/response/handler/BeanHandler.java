package response.handler;

import response.ResponseDataType;
import com.fasterxml.jackson.databind.JsonNode;

import crawler.ClassDoNotHaveDefaultConstructorException;
import response.mapper.BeanMapper;
import response.mapper.FieldMapper;
import response.ResponseHandler;
//import response.handler.impl.JacksonJsonHandlerImpl;
//import response.handler.impl.JsoupHandlerImpl;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.util.*;

public interface BeanHandler extends ResponseHandler {
//
    public default BeanHandler getHandlerImpl(ResponseDataType type) {
//        try {
//        switch (type){
//            case Xml : return JacksonJsonHandlerImpl.class.getConstructor().newInstance();
//            case Html: return JsoupHandlerImpl.class.getConstructor().newInstance();
//            case Json: return JacksonJsonHandlerImpl.class.getConstructor().newInstance();
//            case Binary:
//        }
//        } catch (InstantiationException e) {
//            throw new RuntimeException(e);
//        } catch (IllegalAccessException e) {
//            throw new RuntimeException(e);
//        } catch (InvocationTargetException e) {
//            throw new RuntimeException(e);
//        } catch (NoSuchMethodException e) {
//            throw new RuntimeException(e);
//        }
        return null;
    };



//    public default <T> T get(byte[] bytes, BeanMapper<T> beanMapper, SelectMode mode) {
//        Map<String, String> mp = new HashMap<>();
//        switch (mode) {
//            case XmlPath -> {
//                return null;
//            }
//            case XPath -> {
//                /*
//                XPath、JsPath和Selector均是基于Html的实现，默认情况下，HTML的默认处理包是Jsoup
//                 */
//                return null;
//            }
//            case Selector -> {
//                return null;
//            }
//            case JsPath -> {
//                return null;
//            }
//            case JsonPath -> {
//                ObjectMapper om = new ObjectMapper();
//                    try {
//                        JsonNode node = om.readTree(new StringReader(new String(bytes)));
//                        System.out.println("select from node=" + node);
//                        return get(node,beanMapper);
//                    } catch (ClassDoNotHaveDefaultConstructorException | IOException e) {
//                        System.out.println(e.getMessage());
//                    }
//            }
//            default -> {
//            }
//        }
//        return null;
//    }

    /**
     * 内嵌的Jackson的Json处理实现
     * @param node
     * @param beanMapper
     * @return
     */
//    public <T> T get(JsonNode node, BeanMapper<T> beanMapper) {
//        //ObjectMapper om = new ObjectMapper();
//        //Class<T> c = beanMapper.getBeanClass();
//        T obj = setFieldValueFromNode(node, beanMapper);
//        return obj;
//    }
//
//    @Override
//    public byte[] handler(byte[] bytes, String... vars) {
//        return new byte[0];
//    }

    private <T> T setFieldValueFromNode(JsonNode node, BeanMapper<T> beanMapper) {
        try {
            System.out.println("select from node=" + node);
            T obj = (T) beanMapper.getBeanClass().getConstructor().newInstance();
            Collection<String> fields = beanMapper.getFields();
            for (Field f : obj.getClass().getDeclaredFields()) {
                if (fields.contains(f.getName())) {
                    f.setAccessible(true);
                    FieldMapper fmpr = beanMapper.getFieldMapper(f.getName());
                    String path = fmpr.getPath();
                    System.out.println("selector path=" + path + ";field name=" + f.getName());
                    JsonNode node4f = node.at(path);
                    System.out.println("text value=" + node4f.textValue());
                    Class<?> ftype = f.getType();
                    //这里要注意将来要实现类的自动转化，现在先行进行转成String进行测试
                    //注意同时还假定了Field是String
                    try {
                        f.set(obj, node4f.textValue());
                    } catch (IllegalAccessException e) {
                        throw new RuntimeException(e);
                    }
                    //字符串类型的处理
                    if (ftype.isAssignableFrom(String.class)) {
                        if (node4f.isArray()) {
                            throw new RuntimeException("Node为列表，和属性域要求的文本不一致");
                        }
                        if (node4f.isTextual()) {
                            f.set(obj, node4f.textValue());
                        }
                        if (node4f.isNumber()) {
                            f.set(obj, node4f.numberValue().toString());
                        }
                        f.set(obj, node4f.textValue());
                    }
                }
            }

            return obj;
        } catch (NoSuchMethodException | IllegalAccessException | InstantiationException |
                 InvocationTargetException e) {
            throw new ClassDoNotHaveDefaultConstructorException(e);
        }
    }
}
