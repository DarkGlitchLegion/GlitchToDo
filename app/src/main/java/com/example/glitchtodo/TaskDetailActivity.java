package com.example.glitchtodo;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.example.glitchtodo.model.Task;
import com.example.glitchtodo.notifications.TaskReminderScheduler;
import com.example.glitchtodo.repository.TaskRepository;
import com.google.android.material.button.MaterialButton;
import java.text.DateFormat;
import java.util.Date;

public class TaskDetailActivity extends AppCompatActivity {
    public static final String EXTRA_TASK_ID="task_id"; private TaskRepository repository; private Task task; private Spinner statusSpinner;
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state); setContentView(R.layout.activity_task_detail); repository=new TaskRepository(getApplicationContext());
        statusSpinner=findViewById(R.id.detailStatusSpinner); statusSpinner.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,getResources().getStringArray(R.array.statuses)));
        findViewById(R.id.editButton).setOnClickListener(v->{if(task!=null) startActivity(new Intent(this,AddTaskActivity.class).putExtra(AddTaskActivity.EXTRA_TASK_ID,task.id));});
        findViewById(R.id.deleteButton).setOnClickListener(v->confirmDelete()); statusSpinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){boolean first=true; public void onNothingSelected(android.widget.AdapterView<?> p){} public void onItemSelected(android.widget.AdapterView<?> p,android.view.View v,int pos,long id){if(first){first=false;return;} if(task!=null){String value=statusSpinner.getSelectedItem().toString().toUpperCase().replace(' ','_'); if(!value.equals(task.status)){task.status=value;task.updatedAt=System.currentTimeMillis();repository.update(task,()->{if(Task.COMPLETED.equals(value))TaskReminderScheduler.cancel(getApplicationContext(),task.id);else TaskReminderScheduler.schedule(getApplicationContext(),task);runOnUiThread(()->render());});}}}});
    }
    @Override protected void onResume(){super.onResume();int id=getIntent().getIntExtra(EXTRA_TASK_ID,-1);if(id<0){finish();return;}repository.getById(id,found->runOnUiThread(()->{if(found==null){Toast.makeText(this,R.string.task_missing,Toast.LENGTH_SHORT).show();finish();}else{task=found;render();}}));}
    private void render(){((TextView)findViewById(R.id.detailTitle)).setText(task.title);((TextView)findViewById(R.id.detailDescription)).setText(task.description==null||task.description.trim().isEmpty()?getString(R.string.no_description):task.description);((TextView)findViewById(R.id.detailPriority)).setText(getString(R.string.priority_value,task.priority));((TextView)findViewById(R.id.detailStatus)).setText(getString(R.string.status_value,task.status.replace('_',' ')));((TextView)findViewById(R.id.detailDue)).setText(task.dueDate==null?getString(R.string.no_due_date):getString(R.string.due_date_value,DateFormat.getDateInstance().format(new Date(task.dueDate))));((TextView)findViewById(R.id.detailCreated)).setText(getString(R.string.created_value,DateFormat.getDateTimeInstance().format(new Date(task.createdAt))));((TextView)findViewById(R.id.detailUpdated)).setText(getString(R.string.updated_value,DateFormat.getDateTimeInstance().format(new Date(task.updatedAt))));String[] values=getResources().getStringArray(R.array.statuses);for(int i=0;i<values.length;i++)if(values[i].equalsIgnoreCase(task.status.replace('_',' ')))statusSpinner.setSelection(i);}
    private void confirmDelete(){if(task==null)return;new AlertDialog.Builder(this).setTitle(R.string.delete_task).setMessage(R.string.delete_confirmation).setNegativeButton(R.string.cancel,null).setPositiveButton(R.string.delete,(d,w)->repository.delete(task,()->{TaskReminderScheduler.cancel(getApplicationContext(),task.id);runOnUiThread(()->{setResult(RESULT_OK);finish();});})).show();}
}
