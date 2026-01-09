package accounting.globalwebsolution.biz.gwsaccounting;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;

public class MainActivity extends AppCompatActivity {

    private EditText editTextDbLevel;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textNoiseSafeResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextDbLevel = findViewById(R.id.editTextDbLevel);
        btnCalculate = findViewById(R.id.btnCalculateNoiseSafe);
        btnCopy = findViewById(R.id.btnCopyNoiseSafe);
        btnShare = findViewById(R.id.btnShareNoiseSafe);
        btnReset = findViewById(R.id.btnResetNoiseSafe);
        resultCard = findViewById(R.id.resultCardNoiseSafe);
        textNoiseSafeResult = findViewById(R.id.textNoiseSafeResult);

        resultCard.setVisibility(View.VISIBLE);
        textNoiseSafeResult.setText("Safe exposure time will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(v -> calculateNoiseSafe());
        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateNoiseSafe() {
        String dbStr = editTextDbLevel.getText().toString().trim();

        if (dbStr.isEmpty()) {
            resultText = "Please enter dB value.";
            textNoiseSafeResult.setText(resultText);
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
            return;
        }

        try {
            float dB = Float.parseFloat(dbStr);

            if (dB < 70 || dB > 130) {
                resultText = "Enter a realistic dB value (70–130).";
            } else {
                double t = 8.0; // hours at 85 dB (reference standard)
                double safeHours;
                if (dB <= 85) {
                    safeHours = t; // 8+ hours is safe
                } else {
                    // NIOSH: every +3 dB, half the time. t = 8 * 2^((85-dB)/3)
                    safeHours = t * Math.pow(0.5, (dB - 85) / 3.0);
                }

                if (safeHours < 0.01) {
                    resultText = "Safe Exposure Time: <1 min (hazardous!)";
                } else if (safeHours < 1.0 / 60.0) {
                    int minutes = (int)(safeHours * 60);
                    resultText = "Safe Exposure Time: " + (minutes == 0 ? "<1 min" : minutes + " min");
                } else if (safeHours < 1) {
                    int minutes = (int)(safeHours * 60);
                    resultText = "Safe Exposure Time: " + minutes + " min";
                } else {
                    int hours = (int) safeHours;
                    int minutes = (int) ((safeHours - hours) * 60);
                    resultText = "Safe Exposure Time: " + hours + " h " + minutes + " min";
                }
            }

            textNoiseSafeResult.setText(resultText);
            btnCopy.setVisibility(resultText.startsWith("Safe Exposure Time:") ? View.VISIBLE : View.GONE);
            btnShare.setVisibility(resultText.startsWith("Safe Exposure Time:") ? View.VISIBLE : View.GONE);

        } catch (NumberFormatException e) {
            resultText = "Please enter a valid number.";
            textNoiseSafeResult.setText(resultText);
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
        }
    }

    private void copyResult() {
        if (resultText.isEmpty() || !resultText.startsWith("Safe Exposure Time:")) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("NoiseSafe Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty() || !resultText.startsWith("Safe Exposure Time:")) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextDbLevel.setText("");
        resultText = "";
        textNoiseSafeResult.setText("Safe exposure time will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}