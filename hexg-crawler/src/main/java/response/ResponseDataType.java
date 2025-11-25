package response;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import crawler.ClassDoNotHaveDefaultConstructorException;
import response.mapper.BeanMapper;
import response.mapper.FieldMapper;
import response.mapper.IntMapper;

import java.io.IOException;
import java.io.StringReader;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.util.*;

public enum ResponseDataType {

    Html {

    }, Json {
        public <T> List<T> getBeanList(String json, BeanMapper<T> beanMapper) {
            ObjectMapper om = new ObjectMapper();
            String rpath = beanMapper.getPath();
            List<T> list = new ArrayList<>();
            if (rpath.isBlank()) {
                try {
                    JsonNode root = om.readTree(new StringReader(json));
                    if (root.isArray()) {
                        for (JsonNode node : root) {
                            //T obj = ;
                            list.add(setFieldValueFromNode(root, beanMapper));
                        }
                    } else {
                        System.out.println("select from node=" + root);
                        T obj = setFieldValueFromNode(root, beanMapper);
                        list.add(obj);
                    }

                } catch (ClassDoNotHaveDefaultConstructorException | IOException e) {
                    System.out.println(e.getMessage());
                }
            } else {
                try {
                    JsonNode root = om.readTree(new StringReader(json)).at(rpath);
                    //System.out.println("next=" + iterator.hasNext());
                    for (JsonNode node : root) {
                        //while (iterator.hasNext()) {
                        //    JsonNode node = iterator.next();
                        //T obj = ;
                        list.add(setFieldValueFromNode(node, beanMapper));
                    }
                } catch (ClassDoNotHaveDefaultConstructorException | IOException e) {
                    System.out.println(e.getMessage());
                }
            }

            return list;
        }

        public <T> T getBean(String json, BeanMapper<T> beanMapper) {
            List<T> list = getBeanList(json, beanMapper);
            return list.getFirst();
        }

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

        public List<Integer> getIntList(String json, IntMapper mapper) {
            ObjectMapper om = new ObjectMapper();
            String rpath = mapper.getPath();
            List<Integer> list = new ArrayList<>();
            if (rpath.isBlank()) {
                try {
                    JsonNode node = om.readTree(new StringReader(json));
                    System.out.println("select from node=" + node);
                    int val = node.at(rpath).intValue();
                    list.add(val);
                } catch (ClassDoNotHaveDefaultConstructorException | IOException e) {
                    System.out.println(e.getMessage());
                }
            } else {
                try {
                    Iterator<JsonNode> iterator = om.readTree(new StringReader(json)).at(rpath).elements();
                    System.out.println("next=" + iterator.hasNext());
                    while (iterator.hasNext()) {
                        JsonNode node = iterator.next();
                        int val = node.intValue();
                        list.add(val);
                    }
                } catch (ClassDoNotHaveDefaultConstructorException | IOException e) {
                    System.out.println(e.getMessage());
                }
            }

            return list;
        }

        public int getInt(String json, IntMapper mapper) {
            return getIntList(json, mapper).getFirst();
        }


    }, Xml {

    }, Binary {

    };

    //public abstract ResponseHandler getDefaultImpl();


    //public abstract <T> void pickup(byte[] content, CrawlerConfig<T> crawlerAgent, CrawlerContext context) throws IOException;

    //public abstract <T> List<T> parseToList(byte[] content, CrawlerConfig<T> crawlerAgent, CrawlerContext context) throws IOException;

    //public abstract <U> U parse(Class<U> u, String content);
}
