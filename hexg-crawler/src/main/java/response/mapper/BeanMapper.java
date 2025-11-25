package response.mapper;

import response.SelectMode;

import java.util.*;

public class BeanMapper<T> {

    Class<T> c;
    Map<String, FieldMapper> fieldMap=new LinkedHashMap<>();
    SelectMode mode=SelectMode.JsonPath;
    String path;

    public BeanMapper(Class<T> c,SelectMode selectMode,String path,List<FieldMapper> fieldMapperList) {
        this.c = c;
        this.mode=selectMode;
        this.path=path;
        for(FieldMapper f:fieldMapperList){
            fieldMap.put(f.fieldName,f);
        }
    }

    public BeanMapper(Class<T> c,String path,FieldMapper... fieldMapperList) {
        this(c,SelectMode.JsonPath,path,Arrays.asList(fieldMapperList));
    }

    public BeanMapper(Class<T> c,String path,List<FieldMapper> fieldMapperList) {
        this(c,SelectMode.JsonPath,path,fieldMapperList);
    }

    public BeanMapper(Class<T> c,SelectMode selectMode,String path,FieldMapper... fieldMapperList) {
        this(c,selectMode,path,Arrays.asList(fieldMapperList));
    }

    public Class<T> getBeanClass() {
        return c;
    }

    public Collection<String> getFields(){
        return Collections.unmodifiableCollection(fieldMap.keySet());
    }

    public FieldMapper getFieldMapper(String fieldName) {
        return fieldMap.get(fieldName);
    }

    public String getPath() {
        return path;
    }
}
