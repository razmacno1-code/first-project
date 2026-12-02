package com.example.myapplication;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class detailsScreenEdit extends AppCompatActivity {

    private EditText etEditFirstName, etEditLastName;
    private RadioGroup radioGroupGradesEdit;
    private Spinner spinnerMajorEdit;
    private CheckBox cbNotificationsEdit;
    private Button btnSave, btnCancel;

    private SharedPreferences sharedPreferences;
    private static final String PREF_NAME = "StudentPrefs";
    private static final String KEY_STUDENT_DATA = "saved_student_data";

    // מפתחות לשמירת השדות בנפרד
    private static final String KEY_FIRST_NAME = "key_first_name";
    private static final String KEY_LAST_NAME = "key_last_name";
    private static final String KEY_NOTIFICATIONS = "key_notifications";
    private static final String KEY_GRADE = "key_grade";
    private static final String KEY_MAJOR = "key_major";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.details_screen_edit);

        etEditFirstName = findViewById(R.id.etEditFirstName);
        etEditLastName = findViewById(R.id.etEditLastName);
        radioGroupGradesEdit = findViewById(R.id.radioGroupGradesEdit);
        spinnerMajorEdit = findViewById(R.id.spinnerMajorEdit);
        cbNotificationsEdit = findViewById(R.id.cbNotificationsEdit);
        btnSave = findViewById(R.id.btnSave);
        btnCancel = findViewById(R.id.btnCancel);

        sharedPreferences = getSharedPreferences(PREF_NAME, MODE_PRIVATE);

        initSpinner();

        // טעינת כל הפרטים הקיימים לתוך השדות (כולל כיתה ומגמה)
        loadExistingDataToFields();

        // כפתור ביטול - סוגר את המסך בלי לשמור כלום
        btnCancel.setOnClickListener(v -> {
            setResult(RESULT_CANCELED);
            finish();
        });

        // כפתור שמירה - בודק תקינות, שומר ומעדכן את המסך הקודם
        btnSave.setOnClickListener(v -> validateAndSave());
    }

    private void initSpinner() {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this,
                R.array.major_spinner,
                android.R.layout.simple_spinner_item
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMajorEdit.setAdapter(adapter);
    }

    private void loadExistingDataToFields() {
        // 1. טעינת טקסטים ותיבות סימון
        String savedFirstName = sharedPreferences.getString(KEY_FIRST_NAME, "");
        String savedLastName = sharedPreferences.getString(KEY_LAST_NAME, "");
        boolean savedNotifications = sharedPreferences.getBoolean(KEY_NOTIFICATIONS, false);

        etEditFirstName.setText(savedFirstName);
        etEditLastName.setText(savedLastName);
        cbNotificationsEdit.setChecked(savedNotifications);

        // 2. טעינת כיתה (סימון ה-RadioButton המתאים)
        String savedGrade = sharedPreferences.getString(KEY_GRADE, "");
        for (int i = 0; i < radioGroupGradesEdit.getChildCount(); i++) {
            RadioButton rb = (RadioButton) radioGroupGradesEdit.getChildAt(i);
            if (rb.getText().toString().equals(savedGrade)) {
                rb.setChecked(true);
                break;
            }
        }

        // 3. טעינת מגמה (בחירת האינדקס המתאים ב-Spinner)
        String savedMajor = sharedPreferences.getString(KEY_MAJOR, "");
        ArrayAdapter<CharSequence> adapter = (ArrayAdapter<CharSequence>) spinnerMajorEdit.getAdapter();
        if (adapter != null) {
            int spinnerPosition = adapter.getPosition(savedMajor);
            if (spinnerPosition >= 0) {
                spinnerMajorEdit.setSelection(spinnerPosition);
            }
        }
    }

    private void validateAndSave() {
        String firstName = etEditFirstName.getText().toString().trim();
        String lastName = etEditLastName.getText().toString().trim();

        // בדיקת שגיאות צמודות לשדה (setError)
        if (firstName.isEmpty()) {
            etEditFirstName.setError(getString(R.string.error_edit_first_name));
            etEditFirstName.requestFocus();
            return;
        }

        if (lastName.isEmpty()) {
            etEditLastName.setError(getString(R.string.error_edit_last_name));
            etEditLastName.requestFocus();
            return;
        }

        int selectedGradeId = radioGroupGradesEdit.getCheckedRadioButtonId();
        String grade = getString(R.string.default_grade_not_selected);
        if (selectedGradeId != -1) {
            RadioButton rb = findViewById(selectedGradeId);
            grade = rb.getText().toString();
        }

        String major = spinnerMajorEdit.getSelectedItem().toString();
        if (spinnerMajorEdit.getSelectedItemPosition() == 0) {
            Toast.makeText(this, getString(R.string.error_major), Toast.LENGTH_SHORT).show();
            spinnerMajorEdit.requestFocus();
            return;
        }

        boolean notifications = cbNotificationsEdit.isChecked();

        // בניית המחרוזת המעודכנת להצגה
        String updatedDetails = getString(R.string.label_first_name) + firstName + "\n" +
                getString(R.string.label_last_name) + lastName + "\n" +
                getString(R.string.label_grade) + grade + "\n" +
                getString(R.string.label_major) + major + "\n" +
                getString(R.string.label_notifications) + (notifications ? getString(R.string.yes_text) : getString(R.string.no_text));

        // שמירה ב-SharedPreferences (גם הטקסט וגם השדות הנפרדים לעדכון הבא)
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(KEY_STUDENT_DATA, updatedDetails);
        editor.putString(KEY_FIRST_NAME, firstName);
        editor.putString(KEY_LAST_NAME, lastName);
        editor.putBoolean(KEY_NOTIFICATIONS, notifications);
        editor.putString(KEY_GRADE, grade);
        editor.putString(KEY_MAJOR, major);
        editor.apply();

        // החזרת תוצאה תקינה למסך הפרטים
        setResult(RESULT_OK);
        finish();
    }
}