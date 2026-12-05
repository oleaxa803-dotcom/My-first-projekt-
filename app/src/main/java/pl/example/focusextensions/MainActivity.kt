package pl.example.focusextensions

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.os.Handler
import android.os.HandlerThread
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import org.mozilla.geckoview.GeckoRuntime
import org.mozilla.geckoview.GeckoResult
import org.mozilla.geckoview.GeckoSession
import org.mozilla.geckoview.GeckoView
import org.mozilla.geckoview.WebExtension
import org.mozilla.geckoview.WebExtensionController

/** Early proof of concept: GeckoView browser + signed AMO XPI installation by URL. */
class MainActivity : Activity() {
    private lateinit var runtime: GeckoRuntime
    private lateinit var session: GeckoSession
    private lateinit var geckoView: GeckoView
    private lateinit var urlField: EditText
    private lateinit var worker: Handler
    private lateinit var workerThread: HandlerThread

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        workerThread = HandlerThread("gecko-extension-worker").also { it.start() }
        worker = Handler(workerThread.looper)
        runtime = GeckoRuntime.create(this)
        configureExtensionPermissionPrompt()

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(0xFF332F70.toInt())
            layoutParams = ViewGroup.LayoutParams(MATCH_PARENT, MATCH_PARENT)
        }
        val header = TextView(this).apply {
            text = "Focus Extensions  •  wersja testowa"
            textSize = 18f
            setTextColor(0xFFFFFFFF.toInt())
            setPadding(16, 18, 16, 12)
        }
        root.addView(header)

        urlField = EditText(this).apply {
            hint = "Adres strony lub bezpośredni URL pliku XPI"
            singleLine = true
            imeOptions = EditorInfo.IME_ACTION_GO
            setTextColor(0xFFFFFFFF.toInt())
            setHintTextColor(0xFFDDD9FF.toInt())
            setPadding(16, 8, 16, 8)
        }
        root.addView(urlField)

        val actions = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val goButton = Button(this).apply {
            text = "Otwórz"
            setOnClickListener { openAddress() }
        }
        val installButton = Button(this).apply {
            text = "Zainstaluj XPI"
            setOnClickListener { installExtensionFromUrl() }
        }
        val amoButton = Button(this).apply {
            text = "Dodatki AMO"
            setOnClickListener { session.loadUri("https://addons.mozilla.org/android/") }
        }
        actions.addView(goButton, LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f))
        actions.addView(installButton, LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f))
        actions.addView(amoButton, LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f))
        root.addView(actions)

        geckoView = GeckoView(this)
        root.addView(geckoView, LinearLayout.LayoutParams(MATCH_PARENT, 0, 1f))
        setContentView(root)

        session = GeckoSession()
        session.open(runtime)
        geckoView.setSession(session)
        session.loadUri("https://addons.mozilla.org/android/")
    }

    private fun configureExtensionPermissionPrompt() {
        runtime.webExtensionController.setPromptDelegate(object : WebExtensionController.PromptDelegate {
            override fun onInstallPromptRequest(
                extension: WebExtension,
                permissions: Array<String>,
                origins: Array<String>,
                dataCollectionPermissions: Array<String>
            ): GeckoResult<WebExtension.PermissionPromptResponse> {
                val result = GeckoResult<WebExtension.PermissionPromptResponse>()
                val details = buildString {
                    append("Uprawnienia: ")
                    append(if (permissions.isEmpty()) "brak" else permissions.joinToString())
                    append("\n\nDostęp do stron: ")
                    append(if (origins.isEmpty()) "brak" else origins.joinToString())
                    append("\n\nDane diagnostyczne: ")
                    append(if (dataCollectionPermissions.isEmpty()) "brak" else dataCollectionPermissions.joinToString())
                }
                runOnUiThread {
                    AlertDialog.Builder(this@MainActivity)
                        .setTitle("Zezwolić na instalację dodatku?")
                        .setMessage(details)
                        .setPositiveButton("Zezwól") { _, _ ->
                            result.complete(WebExtension.PermissionPromptResponse(true, false, false))
                        }
                        .setNegativeButton("Anuluj") { _, _ ->
                            result.complete(WebExtension.PermissionPromptResponse(false, false, false))
                        }
                        .setOnCancelListener {
                            result.complete(WebExtension.PermissionPromptResponse(false, false, false))
                        }
                        .show()
                }
                return result
            }
        })
    }

    private fun openAddress() {
        val value = urlField.text.toString().trim()
        if (value.isBlank()) return
        val address = if (value.startsWith("https://") || value.startsWith("http://")) value else "https://$value"
        session.loadUri(address)
    }

    private fun installExtensionFromUrl() {
        val url = urlField.text.toString().trim()
        if (!url.startsWith("https://addons.mozilla.org/")) {
            Toast.makeText(this, "Wklej bezpośredni adres HTTPS pliku XPI z addons.mozilla.org", Toast.LENGTH_LONG).show()
            return
        }
        worker.post {
            runtime.webExtensionController.install(
                url,
                WebExtensionController.INSTALLATION_METHOD_MANAGER
            ).accept(
                { extension ->
                    runOnUiThread {
                        Toast.makeText(this, "Zainstalowano dodatek: ${extension.id}", Toast.LENGTH_LONG).show()
                    }
                },
                { error ->
                    runOnUiThread {
                        Toast.makeText(this, "Nie udało się zainstalować: ${error.message}", Toast.LENGTH_LONG).show()
                    }
                }
            )
        }
    }

    override fun onDestroy() {
        if (::session.isInitialized) session.close()
        if (::workerThread.isInitialized) workerThread.quitSafely()
        super.onDestroy()
    }

    companion object {
        private const val MATCH_PARENT = ViewGroup.LayoutParams.MATCH_PARENT
        private const val WRAP_CONTENT = ViewGroup.LayoutParams.WRAP_CONTENT
    }
}
