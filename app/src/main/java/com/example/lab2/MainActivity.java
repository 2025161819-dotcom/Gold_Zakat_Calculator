package com.example.lab2;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private EditText etWeight, etGoldValue;
    private RadioGroup rgType;
    private TextView tvTotalValue, tvZakatPayable, tvTotalZakat;
    private Button btnCalculate, btnReset;
    private Toolbar toolbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize UI components
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(R.string.app_name);
        }

        etWeight = findViewById(R.id.etWeight);
        etGoldValue = findViewById(R.id.etGoldValue);
        rgType = findViewById(R.id.rgType);
        tvTotalValue = findViewById(R.id.tvTotalValue);
        tvZakatPayable = findViewById(R.id.tvZakatPayable);
        tvTotalZakat = findViewById(R.id.tvTotalZakat);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnReset = findViewById(R.id.btnReset);

        btnCalculate.setOnClickListener(v -> calculateZakat());

        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateZakat() {
        String weightStr = etWeight.getText().toString().trim();
        String goldValueStr = etGoldValue.getText().toString().trim();

        if (weightStr.isEmpty() || goldValueStr.isEmpty()) {
            Toast.makeText(this, R.string.error_input, Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double weight = Double.parseDouble(weightStr);
            double valuePerGram = Double.parseDouble(goldValueStr);

            if (weight <= 0 || valuePerGram <= 0) {
                Toast.makeText(this, R.string.error_input, Toast.LENGTH_SHORT).show();
                return;
            }

            int selectedId = rgType.getCheckedRadioButtonId();
            double X = (selectedId == R.id.rbKeep) ? 85 : 200;

            // i. Total value of the gold: weight * value
            double totalValue = weight * valuePerGram;

            // ii. Total gold value that is zakat payable: (weight - X) * value
            double urufWeight = Math.max(0, weight - X);
            double zakatPayableValue = urufWeight * valuePerGram;

            // iii. The total zakat: 2.5% * zakat payable value
            double totalZakat = zakatPayableValue * 0.025;

            // Display results
            tvTotalValue.setText(getString(R.string.total_value_label, totalValue));
            tvZakatPayable.setText(getString(R.string.zakat_payable_label, zakatPayableValue));
            tvTotalZakat.setText(getString(R.string.total_zakat_label, totalZakat));

        } catch (NumberFormatException e) {
            Toast.makeText(this, R.string.error_input, Toast.LENGTH_SHORT).show();
        }
    }

    private void resetFields() {
        etWeight.setText("");
        etGoldValue.setText("");
        rgType.check(R.id.rbKeep);
        tvTotalValue.setText(getString(R.string.total_value_label, 0.0));
        tvZakatPayable.setText(getString(R.string.zakat_payable_label, 0.0));
        tvTotalZakat.setText(getString(R.string.total_zakat_label, 0.0));
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.share) {
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_TEXT, getString(R.string.share_text));
            startActivity(Intent.createChooser(shareIntent, "Share via"));
            return true;
        } else if (id == R.id.about) {
            Intent intent = new Intent(this, AboutActivity.class);
            startActivity(intent);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
