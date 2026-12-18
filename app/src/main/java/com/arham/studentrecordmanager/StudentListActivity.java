package com.arham.studentrecordmanager;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FieldPath;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

/** Reads every document in "students" and shows ID, name, and section. */
public class StudentListActivity extends AppCompatActivity {

    private ListView listView;
    private TextView tvStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_list);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        listView = findViewById(R.id.listStudents);
        tvStatus = findViewById(R.id.tvStatus);
        loadStudents();
    }

    private void loadStudents() {
        FirebaseFirestore.getInstance()
                .collection("students")
                .orderBy(FieldPath.documentId())
                .get()
                .addOnSuccessListener(snapshot -> {
                    if (snapshot.isEmpty()) {
                        tvStatus.setText(R.string.msg_empty);
                        tvStatus.setVisibility(View.VISIBLE);
                        return;
                    }
                    List<String[]> rows = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : snapshot) {
                        String name = doc.getString("name");
                        String section = doc.getString("section");
                        rows.add(new String[]{
                                doc.getId(),
                                "Name: " + (name == null ? "-" : name)
                                        + "\nSection: " + (section == null ? "-" : section)
                        });
                    }
                    tvStatus.setVisibility(View.GONE);
                    listView.setAdapter(new StudentAdapter(rows));
                })
                .addOnFailureListener(e -> {
                    tvStatus.setText(getString(R.string.msg_read_failed, e.getMessage()));
                    tvStatus.setVisibility(View.VISIBLE);
                });
    }

    private class StudentAdapter extends ArrayAdapter<String[]> {
        StudentAdapter(List<String[]> rows) {
            super(StudentListActivity.this, R.layout.item_student, rows);
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            View view = convertView != null ? convertView
                    : getLayoutInflater().inflate(R.layout.item_student, parent, false);
            String[] row = getItem(position);
            ((TextView) view.findViewById(R.id.tvId)).setText(row[0]);
            ((TextView) view.findViewById(R.id.tvDetails)).setText(row[1]);
            return view;
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
