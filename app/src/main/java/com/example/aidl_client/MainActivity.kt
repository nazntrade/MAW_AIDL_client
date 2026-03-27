package com.example.aidl_client

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.Bundle
import android.os.IBinder
import android.os.Process
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.aidl_client.ui.theme.AIDL_clientTheme
import com.example.aidl_server.MAWAidlInterface

class MainActivity : ComponentActivity(), ServiceConnection {

    private var remoteService: MAWAidlInterface? = null
    private var isConnected = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AIDL_clientTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    var buttonTitle by remember {
                        mutableStateOf("Connect to Service")
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        Button(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .size(300.dp, 100.dp),
                            onClick = {
                                isConnected = if (isConnected) {
                                    buttonTitle = "Connect to Service"
                                    disconnectFromService()
                                    false
                                }
                                else {
                                    buttonTitle = "Disconnect from Service"
                                    connectToService()
                                    true
                                }
                            }) {
                            Text(
                                buttonTitle, fontSize = 20.sp
                            )
                        }
                    }
                }
            }
        }
    }

    private fun connectToService() {
        val intent = Intent("com.example.aidl_server.server.AIDL_SERVICE")
        intent.setClassName("com.example.aidl_server", "com.example.aidl_server.ipc.IPCService")
        if (applicationContext.bindService(intent, this, BIND_AUTO_CREATE)) {
            Toast.makeText(applicationContext, "Service connected", Toast.LENGTH_LONG).show()
        } else {
            Toast.makeText(applicationContext, "Service wasn't connected", Toast.LENGTH_LONG).show()

        }
    }

    private fun disconnectFromService() {
        if (isConnected) {
            applicationContext.unbindService(this)
        }
    }

    override fun onDestroy() {
        disconnectFromService()
        super.onDestroy()
    }

    override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
        remoteService = MAWAidlInterface.Stub.asInterface(service)
        remoteService?.setDisplayedValue(
            applicationContext?.packageName,
            Process.myPid(),
            "Demo Data")
        isConnected = true
    }

    override fun onServiceDisconnected(name: ComponentName?) {
        Toast.makeText(applicationContext, "IPC server has disconnected unexpectedly", Toast.LENGTH_LONG).show()
        remoteService = null
        isConnected = false
    }
}
