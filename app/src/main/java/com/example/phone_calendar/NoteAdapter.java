package com.example.phone_calendar;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.List;
import java.util.Locale;

public class NoteAdapter extends BaseAdapter {

    public interface OnNoteCheckedListener {
        void onNoteChecked(Note note, boolean checked);
    }

    public interface OnNoteClickListener {
        void onNoteClick(int position);
    }

    private static final String[] DAY_NAMES = {
            "Понеделник", "Вторник", "Сряда", "Четвъртък", "Петък", "Събота", "Неделя"
    };

    private final Context context;
    private final List<Note> notes;
    private final OnNoteCheckedListener checkedListener;
    private final OnNoteClickListener clickListener;
    private int selectedPosition = -1;

    public NoteAdapter(Context context, List<Note> notes, OnNoteCheckedListener checkedListener, OnNoteClickListener clickListener) {
        this.context = context;
        this.notes = notes;
        this.checkedListener = checkedListener;
        this.clickListener = clickListener;
    }

    public void setSelectedPosition(int position) {
        this.selectedPosition = position;
        notifyDataSetChanged();
    }

    public int getSelectedPosition() {
        return selectedPosition;
    }

    @Override
    public int getCount() {
        return notes.size();
    }

    @Override
    public Note getItem(int position) {
        return notes.get(position);
    }

    @Override
    public long getItemId(int position) {
        return notes.get(position).getId();
    }

    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        View view = convertView;
        if (view == null) {
            view = LayoutInflater.from(context).inflate(R.layout.list_item_note, parent, false);
        }

        Note note = notes.get(position);

        TextView textDay = view.findViewById(R.id.text_note_day);
        TextView textTitle = view.findViewById(R.id.text_note_title);
        CheckBox checkBoxDone = view.findViewById(R.id.checkbox_done);

        String dayName = DAY_NAMES[note.getDayOfWeek() - 1];
        String time = String.format(Locale.getDefault(), "%02d:%02d", note.getHour(), note.getMinute());
        textDay.setText(dayName + ", " + time);
        textTitle.setText(note.getTitle());

        checkBoxDone.setOnCheckedChangeListener(null);
        checkBoxDone.setChecked(note.isDone());
        checkBoxDone.setOnCheckedChangeListener((buttonView, isChecked) -> {
            note.setDone(isChecked);
            if (checkedListener != null) {
                checkedListener.onNoteChecked(note, isChecked);
            }
            if (clickListener != null) {
                clickListener.onNoteClick(position);
            }
        });

        view.setOnClickListener(v -> {
            if (clickListener != null) {
                clickListener.onNoteClick(position);
            }
        });

        view.setBackgroundColor(position == selectedPosition ? 0xFFD8E8FF : 0x00000000);

        return view;
    }
}
