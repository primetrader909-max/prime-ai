
package com.primetrader.primeai

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

class MainActivity : Activity() {

    // Render backend deploy karne ke baad yahan apna URL likhna.
    private val backendUrl = "https://YOUR-BACKEND.onrender.com/chat"

    private lateinit var messages: TextView
    private lateinit var input: EditText
    private lateinit var send: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.rgb(10, 10, 18)
        window.navigationBarColor = Color.rgb(10, 10, 18)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 24, 20, 16)
            setBackgroundColor(Color.rgb(10, 10, 18))
        }

        val title = TextView(this).apply {
            text = "PRIME AI"
            textSize = 28f
            setTextColor(Color.rgb(120, 100, 255))
            gravity = Gravity.CENTER
        }
        root.addView(title)

        val scroll = ScrollView(this)
        messages = TextView(this).apply {
            text = "Assalam o Alaikum! Main PRIME AI hoon.\n"
            textSize = 17f
            setTextColor(Color.WHITE)
            setPadding(8, 20, 8, 20)
        }
        scroll.addView(messages)
        root.addView(
            scroll,
            LinearLayout.LayoutParams(0, 0, 1f)
        )

        input = EditText(this).apply {
            hint = "Apna message likho..."
            setHintTextColor(Color.LTGRAY)
            setTextColor(Color.WHITE)
            setSingleLine(false)
            setBackgroundColor(Color.rgb(30, 30, 45))
            setPadding(14, 12, 14, 12)
        }
        root.addView(
            input,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )

        send = Button(this).apply {
            text = "SEND"
            setOnClickListener { sendMessage() }
        }
        root.addView(send)

        setContentView(root)
    }

    private fun sendMessage() {
        val prompt = input.text.toString().trim()
        if (prompt.isEmpty()) return

        if (backendUrl.contains("YOUR-BACKEND")) {
            messages.append("\nPehle backend deploy karke URL set karo.\n")
            return
        }

        input.setText("")
        messages.append("\nYou: $prompt\n")
        send.isEnabled = false

        thread {
            var answer: String

            try {
                val connection =
                    (URL(backendUrl).openConnection() as HttpURLConnection)

                connection.requestMethod = "POST"
                connection.connectTimeout = 20000
                connection.readTimeout = 60000
                connection.doOutput = true
                connection.setRequestProperty(
                    "Content-Type", "application/json"
                )

                val body = JSONObject()
                    .put("message", prompt)
                    .toString()

                connection.outputStream.use {
                    it.write(body.toByteArray(Charsets.UTF_8))
                }

                val status = connection.responseCode
                val stream = if (status in 200..299) {
                    connection.inputStream
                } else {
                    connection.errorStream
                }

                val response = stream.bufferedReader().use {
                    it.readText()
                }

                if (status in 200..299) {
                    answer = JSONObject(response).optString(
                        "reply", "AI se jawab nahi mila."
                    )
                } else {
                    answer = "Server error ($status): $response"
                }

                connection.disconnect()
            } catch (e: Exception) {
                answer = "Connection error: ${e.message}"
            }

            runOnUiThread {
                messages.append("\nPRIME AI: $answer\n")
                send.isEnabled = true
            }
        }
    }
}
