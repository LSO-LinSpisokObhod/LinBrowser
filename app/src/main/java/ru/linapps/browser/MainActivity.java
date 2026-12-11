package ru.linapps.browser;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.webkit.URLUtil;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import org.mozilla.geckoview.*;

public class MainActivity extends AppCompatActivity {
    private GeckoView geckoView;
    private GeckoSession session;
    private GeckoRuntime runtime;
    private EditText urlInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        geckoView = new GeckoView(this);
        geckoView.setLayoutParams(new android.widget.LinearLayout.LayoutParams(
            android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
            android.widget.LinearLayout.LayoutParams.MATCH_PARENT, 1f));

        android.widget.LinearLayout layout = new android.widget.LinearLayout(this);
        layout.setOrientation(android.widget.LinearLayout.VERTICAL);
        
        android.widget.LinearLayout topBar = new android.widget.LinearLayout(this);
        topBar.setOrientation(android.widget.LinearLayout.HORIZONTAL);
        topBar.setPadding(16, 16, 16, 16);
        topBar.setBackgroundColor(0xFFEEEEEE);

        urlInput = new EditText(this);
        urlInput.setHint("URL или поиск");
        urlInput.setSingleLine(true);
        android.widget.LinearLayout.LayoutParams editParams = new android.widget.LinearLayout.LayoutParams(0, android.widget.LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        urlInput.setLayoutParams(editParams);

        Button goButton = new Button(this);
        goButton.setText("GO");

        topBar.addView(urlInput);
        topBar.addView(goButton);
        layout.addView(topBar);
        layout.addView(geckoView);
        
        setContentView(layout);

        GeckoRuntimeSettings.Builder builder = new GeckoRuntimeSettings.Builder();
        builder.javaScriptEnabled(true);
        builder.consoleOutput(false);
        builder.webManifestEnabled(false);
        builder.webVR(false);
        builder.webRTC(false);
        builder.trackingProtectionPolicy(GeckoSession.TrackingProtectionPolicy.recommended());
        
        runtime = GeckoRuntime.create(this, builder.build());
        session = new GeckoSession();
        
        session.setProgressDelegate(new GeckoSession.ProgressDelegate() {
            @Override
            public void onPageStart(GeckoSession session, String url) {
                urlInput.setText(url);
            }
        });

        session.setNavigationDelegate(new GeckoSession.NavigationDelegate() {
            @Override
            public void onLocationChange(GeckoSession session, String url) {
                urlInput.setText(url);
            }
        });

        geckoView.setSession(session, runtime);

        View.OnClickListener loadUrlListener = v -> {
            String input = urlInput.getText().toString().trim();
            if (!input.isEmpty()) {
                String urlToLoad = URLUtil.isNetworkUrl(input) ? input : "https://duckduckgo.com/?q=" + input;
                session.loadUri(urlToLoad);
            }
        };

        goButton.setOnClickListener(loadUrlListener);
        urlInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_GO || actionId == EditorInfo.IME_ACTION_DONE) {
                loadUrlListener.onClick(v);
                return true;
            }
            return false;
        });

        handleIntent(getIntent());
        session.loadUri("https://duckduckgo.com");
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        handleIntent(intent);
    }

    private void handleIntent(Intent intent) {
        if (intent != null && Intent.ACTION_VIEW.equals(intent.getAction())) {
            Uri uri = intent.getData();
            if (uri != null) session.loadUri(uri.toString());
        }
    }

    @Override
    protected void onDestroy() {
        if (session != null) session.releaseDisplay(geckoView.releaseSession());
        super.onDestroy();
    }
  }
