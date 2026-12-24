package com.gurukrupa.garage

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.ValueCallback
import android.widget.Toast
import android.app.Activity
import androidx.core.content.FileProvider
import java.io.File
import android.util.Base64
import android.graphics.Color
import android.view.View
import android.view.ViewGroup
import android.view.View.MeasureSpec
import android.graphics.pdf.PdfDocument
import android.os.Handler
import android.os.Looper
import java.io.FileOutputStream

class MainActivity : Activity() {
    private lateinit var webView: WebView
    private var uploadMessage: ValueCallback<Array<Uri>>? = null
    private val fileChooserRequestCode = 4102

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(246, 248, 252)
        window.navigationBarColor = Color.WHITE
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        webView = WebView(this)
        setContentView(webView)
        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true
        webView.settings.allowFileAccess = true
        webView.settings.javaScriptCanOpenWindowsAutomatically = true
        webView.webViewClient = WebViewClient()
        webView.webChromeClient = object : WebChromeClient() {
            override fun onShowFileChooser(
                webView: WebView?,
                filePathCallback: ValueCallback<Array<Uri>>?,
                fileChooserParams: FileChooserParams?
            ): Boolean {
                uploadMessage?.onReceiveValue(null)
                uploadMessage = filePathCallback
                return try {
                    val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
                        addCategory(Intent.CATEGORY_OPENABLE)
                        type = "image/*"
                    }
                    startActivityForResult(Intent.createChooser(intent, "Choose Garage Logo"), fileChooserRequestCode)
                    true
                } catch (e: Exception) {
                    uploadMessage?.onReceiveValue(null)
                    uploadMessage = null
                    false
                }
            }
        }
        webView.addJavascriptInterface(AndroidShare(), "AndroidShare")
        webView.loadUrl("file:///android_asset/index.html")
    }

    inner class AndroidShare {
        @JavascriptInterface
        fun createPdf(html: String, filename: String, message: String) {
            runOnUiThread {
                val renderer = WebView(this@MainActivity)
                renderer.settings.javaScriptEnabled = false
                renderer.setBackgroundColor(Color.WHITE)
                renderer.webViewClient = object : WebViewClient() {
                    override fun onPageFinished(view: WebView, url: String) {
                        Handler(Looper.getMainLooper()).postDelayed({
                            try {
                                val widthPx = 794
                                renderer.measure(MeasureSpec.makeMeasureSpec(widthPx, MeasureSpec.EXACTLY), MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED))
                                val contentHeight = maxOf(renderer.contentHeight, renderer.measuredHeight, 1122)
                                renderer.layout(0, 0, widthPx, contentHeight)
                                val pdfDoc = PdfDocument()
                                val scale = 595f / widthPx
                                val pageHeightPx = (842f / scale).toInt()
                                val pageCount = maxOf(1, (contentHeight + pageHeightPx - 1) / pageHeightPx)
                                for (pageIndex in 0 until pageCount) {
                                    val info = PdfDocument.PageInfo.Builder(595, 842, pageIndex + 1).create()
                                    val page = pdfDoc.startPage(info)
                                    val canvas = page.canvas
                                    canvas.save()
                                    canvas.clipRect(0, 0, 595, 842)
                                    canvas.scale(scale, scale)
                                    canvas.translate(0f, -(pageIndex * pageHeightPx).toFloat())
                                    renderer.draw(canvas)
                                    canvas.restore()
                                    pdfDoc.finishPage(page)
                                }
                                val dir = File(cacheDir, "shared").apply { mkdirs() }
                                val safeName = filename.replace(Regex("[^A-Za-z0-9._-]"), "_")
                                val pdf = File(dir, safeName)
                                FileOutputStream(pdf).use { pdfDoc.writeTo(it) }
                                pdfDoc.close()
                                renderer.destroy()
                                shareFile(pdf, message)
                            } catch (e: Exception) {
                                renderer.destroy()
                                Toast.makeText(this@MainActivity, "Unable to create PDF: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
                            }
                        }, 350)
                    }
                }
                renderer.loadDataWithBaseURL("file:///android_asset/", html, "text/html", "UTF-8", null)
            }
        }

        private fun shareFile(pdf: File, message: String) {
            try {
                val uri: Uri = FileProvider.getUriForFile(this@MainActivity, "com.gurukrupa.garage.fileprovider", pdf)
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "application/pdf"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    putExtra(Intent.EXTRA_TEXT, message)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                startActivity(Intent.createChooser(intent, "Share Invoice PDF"))
            } catch (e: Exception) {
                Toast.makeText(this@MainActivity, "Unable to share PDF: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            }
        }
    }


    @Deprecated("Deprecated in Android API")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == fileChooserRequestCode) {
            val result = if (resultCode == RESULT_OK) {
                data?.data?.let { arrayOf(it) }
            } else null
            uploadMessage?.onReceiveValue(result)
            uploadMessage = null
        }
    }

    @Deprecated("Deprecated in Android API")
    override fun onBackPressed() {
        if (::webView.isInitialized && webView.canGoBack()) webView.goBack() else super.onBackPressed()
    }
}
