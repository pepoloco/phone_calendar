package com.example.phone_calendar;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private static final String[] DAY_NAMES = {
            "Понеделник", "Вторник", "Сряда", "Четвъртък", "Петък", "Събота", "Неделя"
    };

    private TextView textCurrentDate;
    private ListView listNotes;
    private NoteAdapter adapter;

    private List<Note> allNotes;
    private List<Note> visibleNotes;
    private int currentIsoDay;

    private ActivityResultLauncher<Intent> editLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        textCurrentDate = findViewById(R.id.text_current_date);
        listNotes = findViewById(R.id.list_notes);
        Button buttonAdd = findViewById(R.id.button_add);
        Button buttonEdit = findViewById(R.id.button_edit);
        Button buttonDelete = findViewById(R.id.button_delete);

        editLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                Note savedNote = (Note) result.getData().getSerializableExtra(NoteEditActivity.EXTRA_NOTE);
                onNoteSaved(savedNote);
            }
        });

        currentIsoDay = isoDayOfWeek(Calendar.getInstance());

        SimpleDateFormat dateFormat = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());
        String todayText = "Днес е " + DAY_NAMES[currentIsoDay - 1] + ", " + dateFormat.format(new Date());
        textCurrentDate.setText(todayText);

        allNotes = NoteStorage.loadNotes(this);
        visibleNotes = new ArrayList<>();
        adapter = new NoteAdapter(this, visibleNotes,
                (note, checked) -> NoteStorage.saveNotes(this, allNotes),
                position -> adapter.setSelectedPosition(position));
        listNotes.setAdapter(adapter);

        buttonAdd.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, NoteEditActivity.class);
            intent.putExtra(NoteEditActivity.EXTRA_TODAY_ISO_DAY, currentIsoDay);
            editLauncher.launch(intent);
        });

        buttonEdit.setOnClickListener(v -> {
            int position = adapter.getSelectedPosition();
            if (position < 0 || position >= visibleNotes.size()) {
                Toast.makeText(this, "Изберете бележка от списъка", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent intent = new Intent(MainActivity.this, NoteEditActivity.class);
            intent.putExtra(NoteEditActivity.EXTRA_TODAY_ISO_DAY, currentIsoDay);
            intent.putExtra(NoteEditActivity.EXTRA_NOTE, visibleNotes.get(position));
            editLauncher.launch(intent);
        });

        buttonDelete.setOnClickListener(v -> {
            int position = adapter.getSelectedPosition();
            if (position < 0 || position >= visibleNotes.size()) {
                Toast.makeText(this, "Изберете бележка от списъка", Toast.LENGTH_SHORT).show();
                return;
            }
            Note noteToDelete = visibleNotes.get(position);
            boolean removed = false;
            for (int i = 0; i < allNotes.size(); i++) {
                if (allNotes.get(i).getId() == noteToDelete.getId()) {
                    allNotes.remove(i);
                    removed = true;
                    break;
                }
            }
            NoteStorage.saveNotes(this, allNotes);
            adapter.setSelectedPosition(-1);
            refreshVisibleNotes();
            Toast.makeText(this, removed ? "Бележката е изтрита" : "Бележката не беше намерена", Toast.LENGTH_SHORT).show();
        });

        refreshVisibleNotes();
    }

    private void onNoteSaved(Note savedNote) {
        if (savedNote == null) {
            return;
        }
        if (savedNote.getId() == -1) {
            savedNote.setId(NoteStorage.nextId(allNotes));
            allNotes.add(savedNote);
        } else {
            for (int i = 0; i < allNotes.size(); i++) {
                if (allNotes.get(i).getId() == savedNote.getId()) {
                    allNotes.set(i, savedNote);
                    break;
                }
            }
        }
        NoteStorage.saveNotes(this, allNotes);
        adapter.setSelectedPosition(-1);
        refreshVisibleNotes();
    }

    // Бележки от текущия ден до края на седмицата.
    private void refreshVisibleNotes() {
        visibleNotes.clear();
        for (Note note : allNotes) {
            if (note.getDayOfWeek() >= currentIsoDay) {
                visibleNotes.add(note);
            }
        }
        Collections.sort(visibleNotes, new Comparator<Note>() {
            @Override
            public int compare(Note first, Note second) {
                if (first.getDayOfWeek() != second.getDayOfWeek()) {
                    return first.getDayOfWeek() - second.getDayOfWeek();
                }
                if (first.getHour() != second.getHour()) {
                    return first.getHour() - second.getHour();
                }
                return first.getMinute() - second.getMinute();
            }
        });
        adapter.notifyDataSetChanged();
    }

    private static int isoDayOfWeek(Calendar calendar) {
        int calendarDay = calendar.get(Calendar.DAY_OF_WEEK); // неделя = 1
        return ((calendarDay + 5) % 7) + 1; // понеделник = 1
    }
}
