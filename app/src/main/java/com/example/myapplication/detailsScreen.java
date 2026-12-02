package com.example.myapplication;

import android.content.Intent;
import android.net.Uri;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class detailsScreen extends AppCompatActivity {

    private TextView tvDetailsCard;
    private Button btnEdit;
    private SharedPreferences sharedPreferences;
    private static final String PREF_NAME = "StudentPrefs";
    private static final String KEY_STUDENT_DATA = "saved_student_data";

    // הוסף את זה למעלה במחלקה (יחד עם שאר המשתנים הגלובליים)
    private final ActivityResultLauncher<Intent> editLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK) {
                    loadAndDisplayData(); // מרענן את הנתונים במסך הקיים
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.details_screen);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        tvDetailsCard = findViewById(R.id.tvDetailsCard);
        btnEdit = findViewById(R.id.btnEdit);
        Button btnEmail = findViewById(R.id.btnEmail);
        Button btnShare = findViewById(R.id.btnShare);
        sharedPreferences = getSharedPreferences(PREF_NAME, MODE_PRIVATE);
        btnEmail.setOnClickListener(v -> sendEmail());
        btnShare.setOnClickListener(v -> shareDetails());

        loadAndDisplayData();

        // מעבר למסך העריכה detailsScreenEdit בלחיצה על Edit
        btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(detailsScreen.this, detailsScreenEdit.class);
            editLauncher.launch(intent);

        }


        );







    }

    private void loadAndDisplayData() {
        String defaultMsg = getString(R.string.no_data_available);
        String savedData = sharedPreferences.getString(KEY_STUDENT_DATA, defaultMsg);
        tvDetailsCard.setText(savedData);
    }

    private void sendEmail() {
        String studentDetails = tvDetailsCard.getText().toString();

        Intent emailIntent = new Intent(Intent.ACTION_SENDTO);
        emailIntent.setData(Uri.parse("mailto:"));
        emailIntent.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.email_subject));
        emailIntent.putExtra(Intent.EXTRA_TEXT, studentDetails);

        try {
            startActivity(emailIntent);
        } catch (Exception e) {
            Toast.makeText(this, getString(R.string.no_email_app), Toast.LENGTH_SHORT).show();
        }
    }

    private void shareDetails() {
        String studentDetails = tvDetailsCard.getText().toString();
        String shareText = String.format(getString(R.string.share_details_template), studentDetails);

        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, shareText);

        Intent chooser = Intent.createChooser(shareIntent, null);
        try {
            startActivity(chooser);
        } catch (Exception e) {
            Toast.makeText(this, getString(R.string.no_share_app), Toast.LENGTH_SHORT).show();
        }
    }
}