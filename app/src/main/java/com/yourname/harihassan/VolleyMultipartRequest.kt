package com.yourname.harihassan

import com.android.volley.NetworkResponse
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.VolleyError
import com.android.volley.AuthFailureError
import com.android.volley.toolbox.HttpHeaderParser
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.DataOutputStream
import java.io.IOException

open class VolleyMultipartRequest(
    method: Int,
    url: String,
    private val mListener: Response.Listener<NetworkResponse>,
    private val mErrorListener: Response.ErrorListener
) : Request<NetworkResponse>(method, url, mErrorListener) {

    private val mHeaders: MutableMap<String, String> = HashMap()
    private val mParams: MutableMap<String, String> = HashMap()
    private val mDataPart: MutableMap<String, DataPart> = HashMap()

    fun addHeader(key: String, value: String) {
        mHeaders[key] = value
    }

    fun addParam(key: String, value: String) {
        mParams[key] = value
    }

    fun addByteData(key: String, file: ByteArray) {
        mDataPart[key] = DataPart("$key.jpg", file, "image/jpeg")
    }
    
    fun addByteData(key: String, fileName: String, file: ByteArray) {
        mDataPart[key] = DataPart(fileName, file, "image/jpeg")
    }

    override fun getHeaders(): MutableMap<String, String> {
        return mHeaders
    }

    open fun getByteData(): MutableMap<String, DataPart>? {
        return null
    }

    override fun getBodyContentType(): String {
        return "multipart/form-data;boundary=$boundary"
    }

    @Throws(AuthFailureError::class)
    override fun getBody(): ByteArray {
        val bos = ByteArrayOutputStream()
        val dos = DataOutputStream(bos)

        try {
            // Populate Text Payload
            val params = params
            if (params != null && params.isNotEmpty()) {
                for ((key, value) in params) {
                    buildTextPart(dos, key, value)
                }
            }
            
            for ((key, value) in mParams) {
                // Avoid duplicates if key already in getParams
                if (params == null || !params.containsKey(key)) {
                    buildTextPart(dos, key, value)
                }
            }

            // Populate Data Byte Payload
            // 1. From added data via addByteData
            for ((key, value) in mDataPart) {
                buildDataPart(dos, value, key)
            }
            // 2. From overridden getByteData
            val data = getByteData()
            if (data != null && data.isNotEmpty()) {
                for ((key, value) in data) {
                    buildDataPart(dos, value, key)
                }
            }

            // Close Multipart Form Data after populating all payloads
            dos.writeBytes(twoHyphens + boundary + twoHyphens + lineEnd)

            return bos.toByteArray()
        } catch (e: IOException) {
            e.printStackTrace()
        }
        return super.getBody()
    }

    @Throws(IOException::class)
    private fun buildTextPart(dos: DataOutputStream, parameterName: String, parameterValue: String) {
        dos.writeBytes(twoHyphens + boundary + lineEnd)
        dos.writeBytes("Content-Disposition: form-data; name=\"$parameterName\"$lineEnd")
        dos.writeBytes(lineEnd)
        dos.writeBytes(parameterValue + lineEnd)
    }

    @Throws(IOException::class)
    private fun buildDataPart(dos: DataOutputStream, dataFile: DataPart, inputName: String) {
        dos.writeBytes(twoHyphens + boundary + lineEnd)
        dos.writeBytes("Content-Disposition: form-data; name=\"$inputName\"; filename=\"${dataFile.fileName}\"$lineEnd")
        val type = dataFile.type
        if (type != null && type.trim { it <= ' ' }.isNotEmpty()) {
            dos.writeBytes("Content-Type: $type$lineEnd")
        }
        dos.writeBytes(lineEnd)

        val fileInputStream = ByteArrayInputStream(dataFile.content)
        var bytesAvailable = fileInputStream.available()

        val maxBufferSize = 1024 * 1024
        var bufferSize = Math.min(bytesAvailable, maxBufferSize)
        val buffer = ByteArray(bufferSize)

        var bytesRead = fileInputStream.read(buffer, 0, bufferSize)

        while (bytesRead > 0) {
            dos.write(buffer, 0, bufferSize)
            bytesAvailable = fileInputStream.available()
            bufferSize = Math.min(bytesAvailable, maxBufferSize)
            bytesRead = fileInputStream.read(buffer, 0, bufferSize)
        }

        dos.writeBytes(lineEnd)
    }

    override fun parseNetworkResponse(response: NetworkResponse): Response<NetworkResponse> {
        return try {
            Response.success(response, HttpHeaderParser.parseCacheHeaders(response))
        } catch (e: Exception) {
            Response.error(VolleyError(e))
        }
    }

    override fun deliverResponse(response: NetworkResponse) {
        mListener.onResponse(response)
    }

    override fun deliverError(error: VolleyError) {
        mErrorListener.onErrorResponse(error)
    }

    companion object {
        private val twoHyphens = "--"
        private val lineEnd = "\r\n"
        private val boundary = "apiclient-" + System.currentTimeMillis()
    }

    class DataPart(var fileName: String, var content: ByteArray, var type: String? = null)
}
