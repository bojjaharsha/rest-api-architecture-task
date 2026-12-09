package com.learning.rest.web.level0;

public class RpcResponse {

    private final String status;
    private final Object data;
    private final String error;

    private RpcResponse(String status, Object data, String error) {
        this.status = status;
        this.data = data;
        this.error = error;
    }

    public static RpcResponse ok(Object data) {
        return new RpcResponse("OK", data, null);
    }

    public static RpcResponse error(String message) {
        return new RpcResponse("ERROR", null, message);
    }

    public String getStatus() { return status; }
    public Object getData() { return data; }
    public String getError() { return error; }
}