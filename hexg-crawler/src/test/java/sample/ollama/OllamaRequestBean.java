package sample.ollama;

public class OllamaRequestBean {
    String model;//: (required) the model name
    String prompt;//: the prompt to generate a response for
    String suffix;//: the text after the model response
    String images;//: (optional) a list of base64-encoded images (for multimodal models such as llava)
    String Advanced;// parameters (optional):

    String format;//: the format to return a response in. Format can be json or a JSON schema
    String options;//: additional model parameters listed in the documentation for the Modelfile such as temperature
    String system;//: system message to (overrides what is defined in the Modelfile)
    String template;//: the prompt template to use (overrides what is defined in the Modelfile)
    String stream;//: if false the response will be returned as a single response object, rather than a stream of objects
    String raw;//: if true no formatting will be applied to the prompt. You may choose to use the raw parameter if you are specifying a full templated prompt in your request to the API
    String keep_alive;//: controls how long the model will stay loaded into memory following the request (default: 5m)
}
