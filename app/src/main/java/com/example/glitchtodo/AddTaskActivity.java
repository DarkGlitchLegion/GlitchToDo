package com.example.glitchtodo;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.glitchtodo.model.Task;
import com.example.glitchtodo.notifications.TaskReminderScheduler;
import com.example.glitchtodo.repository.TaskRepository;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import java.text.DateFormat;
import java.util.Calendar;
import java.util.Date;

public class AddTaskActivity extends AppCompatActivity {
    public static final String EXTRA_TASK_ID = "task_id";
    private TaskRepository repository; private Task current; private Long dueDate, dueDateTime;
    private TextInputEditText title, description; private TextInputLayout titleLayout; private Spinner priority, status; private Button dueButton, timeButton, save;
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state); setContentView(R.layout.activity_add_task);
        repository = new TaskRepository(getApplicationContext());
        title = findViewById(R.id.titleInput); description = findViewById(R.id.descriptionInput); titleLayout = findViewById(R.id.titleLayout);
        priority = findViewById(R.id.prioritySpinner); status = findViewById(R.id.statusSpinner); dueButton = findViewById(R.id.dueDateButton); timeButton = findViewById(R.id.dueTimeButton); save = findViewById(R.id.saveButton);
        setSpinner(priority, R.array.priorities); setSpinner(status, R.array.statuses);
        dueButton.setOnClickListener(v -> pickDate()); dueButton.setOnLongClickListener(v -> { dueDate=null; dueDateTime=null; updateDueLabels(); return true; });
        timeButton.setOnClickListener(v -> pickTime()); findViewById(R.id.cancelButton).setOnClickListener(v -> { setResult(RESULT_CANCELED); finish(); }); save.setOnClickListener(v -> saveTask());
        findViewById(R.id.clearDueButton).setOnClickListener(v -> { dueDate=null; dueDateTime=null; updateDueLabels(); });
        int id = getIntent().getIntExtra(EXTRA_TASK_ID, -1);
        if (id >= 0) { ((TextView)findViewById(R.id.formHeading)).setText(R.string.edit_task); save.setText(R.string.save_changes); repository.getById(id, task -> runOnUiThread(() -> { if (task == null) { Toast.makeText(this, R.string.task_missing, Toast.LENGTH_SHORT).show(); finish(); } else populate(task); })); }
    }
    private void setSpinner(Spinner spinner, int array) { spinner.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, getResources().getStringArray(array))); }
    private void populate(Task task) { current=task; title.setText(task.title); description.setText(task.description); priority.setSelection(indexOf(R.array.priorities, task.priority)); status.setSelection(indexOf(R.array.statuses, task.status)); dueDate=task.dueDate; dueDateTime=task.dueDateTime; updateDueLabels(); }
    private int indexOf(int arrayId, String value) { String[] values=getResources().getStringArray(arrayId); for(int i=0;i<values.length;i++) if(values[i].equalsIgnoreCase(value == null ? "" : value.replace('_',' '))) return i; return 0; }
    private String spinnerValue(Spinner spinner) { return spinner.getSelectedItem().toString().toUpperCase().replace(' ', '_'); }
    private void pickDate() { Calendar c=Calendar.getInstance(); if(dueDate!=null)c.setTimeInMillis(dueDate); new DatePickerDialog(this,(view,y,m,d)->{ Calendar selected=Calendar.getInstance(); selected.set(y,m,d,0,0,0); selected.set(Calendar.MILLISECOND,0); dueDate=selected.getTimeInMillis(); if(dueDateTime!=null){Calendar time=Calendar.getInstance();time.setTimeInMillis(dueDateTime);selected.set(Calendar.HOUR_OF_DAY,time.get(Calendar.HOUR_OF_DAY));selected.set(Calendar.MINUTE,time.get(Calendar.MINUTE));dueDateTime=selected.getTimeInMillis();} updateDueLabels(); },c.get(Calendar.YEAR),c.get(Calendar.MONTH),c.get(Calendar.DAY_OF_MONTH)).show(); }
    private void pickTime() { if(dueDate==null){ Toast.makeText(this,R.string.select_date_first,Toast.LENGTH_SHORT).show(); return; } Calendar c=Calendar.getInstance(); if(dueDateTime!=null)c.setTimeInMillis(dueDateTime); new TimePickerDialog(this,(view,hour,minute)->{Calendar value=Calendar.getInstance();value.setTimeInMillis(dueDate);value.set(Calendar.HOUR_OF_DAY,hour);value.set(Calendar.MINUTE,minute);dueDateTime=value.getTimeInMillis();updateDueLabels();},c.get(Calendar.HOUR_OF_DAY),c.get(Calendar.MINUTE),false).show(); }
    private void updateDueLabels() {
        dueButton.setText(dueDate == null ? getString(R.string.choose_due_date) : getString(R.string.due_date_value, DateFormat.getDateInstance(DateFormat.MEDIUM).format(new Date(dueDate))));
        timeButton.setText(dueDateTime == null ? getString(R.string.choose_due_time) : DateFormat.getTimeInstance(DateFormat.SHORT).format(new Date(dueDateTime)));
    }
    private void saveTask() {
        String name=title.getText()==null?"":title.getText().toString().trim();
        if(name.isEmpty()){ titleLayout.setError(getString(R.string.title_error)); title.requestFocus(); return; }
        titleLayout.setError(null); save.setEnabled(false);
        long now=System.currentTimeMillis(); String desc=description.getText()==null?"":description.getText().toString().trim();
        if(current==null) { Task task=new Task(name,desc,spinnerValue(status),spinnerValue(priority),dueDate,now,now); task.dueDateTime=dueDateTime; repository.insert(task,id->{ task.id=id.intValue(); TaskReminderScheduler.schedule(getApplicationContext(),task); runOnUiThread(()->{ setResult(RESULT_OK); finish(); }); }); }
        else { current.title=name; current.description=desc; current.status=spinnerValue(status); current.priority=spinnerValue(priority); current.dueDate=dueDate; current.dueDateTime=dueDateTime; current.updatedAt=now; repository.update(current,()->{TaskReminderScheduler.schedule(getApplicationContext(),current);runOnUiThread(()->{setResult(RESULT_OK);finish();});}); }
    }
}
