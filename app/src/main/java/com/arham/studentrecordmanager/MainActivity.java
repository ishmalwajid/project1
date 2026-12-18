package com.arham.studentrecordmanager;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/** Input screen for creating sequentially numbered student records. */
public class MainActivity extends AppCompatActivity {

    private static final String STUDENTS = "students";
    private static final String COUNTERS = "counters";
    private static final String COUNTER_DOC = "studentCounter";
    private static final String NEXT = "next";

    private EditText etName;
    private EditText etSection;
    private Button btnSave;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = FirebaseFirestore.getInstance();
        etName = findViewById(R.id.etName);
        etSection = findViewById(R.id.etSection);
        btnSave = findViewById(R.id.btnSave);
        Button btnView = findViewById(R.id.btnView);

        btnSave.setOnClickListener(v -> saveStudent());
        btnView.setOnClickListener(v ->
                startActivity(new Intent(this, StudentListActivity.class)));
    }

    private void saveStudent() {
        final String name = etName.getText().toString().trim();
        final String section = etSection.getText().toString().trim();

        boolean valid = true;
        if (name.isEmpty()) {
            etName.setError(getString(R.string.err_name));
            valid = false;
        }
        if (section.isEmpty()) {
            etSection.setError(getString(R.string.err_section));
            valid = false;
        }
        if (!valid) {
            Toast.makeText(this, R.string.msg_validation, Toast.LENGTH_SHORT).show();
            return;
        }

        btnSave.setEnabled(false);
        final DocumentReference counterRef =
                db.collection(COUNTERS).document(COUNTER_DOC);

        db.runTransaction(transaction -> {
            DocumentSnapshot counterSnap = transaction.get(counterRef);
            Long stored = counterSnap.exists() ? counterSnap.getLong(NEXT) : null;
            long next = stored == null ? 1L : stored;

            String id = String.format(Locale.US, "Student-%02d", next);
            DocumentReference studentRef = db.collection(STUDENTS).document(id);
            if (transaction.get(studentRef).exists()) {
                throw new FirebaseFirestoreException(
                        "Document " + id + " already exists",
                        FirebaseFirestoreException.Code.ABORTED);
            }

            Map<String, Object> student = new HashMap<>();
            student.put("name", name);
            student.put("section", section);
            transaction.set(studentRef, student);

            Map<String, Object> counter = new HashMap<>();
            counter.put(NEXT, next + 1);
            transaction.set(counterRef, counter);
            return id;
        }).addOnSuccessListener(id -> {
            btnSave.setEnabled(true);
            Toast.makeText(this, getString(R.string.msg_saved, id), Toast.LENGTH_LONG).show();
            etName.setText("");
            etSection.setText("");
            etName.setError(null);
            etSection.setError(null);
            etName.requestFocus();
        }).addOnFailureListener(e -> {
            btnSave.setEnabled(true);
            Toast.makeText(this, getString(R.string.msg_save_failed, e.getMessage()),
                    Toast.LENGTH_LONG).show();
        });
    }
}
