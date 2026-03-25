package com.example.nbpaplikacja;

import org.json.JSONArray;
import org.json.JSONObject;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import android.os.Handler;
import android.os.Looper;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import java.util.ArrayList;

public class requestBuilder {

    public interface ValueCallback {
        void onResult(double value);
    }

    public ArrayList<String> list;
    private ArrayAdapter<String> adapter;
    private TextView dataText;

    public requestBuilder(ArrayList<String> list, ArrayAdapter<String> adapter, TextView dataText) {
        this.list = list;
        this.adapter = adapter;
        this.dataText = dataText;
    }

    private final OkHttpClient client = new OkHttpClient();

    public void sendrequest() {
        new Thread(() -> {

            Request request = new Request.Builder()
                    .url("https://api.nbp.pl/api/exchangerates/tables/A/?format=json")
                    .get()
                    .build();

            try (Response response = client.newCall(request).execute()) {

                String responseData = response.body().string();

                JSONArray jsonArray = new JSONArray(responseData);
                JSONObject table = jsonArray.getJSONObject(0);

                String data = table.getString("effectiveDate");

                JSONArray rates = table.getJSONArray("rates");

                list.clear();

                for (int i = 0; i < rates.length(); i++) {
                    JSONObject rate = rates.getJSONObject(i);
                    String code = rate.getString("code");
                    list.add(code);
                }

                new Handler(Looper.getMainLooper()).post(() -> {
                    adapter.notifyDataSetChanged();
                    dataText.setText("Data kursu: " + data);
                });

            } catch (Exception e) {
                e.printStackTrace();
            }

        }).start();
    }

    public void getValueOfData(String dane, ValueCallback callback) {

        new Thread(() -> {

            Request request = new Request.Builder()
                    .url("https://api.nbp.pl/api/exchangerates/tables/A/?format=json")
                    .get()
                    .build();

            try (Response response = client.newCall(request).execute()) {

                String responseData = response.body().string();

                JSONArray jsonArray = new JSONArray(responseData);
                JSONObject table = jsonArray.getJSONObject(0);
                JSONArray rates = table.getJSONArray("rates");

                double wynik = 0;

                for (int i = 0; i < rates.length(); i++) {
                    JSONObject rate = rates.getJSONObject(i);
                    String code = rate.getString("code");

                    if (code.equals(dane)) {
                        wynik = rate.getDouble("mid");
                        break;
                    }
                }

                double finalWynik = wynik;

                new Handler(Looper.getMainLooper()).post(() -> {
                    callback.onResult(finalWynik);
                });

            } catch (Exception e) {
                e.printStackTrace();
            }

        }).start();
    }
}