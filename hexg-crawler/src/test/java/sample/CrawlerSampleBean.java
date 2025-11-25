package sample;

import request.RequestMethod;
import response.ResponseDataType;
import anno.Context;
import anno.Request;
import anno.Response;
import anno.SiteMapper;

@SiteMapper(
        context = @Context(
                list={"last","test"},
                get={"key"}
        ),
        useCookie = true,
        request = @Request(
                url = "http://127.0.0.1/{:last}",
                headers = {"content-Type:application/{:key}", ""},
                body = "{\"{:test}\":\"system\",\"pwd\":\"{:test}\",\"tenantId\":\"rhipehrview\",\"forAccessToken\":true}",
                method = RequestMethod.Post),
        response = @Response(
                type = ResponseDataType.Json
        )
)
public class CrawlerSampleBean {

}
