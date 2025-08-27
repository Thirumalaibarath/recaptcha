package com.example.recaptcha

import android.app.Activity
import android.app.Application
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import com.example.recaptcha.ui.theme.RecaptchaTheme
import com.google.android.gms.safetynet.SafetyNet
import com.google.android.recaptcha.Recaptcha
import com.google.android.recaptcha.RecaptchaAction
import com.google.android.recaptcha.RecaptchaClient
import com.google.android.recaptcha.RecaptchaException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

class MainActivity : ComponentActivity() {
    private lateinit var recaptchaClient: RecaptchaClient
    //  recommended initializing in a ViewModel
    private val recaptchaScope = CoroutineScope(Dispatchers.IO)
    private val SITEKEY = "6LcXuLMrAAAAAM3tnTVd97jQbn19RYK9MVlqC_Lh"
    private fun initializeRecaptchaClient() {
        recaptchaScope.launch {
            try {
                recaptchaClient = Recaptcha.fetchClient(application, SITEKEY)
            } catch(e: RecaptchaException) {
                // Handle errors ...
                // See "Handle errors" section
            }
        }
    }
    private fun executeLoginAction(onToken: (String) -> Unit) {
        recaptchaScope.launch {
            recaptchaClient
                .execute(RecaptchaAction.LOGIN)
                .onSuccess { token ->
                    Log.d("MainActivity", "Token: $token")
                    onToken(token)
                    // Handle success ...
                    // See "What's next" section for instructions
                    // about handling tokens.
                }
                .onFailure { exception ->
                    // Handle errors ...
                }
        }
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        initializeRecaptchaClient()
        enableEdgeToEdge()
        setContent {
            var recaptchaResult by remember { mutableStateOf<String?>(null) }
            var isLoading by remember { mutableStateOf(false) }
            val scope = rememberCoroutineScope()
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Button(
                    onClick = {
                        scope.launch {
                            isLoading = true
                            executeLoginAction(
                                onToken = { token ->
                                    recaptchaResult = token
                                }
                            )
                            isLoading = false
                        }
                    },
                    enabled = !isLoading
                ) {
                    Text(if (isLoading) "Verifying..." else "Verify Recaptcha")
                }
                Text("Recaptcha result: $recaptchaResult")
            }
            }
        }
    }





