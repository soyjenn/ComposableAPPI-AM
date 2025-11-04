package com.example.composableapi

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.composableapi.ui.theme.ComposableapiTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ComposableapiTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    UserForm(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun UserForm(modifier: Modifier = Modifier) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .padding(16.dp)
            .fillMaxSize(),
        verticalArrangement = Arrangement.Top
    ) {
        TextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Name") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        TextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = {
            CoroutineScope(Dispatchers.IO).launch {
                val result = sendUser(name, email)
                message = result
            }
        }) {
            Text("Submit")
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(text = message)
    }
}

fun sendUser(name: String, email: String): String {
    return try {
        val url = URL("http://127.0.0.1:3000/users")
        val conn = url.openConnection() as HttpURLConnection
        conn.requestMethod = "POST"
        conn.setRequestProperty("Content-Type", "application/json")
        conn.doOutput = true

        val jsonInput = JSONObject()
        jsonInput.put("name", name)
        jsonInput.put("email", email)

        conn.outputStream.use { os ->
            os.write(jsonInput.toString().toByteArray())
        }

        val responseCode = conn.responseCode
        if (responseCode == 201) "Usuario agregado correctamente"
        else "Error al agregar usuario: $responseCode"
    } catch (e: Exception) {
        e.message ?: "Error desconocido"
    }
}

@Preview(showBackground = true)
@Composable
fun UserFormPreview() {
    ComposableapiTheme {
        UserForm()
    }
}
