package com.brainsait.bilab.bridge

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun BridgeScreen() {
    var spid by remember { mutableStateOf("SA-PHY-000001") }
    var result by remember { mutableStateOf("") }
    var ideas by remember { mutableStateOf<Int?>(null) }
    val scope = rememberCoroutineScope()
    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("One lab. Two nations. Three languages.", style = MaterialTheme.typography.headlineMedium)
        Text("PNU Riyadh \u21c4 B.I.LAB \u21c4 AHRI Addis Ababa")
        OutlinedTextField(spid, { spid = it }, label = { Text("SPID") })
        Button(onClick = { scope.launch {
            result = withContext(Dispatchers.IO) {
                MdIdClient.verify(spid)?.let { "\u2713 ${it.name} - ${it.spid} - ${it.oid} - ${it.status}" }
                    ?: "Not found. Fakes fail."
            }
        }}) { Text("Verify live") }
        if (result.isNotEmpty()) Text(result)
        Button(onClick = { scope.launch {
            ideas = withContext(Dispatchers.IO) { MdIdClient.ideasCount() }
        }}) { Text("Registered ideas") }
        ideas?.let { Text("$it ideas registered under PEN 61026") }
    }
}
