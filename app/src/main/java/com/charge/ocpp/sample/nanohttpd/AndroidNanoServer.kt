package com.charge.ocpp.sample.nanohttpd

import android.content.Context
import fi.iki.elonen.NanoHTTPD

/**
 * 本地服务
 */
class AndroidNanoServer(val context: Context, val port: Int) : NanoHTTPD(port) {

    override fun serve(session: IHTTPSession?): Response? {
        val params = session?.parameters
        val method = session?.method?.name
        if (session?.uri?.isNotEmpty() != true){
            return emptyResponse()
        }

        if (method.equals("GET")) {
            return processGetRequest()
        } else if (method.equals("POST")) {
            return processPostRequest()
        }
        return emptyResponse()
    }

    /**
     * Not Found
     */
    private fun emptyResponse() =
        newFixedLengthResponse(Response.Status.NOT_FOUND, "text/plain", "Not Found");


    /**
     * 处理GET请求
     */
    private fun processGetRequest():Response{



        return emptyResponse()
    }

    /**
     * 处理POST请求
     */
    private fun processPostRequest():Response{

        return emptyResponse()
    }
}