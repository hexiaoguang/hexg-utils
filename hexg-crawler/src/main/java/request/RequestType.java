package request;

public enum RequestType {

    TextHtml("text/html"),TextXml("text/xml"),Json("application/json"),Form("application/x-www-form-urlencoded"),FileInForm("Content-Type: multipart/form-data; boundary=a0b1c23zd4e5f6g7h8i9-j0k1l2m3n4o5p6q7r8s9:t0u1v2w3x4y5z6");


    private String value;
    private RequestType(String value){
        this.value=value;
    }

}
