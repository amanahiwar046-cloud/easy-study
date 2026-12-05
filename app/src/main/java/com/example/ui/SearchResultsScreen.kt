package com.example.ui

import android.annotation.SuppressLint
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.data.StudyCatalog
import com.example.ui.theme.LocalBrandColors

@SuppressLint("SetJavaScriptEnabled")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchResultsScreen(
  query: String,
  onNavigateBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val brandColors = LocalBrandColors.current
  val initialUrl = remember(query) { StudyCatalog.buildGoogleSearchUrl(query) }

  var loadingProgress by remember { mutableIntStateOf(0) }
  var canGoBackInWebView by remember { mutableStateOf(false) }
  var currentUrl by remember { mutableStateOf(initialUrl) }
  var webViewRef by remember { mutableStateOf<WebView?>(null) }

  BackHandler(enabled = canGoBackInWebView) {
    webViewRef?.goBack()
  }

  DisposableEffect(Unit) {
    onDispose {
      webViewRef?.stopLoading()
      webViewRef?.destroy()
      webViewRef = null
    }
  }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    topBar = {
      TopAppBar(
        title = {
          Column {
            Text(
              text = stringResource(R.string.results_title),
              style = MaterialTheme.typography.titleMedium,
              maxLines = 1,
            )
            Text(
              text = query,
              style = MaterialTheme.typography.bodySmall,
              color = Color.White.copy(alpha = 0.85f),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        },
        navigationIcon = {
          IconButton(
            onClick = {
              val wv = webViewRef
              if (wv != null && wv.canGoBack()) {
                wv.goBack()
              } else {
                onNavigateBack()
              }
            },
            modifier = Modifier.testTag("results_back_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
              contentDescription = stringResource(R.string.results_back_cd),
            )
          }
        },
        actions = {
          IconButton(
            onClick = { webViewRef?.reload() },
            modifier = Modifier.testTag("results_refresh_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Refresh,
              contentDescription = stringResource(R.string.results_refresh_cd),
            )
          }
          IconButton(
            onClick = {
              val shareIntent =
                Intent(Intent.ACTION_SEND).apply {
                  type = "text/plain"
                  putExtra(Intent.EXTRA_SUBJECT, query)
                  putExtra(Intent.EXTRA_TEXT, "$query\n$currentUrl")
                }
              context.startActivity(Intent.createChooser(shareIntent, query))
            },
            modifier = Modifier.testTag("results_share_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Share,
              contentDescription = stringResource(R.string.results_share_cd),
            )
          }
          IconButton(
            onClick = { openInExternalBrowser(context, currentUrl) },
            modifier = Modifier.testTag("results_open_browser_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.OpenInBrowser,
              contentDescription = stringResource(R.string.results_open_browser_cd),
            )
          }
        },
        colors =
          TopAppBarDefaults.topAppBarColors(
            containerColor = brandColors.heroStart,
            titleContentColor = Color.White,
            navigationIconContentColor = Color.White,
            actionIconContentColor = Color.White,
          ),
      )
    },
  ) { innerPadding ->
    Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
      if (loadingProgress in 1..99) {
        LinearProgressIndicator(
          progress = { loadingProgress / 100f },
          modifier = Modifier.fillMaxWidth(),
          color = brandColors.actionButton,
        )
      }

      AndroidView(
        modifier = Modifier.fillMaxSize().testTag("results_webview"),
        factory = { ctx ->
          WebView(ctx).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.loadsImagesAutomatically = true
            settings.builtInZoomControls = true
            settings.displayZoomControls = false

            webChromeClient =
              object : WebChromeClient() {
                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                  loadingProgress = newProgress
                }
              }

            webViewClient =
              object : WebViewClient() {
                override fun shouldOverrideUrlLoading(
                  view: WebView?,
                  request: WebResourceRequest?,
                ): Boolean {
                  val url = request?.url?.toString() ?: return false
                  val scheme = request.url.scheme?.lowercase()
                  if (scheme != "http" && scheme != "https") {
                    openInExternalBrowser(ctx, url)
                    return true
                  }
                  if (url.lowercase().contains(".pdf")) {
                    Toast.makeText(
                        ctx,
                        ctx.getString(R.string.results_pdf_opening),
                        Toast.LENGTH_SHORT,
                      )
                      .show()
                    openInExternalBrowser(ctx, url)
                    return true
                  }
                  return false
                }

                override fun onPageFinished(view: WebView?, url: String?) {
                  super.onPageFinished(view, url)
                  if (!url.isNullOrBlank()) {
                    currentUrl = url
                  }
                  canGoBackInWebView = view?.canGoBack() == true
                }
              }

            setDownloadListener { url, _, _, _, _ ->
              Toast.makeText(ctx, ctx.getString(R.string.results_pdf_opening), Toast.LENGTH_SHORT)
                .show()
              openInExternalBrowser(ctx, url)
            }

            loadUrl(initialUrl)
            webViewRef = this
          }
        },
        update = { webView -> canGoBackInWebView = webView.canGoBack() },
      )
    }
  }
}

private fun openInExternalBrowser(context: Context, url: String) {
  try {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
    context.startActivity(intent)
  } catch (_: ActivityNotFoundException) {
    Toast.makeText(
        context,
        context.getString(R.string.results_no_browser),
        Toast.LENGTH_SHORT,
      )
      .show()
  }
}
