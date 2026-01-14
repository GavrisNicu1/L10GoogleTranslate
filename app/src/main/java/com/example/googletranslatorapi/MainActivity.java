package com.example.googletranslatorapi;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class MainActivity extends AppCompatActivity {

    private EditText inputText;
    private TextView resultText;
    private Button translateButton;
    private final OkHttpClient client = new OkHttpClient();

    private final String API_KEY = "ac38e48225msheb7c6b1e7200403p1b8863jsnc0714955895e";
    private final String API_HOST = "google-translate113.p.rapidapi.com";
    private final String API_URL = "https://google-translate113.p.rapidapi.com/api/v1/translator/json";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        inputText = findViewById(R.id.inputText);
        resultText = findViewById(R.id.resultText);
        translateButton = findViewById(R.id.translateButton);

        translateButton.setOnClickListener(v -> {
            String textToTranslate = inputText.getText().toString();
            if (!textToTranslate.isEmpty()) {
                translateText(textToTranslate);
            }
        });
    }

    private void translateText(String text) {
        // 1. Create the JSON payload matching your working Postman example
        JSONObject root = new JSONObject();
        try {
            root.put("from", "en");
            root.put("to", "ro");

            // This specific endpoint (/json) translates objects inside a "json" field
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("my_text", text);
            
            root.put("json", jsonObject);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        // 2. Build the RequestBody
        MediaType mediaType = MediaType.parse("application/json; charset=utf-8");
        RequestBody body = RequestBody.create(mediaType, root.toString());

        // 3. Build the Request
        Request request = new Request.Builder()
                .url(API_URL)
                .post(body)
                .addHeader("x-rapidapi-key", API_KEY)
                .addHeader("x-rapidapi-host", API_HOST)
                .addHeader("Content-Type", "application/json")
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                Log.e("MainActivity", "Network Error: " + e.getMessage());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                final String responseData = response.body().string();
                if (response.isSuccessful()) {
                    runOnUiThread(() -> {
                        try {
                            JSONObject resultJson = new JSONObject(responseData);
                            // The response usually mirrors the input structure inside a "trans" field
                            if (resultJson.has("trans")) {
                                JSONObject trans = resultJson.getJSONObject("trans");
                                if (trans.has("my_text")) {
                                    resultText.setText(trans.getString("my_text"));
                                } else {
                                    resultText.setText(responseData);
                                }
                            } else {
                                resultText.setText(responseData);
                            }
                        } catch (JSONException e) {
                            resultText.setText(responseData);
                        }
                    });
                } else {
                    Log.e("MainActivity", "Server Error " + response.code() + ": " + responseData);
                    runOnUiThread(() -> resultText.setText("Error: " + response.code()));
                }
            }
        });
    }
}
