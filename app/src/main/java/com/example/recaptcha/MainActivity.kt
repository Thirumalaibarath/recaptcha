package com.example.recaptcha

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.android.recaptcha.Recaptcha
import com.google.android.recaptcha.RecaptchaAction
import com.google.android.recaptcha.RecaptchaClient
import kotlinx.coroutines.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject

class MainActivity : ComponentActivity() {
    private lateinit var recaptchaClient: RecaptchaClient
    private val recaptchaScope = CoroutineScope(Dispatchers.IO)
    private val client = OkHttpClient()

    private val ENTERPRISE_SITE_KEY = "6Lf2ZEwsAAAAAJYzF48oe8Bxfwhd2KeDDp8g4VME"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        initializeRecaptchaClient()

        setContent {
            var statusMessage by remember { mutableStateOf("Ready") }
            var isLoading by remember { mutableStateOf(false) }

            Column(
                modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                if (isLoading) CircularProgressIndicator()

                Button(
                    onClick = {
                        isLoading = true
                        statusMessage = "Getting Token..."
                        executeAndRegister { success, message ->
                            statusMessage = message
                            isLoading = false
                        }
                    },
                    enabled = !isLoading && ::recaptchaClient.isInitialized
                ) {
                    Text("Register User")
                }

                Text(statusMessage, modifier = Modifier.padding(top = 16.dp))
            }
        }
    }

    private fun initializeRecaptchaClient() {
        recaptchaScope.launch {
            try {
                recaptchaClient = Recaptcha.fetchClient(application, ENTERPRISE_SITE_KEY)
                Log.d("Recaptcha", "Client Ready")
            } catch (e: Exception) {
                Log.e("Recaptcha", "Init Failed", e)
            }
        }
    }

    private fun executeAndRegister(onFinish: (Boolean, String) -> Unit) {
        recaptchaScope.launch {
            try {
                recaptchaClient.execute(RecaptchaAction.LOGIN)
                    .onSuccess { token ->
                        sendRegistrationRequest(token, onFinish)
                    }
                    .onFailure { onFinish(false, "Token Failed: ${it.message}") }
            } catch (e: Exception) {
                onFinish(false, "Error: ${e.message}")
            }
        }
    }

    private fun sendRegistrationRequest(token: String, onFinish: (Boolean, String) -> Unit) {
        val url = "https://api.pragyan.org/api/user/register"

        val json = JSONObject().apply {
            put("user_address", "Example Address")
            put("user_city", "Example City")
            put("user_college", "Other")
            put("user_country", "India")
            put("user_degree", "B.Tech")
            put("user_email", "test1@example.com")
            put("user_fullname", "John Doe")
            put("user_name", "johndoe123")
            put("user_nationality", "Indian")
            put("user_othercollege", "None")
            put("user_password", "securepassword")
            put("user_phone", "9876543210")
            put("user_pincode", "625001")
            put("user_platform", "app")
            put("user_recaptcha_code", token)
            put("user_referral_code", "")
            put("user_sex", "MALE")
            put("user_sponsor", "")
            put("user_state", "Tamil Nadu")
            put("user_voucher_name", "")
            put("user_year", "2026")
        }

        val body = json.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
        val request = Request.Builder()
            .url(url)
            .post(body)
            .addHeader("accept", "application/json")
            .build()

        try {
            client.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    onFinish(true, "Registration Successful: ${response.code}")
                } else {
                    onFinish(false, "Server Error: ${response.code}\n${response.body?.string()}")
                }
            }
        } catch (e: Exception) {
            onFinish(false, "Network Error: ${e.message}")
        }
    }
}