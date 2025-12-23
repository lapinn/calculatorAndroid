package com.example.myapplication.loan

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedOutputStream
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

class LoanApiClient {

    suspend fun submitLoan(request: LoanRequestSnapshot) {
        return withContext(Dispatchers.IO) {
            val url = URL("https://jsonplaceholder.typicode.com/posts")
            val connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 10_000
                readTimeout = 10_000
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
            }

            try {
                val body = JSONObject().apply {
                    put("amount", request.amount)
                    put("period", request.periodDays)
                    put("totalRepayment", request.totalRepayment)
                }.toString()

                BufferedOutputStream(connection.outputStream).use { out ->
                    out.write(body.toByteArray(Charsets.UTF_8))
                    out.flush()
                }

                val code = connection.responseCode
                if (code !in 200..299) {
                    val errorBody = connection.errorStream?.let { stream ->
                        BufferedReader(InputStreamReader(stream)).use { reader ->
                            reader.readText()
                        }
                    }
                    throw IllegalStateException("HTTP $code: ${errorBody ?: "unknown error"}")
                } else {
                    connection.inputStream?.let { stream ->
                        BufferedReader(InputStreamReader(stream)).use { reader ->
                            reader.readText()
                        }
                    }
                }
            } finally {
                connection.disconnect()
            }
        }
    }
}


