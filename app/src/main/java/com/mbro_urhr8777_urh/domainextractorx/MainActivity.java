package com.mbro_urhr8777_urh.domainextractorx;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.net.Uri;
import android.util.Patterns;
import java.net.URL;
import java.net.MalformedURLException;
import android.content.Intent;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;

public class MainActivity extends AppCompatActivity {

    private EditText editTextUrl, editTextMode;
    private AppCompatButton btnExtract, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextUrl = findViewById(R.id.editTextUrl);
        editTextMode = findViewById(R.id.editTextMode);
        btnExtract = findViewById(R.id.btnExtract);
        btnCopy = findViewById(R.id.btnCopy);
        btnShare = findViewById(R.id.btnShare);
        btnReset = findViewById(R.id.btnReset);
        resultCard = findViewById(R.id.resultCard);
        textResult = findViewById(R.id.textResult);

        resultCard.setVisibility(View.VISIBLE);
        textResult.setText("Domain will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnExtract.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                extractDomain();
            }
        });

        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void extractDomain() {
        String urlStr = editTextUrl.getText().toString().trim();
        String mode = editTextMode.getText().toString().trim();
        resultText = "";

        if (urlStr.isEmpty()) {
            Toast.makeText(this, "Enter a URL.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Try to ensure scheme exists for parsing
        if (!urlStr.matches("^[a-zA-Z]+://.*")) {
            urlStr = "http://" + urlStr;
        }

        String host;
        try {
            URL url = new URL(urlStr);
            host = url.getHost();
        } catch (MalformedURLException e) {
            resultText = "Invalid URL format.";
            textResult.setText(resultText);
            btnCopy.setVisibility(View.VISIBLE);
            btnShare.setVisibility(View.VISIBLE);
            return;
        }

        if (host.startsWith("www.")) {
            host = host.substring(4);
        }

        if (mode.equalsIgnoreCase("simple")) {
            // Only main domain and TLD, not subdomains
            String[] parts = host.split("\\.");
            if (parts.length >= 2) {
                host = parts[parts.length - 2] + "." + parts[parts.length - 1];
            }
        }
        // Else "full" or default: use the parsed host (may include subdomains)

        resultText = "Domain: " + host;
        textResult.setText(resultText);
        btnCopy.setVisibility(View.VISIBLE);
        btnShare.setVisibility(View.VISIBLE);
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("DomainExtractorX Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty()) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextUrl.setText("");
        editTextMode.setText("");
        resultText = "";
        textResult.setText("Domain will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}