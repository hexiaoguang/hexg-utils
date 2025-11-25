package response;

public enum HandlerType implements ResponseHandler{

    //将返回值拆分成对象或数值包装成列表
    ListHandler{
//        public <T> List<T> getList(String data, String path, String attr, SelectMode mode, Class<T> c, BeanMapper<T> beanMapper){
//
//        }
//
//        public <T> List<T> getList(String path,String attr,SelectMode mode,Class<T> c,BeanMapper<T> beanMapper,ResponseHandler handler){
//
//        }
//
//        public List<String> getIntList(String data,String path,String attr,SelectMode mode){
//
//        }
//
//        public List<Integer> getIntList(byte[] bytes){
//
//        }



    },
    //将返回值拆分成Map
    MapHandler,IntegerHandler,NumberHandler,FileHandler,ImageHandler,BeanHandler{

//        public <T> T get(byte[] bytes,BeanMapper<T> mapper){
//
//        }

    };

    public byte[] handler(byte[] bytes,String... vars){
        return bytes;
    };
}
