package com.example.phone_calendar;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class NoteEditActivity extends AppCompatActivity {

    public static final String EXTRA_NOTE = "extra_note";
    public static final String EXTRA_TODAY_ISO_DAY = "extra_today_iso_day";

    private static final String[] DAY_NAMES = {
            "Понеделник", "Вторник", "Сряда", "Четвъртък", "Петък", "Събота", "Неделя"
    };

    private Spinner spinnerDay;
    private Spinner spinnerHour;
    private Spinner spinnerMinute;
    private EditText editTitle;
    private EditText editDescription;

    private List<Integer> availableDays;
    private Note editedNote;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_note_edit);

        TextView screenTitle = findViewById(R.id.text_edit_screen_title);
        spinnerDay = findViewById(R.id.spinner_day);
        spinnerHour = findViewById(R.id.spinner_hour);
        spinnerMinute = findViewById(R.id.spinner_minute);
        editTitle = findViewById(R.id.edit_title);
        editDescription = findViewById(R.id.edit_description);
        Button buttonSave = findViewById(R.id.button_save);
        Button buttonCancel = findViewById(R.id.button_cancel);

        int todayIsoDay = getIntent().getIntExtra(EXTRA_TODAY_ISO_DAY, 1);
        editedNote = (Note) getIntent().getSerializableExtra(EXTRA_NOTE);

        setupDaySpinner(todayIsoDay);
        setupHourSpinner();
        setupMinuteSpinner();

        if (editedNote != null) {
            screenTitle.setText("Редакция на бележка");
            fillFieldsFromNote(editedNote);
        }

        buttonSave.setOnClickListener(v -> onSaveClicked());
        buttonCancel.setOnClickListener(v -> {
            setResult(RESULT_CANCELED);
            finish();
        });
    }

    private void setupDaySpinner(int todayIsoDay) {
        availableDays = new ArrayList<>();
        for (int day = todayIsoDay; day <= 7; day++) {
            availableDays.add(day);
        }
        if (editedNote != null && !availableDays.contains(editedNote.getDayOfWeek())) {
            availableDays.add(0, editedNote.getDayOfWeek());
        }

        List<String> dayLabels = new ArrayList<>();
        for (int day : availableDays) {
            dayLabels.add(DAY_NAMES[day - 1]);
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, dayLabels);
        spinnerDay.setAdapter(adapter);
    }

    private void setupHourSpinner() {
        List<String> hours = new ArrayList<>();
        for (int hour = 0; hour < 24; hour++) {
            hours.add(String.format(Locale.getDefault(), "%02d", hour));
        }
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, hours);
        spinnerHour.setAdapter(adapter);
    }

    private void setupMinuteSpinner() {
        List<String> minutes = new ArrayList<>();
        minutes.add("00");
        minutes.add("15");
        minutes.add("30");
        minutes.add("45");
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, minutes);
        spinnerMinute.setAdapter(adapter);
    }

    private void fillFieldsFromNote(Note note) {
        int dayIndex = availableDays.indexOf(note.getDayOfWeek());
        if (dayIndex >= 0) {
            spinnerDay.setSelection(dayIndex);
        }
        spinnerHour.setSelection(note.getHour());

        int minuteIndex = note.getMinute() / 15;
        if (minuteIndex >= 0 && minuteIndex < 4) {
            spinnerMinute.setSelection(minuteIndex);
        }

        editTitle.setText(note.getTitle());
        editDescription.setText(note.getDescription());
    }

    private void onSaveClicked() {
        String title = editTitle.getText().toString().trim();
        String description = editDescription.getText().toString().trim();

        if (title.isEmpty()) {
            Toast.makeText(this, "Въведете заглавие на бележката", Toast.LENGTH_SHORT).show();
            return;
        }

        int dayOfWeek = availableDays.get(spinnerDay.getSelectedItemPosition());
        int hour = spinnerHour.getSelectedItemPosition();
        int minute = spinnerMinute.getSelectedItemPosition() * 15;

        int id = editedNote != null ? editedNote.getId() : -1;
        boolean done = editedNote != null && editedNote.isDone();

        Note resultNote = new Note(id, dayOfWeek, hour, minute, title, description, done);

        Intent resultIntent = new Intent();
        resultIntent.putExtra(EXTRA_NOTE, resultNote);
        setResult(RESULT_OK, resultIntent);
        finish();
    }
}
