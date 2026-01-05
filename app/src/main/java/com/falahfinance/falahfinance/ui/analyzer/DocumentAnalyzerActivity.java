package com.falahfinance.falahfinance.ui.analyzer;

import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.falahfinance.falahfinance.R;
import com.google.android.material.button.MaterialButton;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.concurrent.Executors;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

import android.widget.ScrollView;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;


public class DocumentAnalyzerActivity extends AppCompatActivity {

    private static final String BASE_URL = "http://192.168.18.138:8000"; // emulator->localhost
    // If real device, use your PC IP like: http://192.168.1.5:8000

    private Uri selectedFileUri = null;
    private String selectedFileName = null;

    private TextView tvFileName, tvResult;

    private final ActivityResultLauncher<String[]> pickFile =
            registerForActivityResult(new ActivityResultContracts.OpenDocument(), uri -> {
                if (uri == null) return;
                selectedFileUri = uri;
                selectedFileName = getFileName(uri);
                tvFileName.setText(selectedFileName != null ? selectedFileName : "Selected file");
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_document_analyzer);

        ScrollView root = findViewById(R.id.rootScroll);

        final int baseLeft = root.getPaddingLeft();
        final int baseTop = root.getPaddingTop();
        final int baseRight = root.getPaddingRight();
        final int baseBottom = root.getPaddingBottom();

        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout()
            );
            v.setPadding(baseLeft + bars.left, baseTop + bars.top, baseRight + bars.right, baseBottom + bars.bottom);
            return WindowInsetsCompat.CONSUMED;
        });
    

        tvFileName = findViewById(R.id.tvFileName);
        tvResult = findViewById(R.id.tvResult);

        MaterialButton btnPick = findViewById(R.id.btnPickFile);
        MaterialButton btnAnalyze = findViewById(R.id.btnAnalyze);

        btnPick.setOnClickListener(v ->
                pickFile.launch(new String[]{"application/pdf", "image/*"}));

        btnAnalyze.setOnClickListener(v -> {
            if (selectedFileUri == null) {
                Toast.makeText(this, "Pick a file first", Toast.LENGTH_SHORT).show();
                return;
            }
            uploadAndAnalyze(selectedFileUri);
        });
    }

    private void uploadAndAnalyze(Uri uri) {
        tvResult.setText("Analyzing...");

        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                byte[] bytes = readAllBytes(uri);
                if (bytes.length == 0) throw new Exception("Empty file");

                String fileName = selectedFileName != null ? selectedFileName : "document.pdf";

                OkHttpClient client = new OkHttpClient();

                RequestBody fileBody = RequestBody.create(bytes, MediaType.parse("application/octet-stream"));

                MultipartBody requestBody = new MultipartBody.Builder()
                        .setType(MultipartBody.FORM)
                        .addFormDataPart("file", fileName, fileBody) // multipart upload [web:1257]
                        .build();

                Request request = new Request.Builder()
                        .url(BASE_URL + "/v1/analyze-document")
                        .post(requestBody)
                        .build();

                Response response = client.newCall(request).execute();
                String body = response.body() != null ? response.body().string() : "";

                runOnUiThread(() -> {
                    if (!response.isSuccessful()) {
                        tvResult.setText("Error: " + response.code() + "\n" + body);
                        return;
                    }
                    try {
                        JSONObject obj = new JSONObject(body);
                        String label = obj.optString("label", "UNKNOWN");
                        String reasoning = obj.optString("reasoning", "");
                        String preview = obj.optString("extracted_preview", "");

                        tvResult.setText(
                                "Result: " + label + "\n\n"
                                        + reasoning + "\n\n"
                                        + "Preview (first page):\n" + preview
                        );
                    } catch (Exception e) {
                        tvResult.setText(body);
                    }
                });

            } catch (Exception e) {
                runOnUiThread(() -> tvResult.setText("Failed: " + e.getMessage()));
            }
        });
    }

    private byte[] readAllBytes(Uri uri) throws Exception {
        InputStream in = getContentResolver().openInputStream(uri);
        if (in == null) throw new Exception("Cannot open file");
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[4096];
        int n;
        while ((n = in.read(buffer)) > 0) out.write(buffer, 0, n);
        in.close();
        return out.toByteArray();
    }

    private String getFileName(Uri uri) {
        Cursor cursor = getContentResolver().query(uri, null, null, null, null);
        if (cursor == null) return null;
        String name = null;
        try {
            int nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
            cursor.moveToFirst();
            if (nameIndex >= 0) name = cursor.getString(nameIndex);
        } finally {
            cursor.close();
        }
        return name;
    }
}
