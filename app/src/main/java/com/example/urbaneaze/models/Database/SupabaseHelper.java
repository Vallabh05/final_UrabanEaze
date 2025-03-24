package com.example.urbaneaze.models.Database;

import okhttp3.*;

import java.io.IOException;

public class SupabaseHelper {

    // database password: DataBase@123

    private static final String SUPABASE_URL = "postgresql://postgres:DataBase%40123@db.emioewngkmxbnylxsaob.supabase.co:5432/postgres";
    private static final String SUPABASE_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImVtaW9ld25na214Ym55bHhzYW9iIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NDI4NDg5NDEsImV4cCI6MjA1ODQyNDk0MX0.qpOpdFxuc-RU0bmDnwGloEjlOTknjCVIaMZv_5lRB_Q";

    private static final OkHttpClient client = new OkHttpClient();

    public static void uploadFile(byte[] fileBytes, String fileName, UploadCallback callback) {
        String uploadUrl = SUPABASE_URL + "/storage/v1/object/announcements/" + fileName;

        RequestBody requestBody = RequestBody.create(fileBytes, MediaType.parse("application/octet-stream"));

        Request request = new Request.Builder()
                .url(uploadUrl)
                .header("Authorization", "Bearer " + SUPABASE_KEY)
                .header("Content-Type", "application/octet-stream")
                .put(requestBody)
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                callback.onFailure(e.getMessage());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful()) {
                    String fileUrl = SUPABASE_URL + "/storage/v1/object/public/announcements/" + fileName;
                    callback.onSuccess(fileUrl);
                } else {
                    callback.onFailure("Upload failed: " + response.message());
                }
            }
        });
    }

    public interface UploadCallback {
        void onSuccess(String fileUrl);
        void onFailure(String errorMessage);
    }
}
