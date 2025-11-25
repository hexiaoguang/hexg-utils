package config;

import request.RequestConfig;
import response.ResponseConfig;

/**
 * 请求-响应配置对
 */
public class RequestConfigPair {

    RequestConfig requestConfig;

    ResponseConfig[] responseConfigs;

    public RequestConfigPair(RequestConfig requestConfig, ResponseConfig... responseConfigs) {
        this.requestConfig = requestConfig;
        this.responseConfigs = responseConfigs;
    }



}
