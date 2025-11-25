package response;

import response.handler.BeanHandler;

import java.lang.reflect.InvocationTargetException;

/**
 * ResponeHander 响应处理器，通过对Response的处理，抽取对应的数据
 * 默认实现的Handler：ListHandler，MapHandler
 */
public interface ResponseHandler {

    public default BeanHandler getHandlerImpl(ResponseDataType type) {
//        try {
//            switch (type){
//                case Xml : return JacksonJsonHandlerImpl.class.getConstructor().newInstance();
//                case Html: return JsoupHandlerImpl.class.getConstructor().newInstance();
//                case Json: return JacksonJsonHandlerImpl.class.getConstructor().newInstance();
//                case Binary:
//            }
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

    default public byte[] handler(byte[] bytes,String... vars){
        return bytes;
    }
}
