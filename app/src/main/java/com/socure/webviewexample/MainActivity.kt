package com.socure.webviewexample

import android.content.pm.PackageManager
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.os.Build
import android.webkit.PermissionRequest
import android.webkit.WebChromeClient
import android.webkit.WebView
import androidx.core.content.ContextCompat
import android.Manifest
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.provider.Settings
import androidx.activity.result.contract.ActivityResultContracts
import com.google.android.material.snackbar.Snackbar

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        if(isCameraPermissionGranted()) {
            webViewCall()
        } else {
            requestPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    private fun webViewCall() {
        val myWebView: WebView = findViewById(R.id.webview)
//        myWebView.clearCache(true);

        myWebView.clearCache(true);
        myWebView.clearHistory();
        myWebView.clearFormData();
        val webSettings = myWebView.settings
        webSettings.javaScriptEnabled = true

        myWebView.webChromeClient = object : WebChromeClient() {
            override fun onPermissionRequest(request: PermissionRequest?) {
                if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                    request?.grant(request.resources)
                } else {
                    request?.deny();
                }
            }

//            override fun getDefaultVideoPoster(): Bitmap? {
//                return Bitmap.createBitmap(10, 10, Bitmap.Config.ARGB_8888)
//            }
        }

        myWebView.loadUrl("Capture App URL here")
    }
    //is camera permissions granted
    private fun isCameraPermissionGranted() = ContextCompat.checkSelfPermission(
        this,
        Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED

    //handles the permission response
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ){ isGranted: Boolean ->
        if(isGranted){
            webViewCall()
        } else {
            Snackbar.make(
                findViewById(R.id.webview),
                "Required Camera Access",
                Snackbar.LENGTH_INDEFINITE
            )
                .setAction(
                    "Allow"
                ){
                    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                    intent.data = Uri.fromParts("package", packageName, null)
                    startActivity(intent)
                }
                .show()
        }
    }
}