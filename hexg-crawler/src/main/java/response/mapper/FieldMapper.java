package response.mapper;

import response.ResponseDataType;
import response.SelectMode;

public class FieldMapper {

    ResponseDataType dataType= ResponseDataType.Json;

    SelectMode mode=SelectMode.JsonPath;

    String fieldName;

    String path;

    public FieldMapper(String fieldName, String path, ResponseDataType dataType, SelectMode mode) {
        this.fieldName = fieldName;
        this.path = path;
        this.dataType = dataType;
    }

    public ResponseDataType getDataType() {
        return dataType;
    }

    public String getPath() {
        return path;
    }

    public String getFieldName() {
        return fieldName;
    }
}
