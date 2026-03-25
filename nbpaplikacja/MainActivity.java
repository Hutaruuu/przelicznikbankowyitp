package com.example.nbpaplikacja;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    Spinner spinner;
    TextView wynikText;
    TextView dataText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        spinner = findViewById(R.id.danawaluta);
        Button button = findViewById(R.id.button);
        EditText kwotaInput = findViewById(R.id.kwotainput);
        wynikText = findViewById(R.id.wynikText);
        dataText = findViewById(R.id.dataText);

        ArrayList<String> list = new ArrayList<>();

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                list
        );

        spinner.setAdapter(adapter);

        requestBuilder rq1 = new requestBuilder(list, adapter, dataText);
        rq1.sendrequest();

        button.setOnClickListener(v -> {

            String waluta = spinner.getSelectedItem().toString();
            String tekst = kwotaInput.getText().toString();

            if (tekst.isEmpty()) {
                wynikText.setText("Wpisz kwotę!");
                return;
            }

            double kwota = Double.parseDouble(tekst);

            rq1.getValueOfData(waluta, value -> {

                obliczanie ob = new obliczanie();
                double wynik = ob.oblicz(kwota, value);

                wynikText.setText("To będzie: " + wynik + " " + waluta);

            });

        });
    }
}