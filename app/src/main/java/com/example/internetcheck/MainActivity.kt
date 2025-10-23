package com.example.internetcheck

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView

class MainActivity : AppCompatActivity() {

    private lateinit var statusCard: CardView
    private lateinit var statusIcon: ImageView
    private lateinit var statusText: TextView
    private lateinit var statusMessage: TextView
    private lateinit var checkButton: Button
    private lateinit var connectivityManager: ConnectivityManager
    private var networkCallback: ConnectivityManager.NetworkCallback? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        connectivityManager = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

        initViews()
        checkButton.setOnClickListener {
            checkInternetConnection()
        }

        // Check connection on start
        checkInternetConnection()

        // Register network callback for automatic updates
        registerNetworkCallback()
    }

    private fun initViews() {
        statusCard = findViewById(R.id.statusCard)
        statusIcon = findViewById(R.id.statusIcon)
        statusText = findViewById(R.id.statusText)
        statusMessage = findViewById(R.id.statusMessage)
        checkButton = findViewById(R.id.checkButton)
    }

    private fun registerNetworkCallback() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            networkCallback = object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: Network) {
                    runOnUiThread {
                        checkInternetConnection()
                    }
                }

                override fun onLost(network: Network) {
                    runOnUiThread {
                        checkInternetConnection()
                    }
                }

                override fun onCapabilitiesChanged(
                    network: Network,
                    networkCapabilities: NetworkCapabilities
                ) {
                    runOnUiThread {
                        checkInternetConnection()
                    }
                }
            }

            val networkRequest = NetworkRequest.Builder()
                .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .build()

            connectivityManager.registerNetworkCallback(networkRequest, networkCallback!!)
        }
    }

    private fun checkInternetConnection() {
        val isConnected = isInternetAvailable()
        updateUI(isConnected)
    }

    private fun isInternetAvailable(): Boolean {
        val network = connectivityManager.activeNetwork ?: return false
        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false

        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }

    private fun updateUI(isConnected: Boolean) {
        if (isConnected) {
            statusCard.setCardBackgroundColor(getColor(R.color.connected_bg))
            statusIcon.setImageResource(R.drawable.ic_connected)
            statusText.text = "Connected"
            statusText.setTextColor(getColor(R.color.connected_text))
            statusMessage.text = "Your device is connected to the internet"
            statusMessage.setTextColor(getColor(R.color.connected_text))
        } else {
            statusCard.setCardBackgroundColor(getColor(R.color.disconnected_bg))
            statusIcon.setImageResource(R.drawable.ic_disconnected)
            statusText.text = "Disconnected"
            statusText.setTextColor(getColor(R.color.disconnected_text))
            statusMessage.text = "No internet connection available"
            statusMessage.setTextColor(getColor(R.color.disconnected_text))
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        // Unregister network callback when activity is destroyed
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            networkCallback?.let {
                connectivityManager.unregisterNetworkCallback(it)
            }
        }
    }
}